package com.edric.sakugizi.viewmodels

import com.edric.sakugizi.data.models.user.BodyCalibrationInput
import com.edric.sakugizi.data.models.user.BodyCalibrationUpdate
import com.edric.sakugizi.data.models.helpers.SakuDateUtils
import com.edric.sakugizi.data.models.helpers.SakuNutritionUtils
import com.edric.sakugizi.data.models.user.UserProfile
import com.edric.sakugizi.data.models.user.UserProfileUpdate
import com.edric.sakugizi.data.repositories.MealRepository
import com.edric.sakugizi.data.repositories.ProfileRepository
import kotlin.math.roundToInt
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ProfileUiState(
    val loadedSession: Int? = null,
    val user: UserProfile? = null,
    val budgetPeriod: String = "Harian",
    val manualGoalKcal: Int? = null,
    val periodSpent: Double = 0.0,
    val notice: String? = null
) {
    val dailyBudget: Long
        get() = user?.budget ?: 50000L

    val bmr: Int
        get() = user?.latestCalibration?.bmrEstimate?.roundToInt() ?: 0

    val tdee: Int
        get() = user?.latestCalibration?.tdeeActual?.roundToInt() ?: 0

    val tdeeCalibrationOffset: Int
        get() = user?.latestCalibration?.let { (it.tdeeActual - it.tdeeEstimate).roundToInt() } ?: 0

    val goalKcal: Int
        get() = manualGoalKcal ?: user?.latestCalibration?.suggestedGoalKcal ?: 1800

    val targetGoal: String?
        get() = user?.latestCalibration?.targetGoal
}

class ProfileViewModel(
    private val profileRepository: ProfileRepository,
    private val mealRepository: MealRepository,
    onSessionExpired: () -> Unit
) : RequestViewModel(onSessionExpired) {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState = _uiState.asStateFlow()

    fun clearSession() {
        resetRequest()
        _uiState.value = ProfileUiState()
    }

    override fun clearOnSessionExpired() = clearSession()

    fun clearNotice() {
        _uiState.update { it.copy(notice = null) }
    }

    fun setBudgetPeriod(period: String) {
        _uiState.update { it.copy(budgetPeriod = period) }
    }

    fun load(token: String, sessionVersion: Int, force: Boolean = false) {
        if (_uiState.value.loadedSession != sessionVersion) clearSession()
        if (!force && requestState.value.loading) return
        _uiState.update { it.copy(loadedSession = sessionVersion) }
        request(cancelPrevious = force) {
            val profile = profileRepository.me(token)
            currentCoroutineContext().ensureActive()
            _uiState.update { it.copy(user = profile) }
        }
    }

    fun loadBudgetSettings(token: String, sessionVersion: Int, period: String) {
        if (_uiState.value.loadedSession != sessionVersion) clearSession()
        val days = when (period) {
            "Mingguan" -> 7
            "Bulanan" -> 30
            else -> 1
        }
        val endDate = SakuDateUtils.todayDateKey()
        val startDate = SakuDateUtils.dateKeyOffset(-(days - 1))
        _uiState.update { it.copy(loadedSession = sessionVersion) }
        request(cancelPrevious = true) {
            val (profile, entries) = coroutineScope {
                val profileDeferred = async { profileRepository.me(token) }
                val entriesDeferred = async {
                    mealRepository.listHistory(token, startDate = startDate, endDate = endDate)
                }
                profileDeferred.await() to entriesDeferred.await()
            }
            currentCoroutineContext().ensureActive()
            val spent = entries.sumOf { it.nutrition.estimatedPrice }
            _uiState.update {
                it.copy(
                    user = profile,
                    budgetPeriod = period,
                    periodSpent = spent
                )
            }
        }
    }

    fun loadPeriodSpending(token: String, period: String) {
        val days = when (period) {
            "Mingguan" -> 7
            "Bulanan" -> 30
            else -> 1
        }
        val endDate = SakuDateUtils.todayDateKey()
        val startDate = SakuDateUtils.dateKeyOffset(-(days - 1))
        request(cancelPrevious = true) {
            val entries = mealRepository.listHistory(token, startDate = startDate, endDate = endDate)
            currentCoroutineContext().ensureActive()
            val spent = entries.sumOf { it.nutrition.estimatedPrice }
            _uiState.update { it.copy(budgetPeriod = period, periodSpent = spent) }
        }
    }

    fun saveBudget(token: String, dailyBudget: Long, period: String, onSuccess: () -> Unit = {}) {
        request {
            val updated = profileRepository.updateMe(
                token,
                UserProfileUpdate(budget = dailyBudget.coerceAtLeast(0L))
            )
            currentCoroutineContext().ensureActive()
            _uiState.update {
                it.copy(
                    user = updated,
                    budgetPeriod = period,
                    notice = "Anggaranmu sudah disimpan."
                )
            }
            onSuccess()
        }
    }

    fun deleteBudget(token: String, onSuccess: () -> Unit = {}) {
        request {
            val updated = profileRepository.updateMe(token, UserProfileUpdate(budget = 0L))
            currentCoroutineContext().ensureActive()
            _uiState.update {
                it.copy(
                    user = updated,
                    budgetPeriod = "Harian",
                    notice = "Anggaran berhasil dihapus."
                )
            }
            onSuccess()
        }
    }

    fun saveAccount(
        token: String,
        newUsername: String?,
        newPassword: String?,
        newBirthday: String? = null,
        newSexLabel: String? = null,
        onSuccess: (UserProfile?) -> Unit
    ) {
        val currentUser = _uiState.value.user
        val trimmedUser = newUsername?.trim()?.lowercase()?.ifEmpty { null }
        val usernameToSend = trimmedUser?.takeUnless { it == currentUser?.username }
        val passwordToSend = newPassword?.takeIf { it.isNotEmpty() }
        val trimmedBirthday = newBirthday?.trim()?.ifEmpty { null }
        val birthdayToSend = trimmedBirthday?.takeUnless { it == currentUser?.birthday }
        val apiSex = newSexLabel?.takeIf { it.isNotBlank() }?.let { SakuNutritionUtils.sexLabelToApi(it) }
        val sexToSend = apiSex?.takeUnless { it == currentUser?.sex }

        if (usernameToSend == null && passwordToSend == null && birthdayToSend == null && sexToSend == null) {
            _uiState.update { it.copy(notice = "Profilmu sudah diperbarui.") }
            onSuccess(currentUser)
            return
        }

        request {
            var updated = profileRepository.updateMe(
                token,
                UserProfileUpdate(
                    username = usernameToSend,
                    password = passwordToSend,
                    birthday = birthdayToSend,
                    sex = sexToSend
                )
            )
            val existingCalibration = updated.latestCalibration
            if ((birthdayToSend != null || sexToSend != null) && existingCalibration != null) {
                val recalculated = profileRepository.updateBodyCalibration(
                    token = token,
                    id = existingCalibration.id,
                    update = BodyCalibrationUpdate(height = existingCalibration.height)
                )
                updated = updated.copy(latestCalibration = recalculated)
            }
            currentCoroutineContext().ensureActive()
            _uiState.update {
                it.copy(
                    user = updated,
                    notice = if (passwordToSend != null) {
                        "Profil dan kata sandimu berhasil diperbarui."
                    } else {
                        "Profilmu berhasil diperbarui."
                    }
                )
            }
            onSuccess(updated)
        }
    }

    fun saveBodyBmr(
        token: String,
        sexLabel: String,
        birthdayKey: String,
        weightKg: Double,
        heightCm: Double,
        onSuccess: () -> Unit = {}
    ) {
        val trimmedBirthday = birthdayKey.trim()
        val apiSex = SakuNutritionUtils.sexLabelToApi(sexLabel)
        val currentUser = _uiState.value.user
        val existing = currentUser?.latestCalibration
        val birthdayChanged = trimmedBirthday.isNotEmpty() && trimmedBirthday != currentUser?.birthday
        val sexChanged = sexLabel.isNotBlank() && apiSex != currentUser?.sex

        request {
            var latestUser = currentUser
            if (birthdayChanged || sexChanged) {
                latestUser = profileRepository.updateMe(
                    token = token,
                    update = UserProfileUpdate(
                        birthday = if (birthdayChanged) trimmedBirthday else null,
                        sex = if (sexChanged) apiSex else null
                    )
                )
            }
            val saved = if (existing != null) {
                profileRepository.updateBodyCalibration(
                    token = token,
                    id = existing.id,
                    update = BodyCalibrationUpdate(
                        height = heightCm,
                        weight = weightKg
                    )
                )
            } else {
                profileRepository.createBodyCalibration(
                    token = token,
                    input = BodyCalibrationInput(
                        height = heightCm,
                        weight = weightKg,
                        activityLevel = 1.55,
                        targetGoal = "Pertahankan Berat Badan",
                        tdeeCalibration = 0
                    )
                )
            }
            currentCoroutineContext().ensureActive()
            _uiState.update { state ->
                val baseUser = latestUser ?: state.user
                state.copy(
                    user = baseUser?.copy(latestCalibration = saved),
                    manualGoalKcal = null,
                    notice = "Data BMR berhasil disimpan. Kamu bisa mengubahnya kapan saja."
                )
            }
            onSuccess()
        }
    }

    fun deleteBodyData(token: String, onSuccess: () -> Unit = {}) {
        request {
            profileRepository.clearBodyCalibrations(token)
            currentCoroutineContext().ensureActive()
            _uiState.update { state ->
                state.copy(
                    user = state.user?.copy(latestCalibration = null),
                    manualGoalKcal = null,
                    notice = "Data tubuh & TDEE sudah dihapus."
                )
            }
            onSuccess()
        }
    }

    fun saveActivityTdee(
        token: String,
        activityLevel: Double,
        tdeeCalibration: Int,
        onSuccess: () -> Unit = {}
    ) {
        val existing = _uiState.value.user?.latestCalibration
        if (existing == null) {
            showError("Isi data tubuh & BMR terlebih dahulu.")
            return
        }
        request {
            val saved = profileRepository.updateBodyCalibration(
                token = token,
                id = existing.id,
                update = BodyCalibrationUpdate(
                    activityLevel = activityLevel,
                    tdeeCalibration = tdeeCalibration
                )
            )
            currentCoroutineContext().ensureActive()
            _uiState.update { state ->
                state.copy(
                    user = state.user?.copy(latestCalibration = saved),
                    manualGoalKcal = null,
                    notice = "TDEE & kalibrasimu berhasil disimpan!"
                )
            }
            onSuccess()
        }
    }

    fun saveGoalTarget(
        token: String,
        targetGoal: String,
        goalKcal: Int,
        onSuccess: () -> Unit = {}
    ) {
        val existing = _uiState.value.user?.latestCalibration
        if (existing == null) {
            _uiState.update {
                it.copy(
                    manualGoalKcal = goalKcal,
                    notice = "Target kalori harianmu sudah diperbarui."
                )
            }
            onSuccess()
            return
        }
        request {
            val saved = profileRepository.updateBodyCalibration(
                token = token,
                id = existing.id,
                update = BodyCalibrationUpdate(targetGoal = targetGoal)
            )
            currentCoroutineContext().ensureActive()
            val manualOverride = goalKcal.takeIf { it != saved.suggestedGoalKcal }
            _uiState.update { state ->
                state.copy(
                    user = state.user?.copy(latestCalibration = saved),
                    manualGoalKcal = manualOverride,
                    notice = "Target gizimu sudah diperbarui di Beranda & Rencana Makan."
                )
            }
            onSuccess()
        }
    }
}

package com.edric.sakugizi.viewmodels

import com.edric.sakugizi.models.CreateBodyCalibrationRequestDto
import com.edric.sakugizi.models.SakuDateUtils
import com.edric.sakugizi.models.SakuNutritionUtils
import com.edric.sakugizi.models.UpdateBodyCalibrationRequestDto
import com.edric.sakugizi.models.UpdateUserRequestDto
import com.edric.sakugizi.models.UserProfileDto
import com.edric.sakugizi.repositories.MealRepository
import com.edric.sakugizi.repositories.ProfileRepository
import kotlin.math.roundToInt
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ProfileUiState(
    val loadedSession: Int? = null,
    val user: UserProfileDto? = null,
    val budgetPeriod: String = "Harian",
    val manualGoalKcal: Int? = null,
    val periodSpent: Double = 0.0,
    val notice: String? = null
) {
    val dailyBudget: Double
        get() = user?.budget ?: 50000.0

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

    fun saveBudget(token: String, dailyBudget: Double, period: String, onSuccess: () -> Unit = {}) {
        request {
            val updated = profileRepository.updateMe(token, UpdateUserRequestDto(budget = dailyBudget))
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
            val updated = profileRepository.updateMe(token, UpdateUserRequestDto(budget = 0.0))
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
        onSuccess: (UserProfileDto?) -> Unit
    ) {
        val currentUsername = _uiState.value.user?.username
        val trimmedUser = newUsername?.trim()?.lowercase()?.ifEmpty { null }
        val usernameToSend = trimmedUser?.takeUnless { it == currentUsername }
        val passwordToSend = newPassword?.takeIf { it.isNotEmpty() }

        if (usernameToSend == null && passwordToSend == null) {
            _uiState.update { it.copy(notice = "Profilmu sudah diperbarui.") }
            onSuccess(_uiState.value.user)
            return
        }

        request {
            val updated = profileRepository.updateMe(
                token,
                UpdateUserRequestDto(username = usernameToSend, password = passwordToSend)
            )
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
        age: Int,
        weightKg: Double,
        heightCm: Double,
        onSuccess: () -> Unit = {}
    ) {
        val apiSex = SakuNutritionUtils.sexLabelToApi(sexLabel)
        val existing = _uiState.value.user?.latestCalibration
        request {
            val saved = if (existing != null) {
                profileRepository.updateBodyCalibration(
                    token = token,
                    id = existing.id,
                    request = UpdateBodyCalibrationRequestDto(
                        age = age,
                        height = heightCm,
                        weight = weightKg,
                        sex = apiSex
                    )
                )
            } else {
                profileRepository.createBodyCalibration(
                    token = token,
                    request = CreateBodyCalibrationRequestDto(
                        age = age,
                        height = heightCm,
                        weight = weightKg,
                        sex = apiSex,
                        activityLevel = 1.55,
                        targetGoal = "Pertahankan Berat Badan",
                        tdeeCalibration = 0
                    )
                )
            }
            currentCoroutineContext().ensureActive()
            _uiState.update { state ->
                state.copy(
                    user = state.user?.copy(latestCalibration = saved),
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
                request = UpdateBodyCalibrationRequestDto(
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
                request = UpdateBodyCalibrationRequestDto(targetGoal = targetGoal)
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

package com.edric.sakugizi.viewmodels

import com.edric.sakugizi.data.models.helpers.SakuDateUtils
import com.edric.sakugizi.data.models.helpers.SakuNutritionUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AuthUiState(
    val nickname: String = "",
    val username: String = "",
    val birthday: String = "",
    val sex: String = "",
    val password: String = "",
    val loginMessage: String? = null,
    val authSucceeded: Boolean = false
)

class AuthViewModel(private val app: AppViewModel) : RequestViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()

    private val usernameRegex = Regex("^[a-zA-Z0-9_]{3,50}$")

    fun setNickname(value: String) {
        _uiState.update { it.copy(nickname = value) }
    }

    fun setUsername(value: String) {
        _uiState.update { it.copy(username = value) }
    }

    fun setBirthday(value: String) {
        _uiState.update { it.copy(birthday = value) }
    }

    fun setSex(value: String) {
        _uiState.update { it.copy(sex = value) }
    }

    fun setPassword(value: String) {
        _uiState.update { it.copy(password = value) }
    }

    fun clearFields() {
        _uiState.update {
            it.copy(
                nickname = "",
                username = "",
                birthday = "",
                sex = "",
                password = ""
            )
        }
    }

    fun clearLoginMessage() {
        _uiState.update { it.copy(loginMessage = null) }
    }

    fun consumeAuthSuccess() {
        _uiState.update { it.copy(authSucceeded = false) }
    }

    fun logout(expired: Boolean = false) {
        clearFields()
        clearError()
        _uiState.update {
            it.copy(
                loginMessage = if (expired) {
                    "Sesi kamu sudah berakhir. Silakan masuk kembali."
                } else {
                    null
                },
                authSucceeded = false
            )
        }
        app.clearSession()
    }

    fun login(onSuccess: () -> Unit = {}) {
        clearLoginMessage()
        val state = _uiState.value
        val trimmedUser = state.username.trim()
        if (trimmedUser.isEmpty() || state.password.isEmpty()) {
            showError("Masukkan username dan kata sandi kamu.")
            return
        }
        if (!usernameRegex.matches(trimmedUser)) {
            showError("Username minimal 3 karakter (huruf, angka, atau garis bawah).")
            return
        }
        request {
            val token = app.authRepository.login(trimmedUser, state.password).accessToken
            app.setSession(token)
            clearFields()
            _uiState.update { it.copy(authSucceeded = true) }
            onSuccess()
        }
    }

    fun register(onSuccess: () -> Unit = {}) {
        clearLoginMessage()
        val state = _uiState.value
        val trimmedNick = state.nickname.trim()
        val trimmedUser = state.username.trim()
        val trimmedBirthday = state.birthday.trim()
        if (trimmedNick.isEmpty()) {
            showError("Masukkan nama panggilan kamu.")
            return
        }
        if (!usernameRegex.matches(trimmedUser)) {
            showError("Username minimal 3 karakter (huruf, angka, atau garis bawah).")
            return
        }
        if (!SakuDateUtils.isValidBirthday(trimmedBirthday)) {
            showError("Pilih tanggal lahir yang valid (format YYYY-MM-DD, usia 1–120 tahun).")
            return
        }
        if (state.sex.isBlank()) {
            showError("Pilih jenis kelamin kamu terlebih dahulu.")
            return
        }
        if (state.password.length < 6) {
            showError("Kata sandi pendaftaran minimal 6 karakter.")
            return
        }
        val apiSex = SakuNutritionUtils.sexLabelToApi(state.sex)
        request {
            val token = app.authRepository.register(
                username = trimmedUser,
                password = state.password,
                birthday = trimmedBirthday,
                sex = apiSex
            ).accessToken
            app.setSession(token, displayName = trimmedNick)
            clearFields()
            _uiState.update { it.copy(authSucceeded = true) }
            onSuccess()
        }
    }
}

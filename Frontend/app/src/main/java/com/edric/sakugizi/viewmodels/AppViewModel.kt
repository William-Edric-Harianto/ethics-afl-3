package com.edric.sakugizi.viewmodels

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.edric.sakugizi.BuildConfig
import com.edric.sakugizi.data.repositories.AuthRepository
import com.edric.sakugizi.data.repositories.CalculatorRepository
import com.edric.sakugizi.data.repositories.FridgeRepository
import com.edric.sakugizi.data.repositories.MealRepository
import com.edric.sakugizi.data.repositories.PlannerRepository
import com.edric.sakugizi.data.repositories.ProfileRepository
import com.edric.sakugizi.data.repositories.ReferenceRepository
import com.edric.sakugizi.services.AuthService
import com.edric.sakugizi.services.CalculatorService
import com.edric.sakugizi.services.FridgeService
import com.edric.sakugizi.services.MealService
import com.edric.sakugizi.services.PlannerService
import com.edric.sakugizi.services.ProfileService
import com.edric.sakugizi.services.ReferenceService
import com.edric.sakugizi.services.createRetrofit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AppUiState(
    val token: String? = null,
    val sessionVersion: Int = 0,
    val introDone: Boolean = false,
    val displayName: String? = null
)

class AppViewModel(
    val authRepository: AuthRepository,
    val referenceRepository: ReferenceRepository,
    val calculatorRepository: CalculatorRepository,
    val profileRepository: ProfileRepository,
    val fridgeRepository: FridgeRepository,
    val mealRepository: MealRepository,
    val plannerRepository: PlannerRepository,
    private val preferences: SharedPreferences
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        AppUiState(
            token = preferences.getString(KEY_ACCESS_TOKEN, null),
            sessionVersion = preferences.getInt(KEY_SESSION_VERSION, 0),
            introDone = preferences.getBoolean(KEY_INTRO_DONE, false),
            displayName = preferences.getString(KEY_DISPLAY_NAME, null)
        )
    )
    val uiState = _uiState.asStateFlow()

    fun setSession(accessToken: String, displayName: String? = null) {
        val version = _uiState.value.sessionVersion + 1
        val cleanName = displayName?.trim()?.ifEmpty { null }
        preferences.edit {
            putString(KEY_ACCESS_TOKEN, accessToken)
            putInt(KEY_SESSION_VERSION, version)
            if (cleanName != null) {
                putString(KEY_DISPLAY_NAME, cleanName)
            } else {
                remove(KEY_DISPLAY_NAME)
            }
        }
        _uiState.update {
            it.copy(
                token = accessToken,
                sessionVersion = version,
                displayName = cleanName
            )
        }
    }

    fun updateDisplayName(name: String?) {
        val cleanName = name?.trim()?.ifEmpty { null }
        preferences.edit {
            if (cleanName != null) {
                putString(KEY_DISPLAY_NAME, cleanName)
            } else {
                remove(KEY_DISPLAY_NAME)
            }
        }
        _uiState.update { it.copy(displayName = cleanName) }
    }

    fun markIntroDone() {
        preferences.edit { putBoolean(KEY_INTRO_DONE, true) }
        _uiState.update { it.copy(introDone = true) }
    }

    fun clearSession() {
        preferences.edit {
            remove(KEY_ACCESS_TOKEN)
            remove(KEY_DISPLAY_NAME)
        }
        _uiState.update { it.copy(token = null, displayName = null) }
    }

    companion object {
        private const val PREFS_NAME = "auth_session"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_SESSION_VERSION = "session_version"
        private const val KEY_INTRO_DONE = "intro_done"
        private const val KEY_DISPLAY_NAME = "display_name"

        val Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[APPLICATION_KEY])
                val retrofit = createRetrofit(BuildConfig.API_BASE_URL)
                AppViewModel(
                    authRepository = AuthRepository(retrofit.create(AuthService::class.java)),
                    referenceRepository = ReferenceRepository(retrofit.create(ReferenceService::class.java)),
                    calculatorRepository = CalculatorRepository(retrofit.create(CalculatorService::class.java)),
                    profileRepository = ProfileRepository(retrofit.create(ProfileService::class.java)),
                    fridgeRepository = FridgeRepository(retrofit.create(FridgeService::class.java)),
                    mealRepository = MealRepository(retrofit.create(MealService::class.java)),
                    plannerRepository = PlannerRepository(retrofit.create(PlannerService::class.java)),
                    preferences = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                )
            }
        }
    }
}

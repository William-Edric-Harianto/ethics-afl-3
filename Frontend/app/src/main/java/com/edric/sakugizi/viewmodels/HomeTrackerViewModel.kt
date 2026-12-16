package com.edric.sakugizi.viewmodels

import com.edric.sakugizi.data.models.mealhistory.MealHistory
import com.edric.sakugizi.data.models.mealhistory.MealHistoryInput
import com.edric.sakugizi.data.models.mealhistory.MealHistorySummary
import com.edric.sakugizi.data.models.helpers.SakuDateUtils
import com.edric.sakugizi.data.repositories.MealRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class HomeTrackerUiState(
    val loadedSession: Int? = null,
    val period: String = "Harian",
    val dateOffset: Int = 0,
    val selectedDate: String = SakuDateUtils.todayDateKey(),
    val dailyMeals: List<MealHistory> = emptyList(),
    val summary: MealHistorySummary? = null
) {
    val dailySpent: Double
        get() = dailyMeals.sumOf { it.nutrition.estimatedPrice }
}

class HomeTrackerViewModel(
    private val repository: MealRepository,
    onSessionExpired: () -> Unit
) : RequestViewModel(onSessionExpired) {
    private val _uiState = MutableStateFlow(HomeTrackerUiState())
    val uiState = _uiState.asStateFlow()

    fun clearSession() {
        resetRequest()
        _uiState.value = HomeTrackerUiState()
    }

    override fun clearOnSessionExpired() = clearSession()

    fun load(token: String, sessionVersion: Int, force: Boolean = false) {
        if (_uiState.value.loadedSession != sessionVersion) clearSession()
        if (!force && requestState.value.loading) return
        val state = _uiState.value
        val apiPeriod = mapPeriodToApi(state.period)
        _uiState.update { it.copy(loadedSession = sessionVersion) }
        request(cancelPrevious = force) {
            val (meals, summary) = coroutineScope {
                val mealsDeferred = async { repository.listHistory(token, date = state.selectedDate) }
                val summaryDeferred = async {
                    repository.summary(token, date = state.selectedDate, period = apiPeriod)
                }
                mealsDeferred.await() to summaryDeferred.await()
            }
            currentCoroutineContext().ensureActive()
            _uiState.update { it.copy(dailyMeals = meals, summary = summary) }
        }
    }

    fun setPeriod(token: String, sessionVersion: Int, period: String) {
        if (_uiState.value.period == period) return
        _uiState.update { it.copy(period = period) }
        load(token, sessionVersion, force = true)
    }

    fun shiftDate(token: String, sessionVersion: Int, deltaDays: Int) {
        val nextOffset = _uiState.value.dateOffset + deltaDays
        val nextDate = SakuDateUtils.dateKeyOffset(nextOffset)
        _uiState.update { it.copy(dateOffset = nextOffset, selectedDate = nextDate) }
        load(token, sessionVersion, force = true)
    }

    fun logMeal(
        token: String,
        input: MealHistoryInput,
        onSuccess: (MealHistory) -> Unit
    ) {
        request {
            val created = repository.createHistory(token, input)
            val currentDate = _uiState.value.selectedDate
            val apiPeriod = mapPeriodToApi(_uiState.value.period)
            val summary = repository.summary(token, date = currentDate, period = apiPeriod)
            currentCoroutineContext().ensureActive()
            _uiState.update { state ->
                val matchesDate = created.eatenAt.startsWith(state.selectedDate)
                state.copy(
                    dailyMeals = if (matchesDate) state.dailyMeals + created else state.dailyMeals,
                    summary = summary
                )
            }
            onSuccess(created)
        }
    }

    fun deleteMeal(token: String, id: String, onSuccess: () -> Unit = {}) {
        request {
            repository.deleteHistory(token, id)
            val currentDate = _uiState.value.selectedDate
            val apiPeriod = mapPeriodToApi(_uiState.value.period)
            val summary = repository.summary(token, date = currentDate, period = apiPeriod)
            currentCoroutineContext().ensureActive()
            _uiState.update { state ->
                state.copy(
                    dailyMeals = state.dailyMeals.filterNot { it.id == id },
                    summary = summary
                )
            }
            onSuccess()
        }
    }

    private fun mapPeriodToApi(period: String): String = when (period) {
        "Mingguan" -> "weekly"
        "Bulanan" -> "monthly"
        else -> "daily"
    }
}

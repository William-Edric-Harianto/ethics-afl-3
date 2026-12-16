package com.edric.sakugizi.viewmodels

import com.edric.sakugizi.data.models.mealplan.EatPlannedMealResult
import com.edric.sakugizi.data.models.mealplan.GenerateMealPlanOptions
import com.edric.sakugizi.data.models.mealplan.MealPlan
import com.edric.sakugizi.data.models.mealplan.PlannedMeal
import com.edric.sakugizi.data.models.mealplan.PlannedMealUpdate
import com.edric.sakugizi.data.models.reference.Recipe
import com.edric.sakugizi.data.models.helpers.SakuDateUtils
import com.edric.sakugizi.data.models.helpers.SakuNutritionUtils
import com.edric.sakugizi.data.repositories.PlannerRepository
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PlannerUiState(
    val loadedSession: Int? = null,
    val plans: List<MealPlan> = emptyList(),
    val activeHorizon: String = "1 Hari",
    val selectedDate: String = SakuDateUtils.todayDateKey(),
    val deductStock: Boolean = false,
    val notice: String? = null
) {
    fun activePlanForHorizon(horizon: String = activeHorizon): MealPlan? {
        return plans.firstOrNull { SakuNutritionUtils.inferPlanHorizon(it) == horizon }
    }
}

class PlannerViewModel(
    private val repository: PlannerRepository,
    onSessionExpired: () -> Unit
) : RequestViewModel(onSessionExpired) {
    private val _uiState = MutableStateFlow(PlannerUiState())
    val uiState = _uiState.asStateFlow()

    fun clearSession() {
        resetRequest()
        _uiState.value = PlannerUiState()
    }

    override fun clearOnSessionExpired() = clearSession()

    fun setActiveHorizon(horizon: String) {
        _uiState.update { state ->
            val matchingPlan = state.activePlanForHorizon(horizon)
            val nextDate = matchingPlan?.plannedMeals?.firstOrNull()?.date ?: state.selectedDate
            state.copy(activeHorizon = horizon, selectedDate = nextDate, notice = null)
        }
    }

    fun setSelectedDate(dateKey: String) {
        _uiState.update { it.copy(selectedDate = dateKey) }
    }

    fun setDeductStock(value: Boolean) {
        _uiState.update { it.copy(deductStock = value) }
    }

    fun clearNotice() {
        _uiState.update { it.copy(notice = null) }
    }

    fun load(token: String, sessionVersion: Int, force: Boolean = false) {
        if (_uiState.value.loadedSession != sessionVersion) clearSession()
        if (!force && requestState.value.loading) return
        _uiState.update { it.copy(loadedSession = sessionVersion) }
        request(cancelPrevious = force) {
            val plans = repository.list(token)
            currentCoroutineContext().ensureActive()
            _uiState.update { state ->
                val activePlan = plans.firstOrNull {
                    SakuNutritionUtils.inferPlanHorizon(it) == state.activeHorizon
                }
                val dates = activePlan?.plannedMeals?.map { it.date }?.distinct().orEmpty()
                val nextDate = when {
                    dates.isEmpty() -> state.selectedDate
                    state.selectedDate in dates -> state.selectedDate
                    else -> dates.first()
                }
                state.copy(plans = plans, selectedDate = nextDate)
            }
        }
    }

    fun generatePlan(
        token: String,
        horizonLabel: String,
        days: Int,
        mealSlotId: String?,
        useBudget: Boolean,
        prioritizeFridge: Boolean,
        dailyGoalKcal: Int?,
        onSuccess: (MealPlan) -> Unit
    ) {
        val apiHorizon = when (horizonLabel) {
            "1 Kali Makan" -> "SINGLE_MEAL"
            "Beberapa Hari" -> "MULTI_DAY"
            else -> "ONE_DAY"
        }
        val req = GenerateMealPlanOptions(
            horizon = apiHorizon,
            days = if (apiHorizon == "MULTI_DAY") days.coerceIn(2, 7) else null,
            mealSlotId = if (apiHorizon == "SINGLE_MEAL") mealSlotId else null,
            startDate = SakuDateUtils.todayDateKey(),
            useBudget = useBudget,
            prioritizeFridge = prioritizeFridge,
            dailyGoalKcal = dailyGoalKcal?.takeIf { it in 800..10000 }
        )
        request {
            val created = repository.generate(token, req)
            currentCoroutineContext().ensureActive()
            _uiState.update { state ->
                val firstDate = created.plannedMeals.firstOrNull()?.date ?: state.selectedDate
                state.copy(
                    plans = listOf(created) + state.plans.filterNot { it.id == created.id },
                    activeHorizon = horizonLabel,
                    selectedDate = firstDate,
                    notice = "Rencana siap! Cek porsinya dan sesuaikan dengan kebutuhanmu, ya."
                )
            }
            onSuccess(created)
        }
    }

    fun swapPlannedMeal(
        token: String,
        planId: String,
        meal: PlannedMeal,
        allRecipes: List<Recipe>,
        dailyGoalKcal: Int,
        dailyBudget: Double
    ) {
        val multi = allRecipes.filter { it.ingredients.size > 1 }
        val pool = if (multi.size > 1) multi else allRecipes.filter { it.ingredients.isNotEmpty() }
        if (pool.size < 2) {
            showError("Belum ada variasi resep lain untuk ditukar.")
            return
        }
        val currentIndex = pool.indexOfFirst { it.id == meal.recipeId }
        val nextRecipe = pool[(currentIndex + 1) % pool.size]
        val nextScaling = SakuNutritionUtils.computeMealPlanFactor(
            baseCalories = nextRecipe.nutrition.calories,
            basePrice = nextRecipe.nutrition.estimatedPrice,
            dailyGoalKcal = dailyGoalKcal,
            dailyBudget = dailyBudget,
            useBudget = dailyBudget > 0.0
        )
        request {
            val updated = repository.updatePlannedMeal(
                token = token,
                planId = planId,
                plannedMealId = meal.id,
                update = PlannedMealUpdate(
                    recipeId = nextRecipe.id,
                    portionScaling = nextScaling
                )
            )
            currentCoroutineContext().ensureActive()
            replacePlannedMeal(planId, updated, "Menu ditukar & porsi disesuaikan kembali dengan targetmu.")
        }
    }

    fun eatPlannedMeal(
        token: String,
        planId: String,
        meal: PlannedMeal,
        deductFridge: Boolean,
        onSuccess: (EatPlannedMealResult) -> Unit
    ) {
        request {
            val response = repository.eatPlannedMeal(
                token = token,
                planId = planId,
                plannedMealId = meal.id,
                deductFridge = deductFridge,
                eatenAt = SakuDateUtils.buildIsoEatenAt(meal.date)
            )
            currentCoroutineContext().ensureActive()
            replacePlannedMeal(
                planId = planId,
                updatedMeal = response.plannedMeal,
                notice = "Berhasil dicatat! Catatan tersedia di Beranda pada tanggal rencana."
            )
            onSuccess(response)
        }
    }

    private fun replacePlannedMeal(planId: String, updatedMeal: PlannedMeal, notice: String) {
        _uiState.update { state ->
            val nextPlans = state.plans.map { plan ->
                if (plan.id != planId) {
                    plan
                } else {
                    val nextMeals = plan.plannedMeals.map {
                        if (it.id == updatedMeal.id) updatedMeal else it
                    }
                    plan.copy(
                        plannedMeals = nextMeals,
                        totalCalories = nextMeals.sumOf { it.nutrition.calories },
                        totalEstimatedPrice = nextMeals.sumOf { it.nutrition.estimatedPrice }
                    )
                }
            }
            state.copy(plans = nextPlans, notice = notice)
        }
    }
}

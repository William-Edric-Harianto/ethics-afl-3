package com.edric.sakugizi.data.models

data class MissingIngredient(
    val ingredientId: String,
    val ingredientName: String,
    val unit: String,
    val requiredQuantity: Double,
    val availableQuantity: Double,
    val missingQuantity: Double
)

data class PlannedMeal(
    val id: String,
    val mealPlanId: String,
    val recipeId: String,
    val mealSlotId: String,
    val date: String,
    val portionScaling: Double,
    val isEaten: Boolean,
    val mealSlot: MealSlot,
    val recipe: Recipe,
    val nutrition: NutritionSummary = NutritionSummary(),
    val missingIngredients: List<MissingIngredient> = emptyList()
)

data class MealPlan(
    val id: String,
    val userId: String,
    val plannedMeals: List<PlannedMeal> = emptyList(),
    val totalCalories: Int = 0,
    val totalEstimatedPrice: Double = 0.0
)

data class PlannedMealInput(
    val recipeId: String,
    val mealSlotId: String,
    val date: String,
    val portionScaling: Double? = null,
    val isEaten: Boolean? = null
)

data class MealPlanInput(
    val plannedMeals: List<PlannedMealInput>
)

data class GenerateMealPlanOptions(
    val horizon: String,
    val days: Int? = null,
    val mealSlotId: String? = null,
    val startDate: String? = null,
    val useBudget: Boolean? = null,
    val prioritizeFridge: Boolean? = null,
    val dailyGoalKcal: Int? = null
)

data class PlannedMealUpdate(
    val recipeId: String? = null,
    val mealSlotId: String? = null,
    val date: String? = null,
    val portionScaling: Double? = null,
    val isEaten: Boolean? = null
)

data class EatPlannedMealResult(
    val plannedMeal: PlannedMeal,
    val mealHistory: MealHistory
)

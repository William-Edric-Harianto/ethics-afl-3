package com.edric.sakugizi.models

data class MissingIngredientDto(
    val ingredientId: String,
    val ingredientName: String,
    val unitId: String,
    val unitName: String,
    val requiredQuantity: Double,
    val availableQuantity: Double,
    val missingQuantity: Double
)

data class PlannedMealDto(
    val id: String,
    val mealPlanId: String,
    val recipeId: String,
    val mealSlotId: String,
    val date: String,
    val portionScaling: Double,
    val isEaten: Boolean,
    val mealSlot: MealSlotDto,
    val recipe: RecipeDto,
    val nutrition: NutritionSummaryDto = NutritionSummaryDto(),
    val missingIngredients: List<MissingIngredientDto> = emptyList(),
    val createdAt: String = "",
    val updatedAt: String = ""
)

data class MealPlanDto(
    val id: String,
    val userId: String,
    val plannedMeals: List<PlannedMealDto> = emptyList(),
    val totalCalories: Int = 0,
    val totalEstimatedPrice: Double = 0.0,
    val createdAt: String = "",
    val updatedAt: String = ""
)

data class PlannedMealInputDto(
    val recipeId: String,
    val mealSlotId: String,
    val date: String,
    val portionScaling: Double? = null,
    val isEaten: Boolean? = null
)

data class CreateMealPlanRequestDto(
    val plannedMeals: List<PlannedMealInputDto>
)

data class GenerateMealPlanRequestDto(
    val horizon: String,
    val days: Int? = null,
    val mealSlotId: String? = null,
    val startDate: String? = null,
    val useBudget: Boolean? = null,
    val prioritizeFridge: Boolean? = null,
    val dailyGoalKcal: Int? = null
)

data class UpdatePlannedMealRequestDto(
    val recipeId: String? = null,
    val mealSlotId: String? = null,
    val date: String? = null,
    val portionScaling: Double? = null,
    val isEaten: Boolean? = null
)

data class EatPlannedMealRequestDto(
    val deductFridge: Boolean? = null,
    val eatenAt: String? = null
)

data class EatPlannedMealResponseDto(
    val plannedMeal: PlannedMealDto,
    val mealHistory: MealHistoryDto
)

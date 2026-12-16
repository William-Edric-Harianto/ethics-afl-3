package com.edric.sakugizi.data.models

data class CustomMeal(
    val id: String,
    val name: String,
    val ingredients: List<RecipeIngredient> = emptyList(),
    val nutrition: NutritionSummary = NutritionSummary()
)

data class CustomMealInput(
    val name: String,
    val ingredients: List<IngredientLine>
)

data class MealHistory(
    val id: String,
    val userId: String,
    val eatenAt: String,
    val mealSlotId: String,
    val mealSlot: MealSlot,
    val recipeId: String? = null,
    val customMealId: String? = null,
    val recipe: Recipe? = null,
    val customMeal: CustomMeal? = null,
    val nutrition: NutritionSummary = NutritionSummary()
)

data class MealHistoryInput(
    val mealSlotId: String,
    val eatenAt: String? = null,
    val recipeId: String? = null,
    val customMealId: String? = null,
    val customMeal: CustomMealInput? = null
)

data class MealHistoryUpdate(
    val mealSlotId: String? = null,
    val eatenAt: String? = null,
    val recipeId: String? = null,
    val customMealId: String? = null
)

data class DailyNutritionPoint(
    val date: String,
    val calories: Int = 0,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val mealCount: Int = 0
)

data class MealHistorySummary(
    val period: String = "daily",
    val startDate: String = "",
    val endDate: String = "",
    val daysCount: Int = 1,
    val averageCalories: Int = 0,
    val averageProtein: Double = 0.0,
    val averageCarbs: Double = 0.0,
    val averageFat: Double = 0.0,
    val totalCalories: Int = 0,
    val totalProtein: Double = 0.0,
    val totalCarbs: Double = 0.0,
    val totalFat: Double = 0.0,
    val targets: MacroTargets = MacroTargets(),
    val dailyBreakdown: List<DailyNutritionPoint> = emptyList()
)

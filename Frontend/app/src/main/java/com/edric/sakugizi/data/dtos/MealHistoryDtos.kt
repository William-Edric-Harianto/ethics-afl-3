package com.edric.sakugizi.data.dtos

data class CustomMealDto(
    val id: String,
    val name: String,
    val ingredients: List<RecipeIngredientDto> = emptyList(),
    val nutrition: NutritionSummaryDto = NutritionSummaryDto(),
    val createdAt: String = "",
    val updatedAt: String = ""
)

data class CreateCustomMealRequestDto(
    val name: String,
    val ingredients: List<IngredientLineRequestDto>
)

data class MealHistoryDto(
    val id: String,
    val userId: String,
    val eatenAt: String,
    val mealSlotId: String,
    val mealSlot: MealSlotDto,
    val recipeId: String? = null,
    val customMealId: String? = null,
    val recipe: RecipeDto? = null,
    val customMeal: CustomMealDto? = null,
    val nutrition: NutritionSummaryDto = NutritionSummaryDto(),
    val createdAt: String = "",
    val updatedAt: String = ""
)

data class CreateMealHistoryRequestDto(
    val mealSlotId: String,
    val eatenAt: String? = null,
    val recipeId: String? = null,
    val customMealId: String? = null,
    val customMeal: CreateCustomMealRequestDto? = null
)

data class UpdateMealHistoryRequestDto(
    val mealSlotId: String? = null,
    val eatenAt: String? = null,
    val recipeId: String? = null,
    val customMealId: String? = null
)

data class DailyNutritionPointDto(
    val date: String,
    val calories: Int = 0,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val mealCount: Int = 0
)

data class MealHistorySummaryDto(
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
    val targets: MacroTargetsDto = MacroTargetsDto(),
    val dailyBreakdown: List<DailyNutritionPointDto> = emptyList()
)

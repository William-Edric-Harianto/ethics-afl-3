package com.edric.sakugizi.data.models.mealplan

data class MealPlan(
    val id: String,
    val userId: String,
    val plannedMeals: List<PlannedMeal> = emptyList(),
    val totalCalories: Int = 0,
    val totalEstimatedPrice: Double = 0.0
)

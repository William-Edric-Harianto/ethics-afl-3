package com.edric.sakugizi.data.dtos.mealplan

data class MealPlanDto(
    val id: String,
    val userId: String,
    val plannedMeals: List<PlannedMealDto> = emptyList(),
    val totalCalories: Int = 0,
    val totalEstimatedPrice: Double = 0.0,
    val createdAt: String = "",
    val updatedAt: String = ""
)

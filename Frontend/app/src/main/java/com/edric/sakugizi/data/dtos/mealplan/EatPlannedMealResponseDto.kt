package com.edric.sakugizi.data.dtos.mealplan

import com.edric.sakugizi.data.dtos.mealhistory.MealHistoryDto

data class EatPlannedMealResponseDto(
    val plannedMeal: PlannedMealDto,
    val mealHistory: MealHistoryDto
)

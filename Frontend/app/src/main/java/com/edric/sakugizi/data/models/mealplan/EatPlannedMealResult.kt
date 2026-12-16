package com.edric.sakugizi.data.models.mealplan

import com.edric.sakugizi.data.models.mealhistory.MealHistory

data class EatPlannedMealResult(
    val plannedMeal: PlannedMeal,
    val mealHistory: MealHistory
)

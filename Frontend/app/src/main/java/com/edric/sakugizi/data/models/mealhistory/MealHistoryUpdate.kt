package com.edric.sakugizi.data.models.mealhistory

data class MealHistoryUpdate(
    val mealSlotId: String? = null,
    val eatenAt: String? = null,
    val recipeId: String? = null,
    val customMealId: String? = null
)

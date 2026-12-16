package com.edric.sakugizi.data.models.mealhistory

data class MealHistoryInput(
    val mealSlotId: String,
    val eatenAt: String? = null,
    val recipeId: String? = null,
    val customMealId: String? = null,
    val customMeal: CustomMealInput? = null
)

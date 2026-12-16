package com.edric.sakugizi.data.models.mealplan

data class PlannedMealInput(
    val recipeId: String,
    val mealSlotId: String,
    val date: String,
    val portionScaling: Double? = null,
    val isEaten: Boolean? = null
)

package com.edric.sakugizi.data.models.mealplan

data class PlannedMealUpdate(
    val recipeId: String? = null,
    val mealSlotId: String? = null,
    val date: String? = null,
    val portionScaling: Double? = null,
    val isEaten: Boolean? = null
)

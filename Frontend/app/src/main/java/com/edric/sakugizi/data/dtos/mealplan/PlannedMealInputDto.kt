package com.edric.sakugizi.data.dtos.mealplan

data class PlannedMealInputDto(
    val recipeId: String,
    val mealSlotId: String,
    val date: String,
    val portionScaling: Double? = null,
    val isEaten: Boolean? = null
)

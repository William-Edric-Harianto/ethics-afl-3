package com.edric.sakugizi.data.dtos.mealplan

data class UpdatePlannedMealRequestDto(
    val recipeId: String? = null,
    val mealSlotId: String? = null,
    val date: String? = null,
    val portionScaling: Double? = null,
    val isEaten: Boolean? = null
)

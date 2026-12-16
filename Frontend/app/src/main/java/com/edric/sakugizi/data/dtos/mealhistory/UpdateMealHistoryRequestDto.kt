package com.edric.sakugizi.data.dtos.mealhistory

data class UpdateMealHistoryRequestDto(
    val mealSlotId: String? = null,
    val eatenAt: String? = null,
    val recipeId: String? = null,
    val customMealId: String? = null
)

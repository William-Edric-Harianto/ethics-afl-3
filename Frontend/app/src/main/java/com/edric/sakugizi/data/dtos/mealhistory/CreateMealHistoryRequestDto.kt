package com.edric.sakugizi.data.dtos.mealhistory

data class CreateMealHistoryRequestDto(
    val mealSlotId: String,
    val eatenAt: String? = null,
    val recipeId: String? = null,
    val customMealId: String? = null,
    val customMeal: CreateCustomMealRequestDto? = null
)

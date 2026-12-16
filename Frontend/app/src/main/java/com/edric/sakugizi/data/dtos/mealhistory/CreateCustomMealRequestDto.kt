package com.edric.sakugizi.data.dtos.mealhistory

import com.edric.sakugizi.data.dtos.reference.IngredientLineRequestDto

data class CreateCustomMealRequestDto(
    val name: String,
    val ingredients: List<IngredientLineRequestDto>
)

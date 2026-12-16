package com.edric.sakugizi.data.dtos.calculator

data class CalculateRecipeRequestDto(
    val recipeId: String,
    val portionScaling: Double? = null,
    val targetQuantity: Double? = null
)

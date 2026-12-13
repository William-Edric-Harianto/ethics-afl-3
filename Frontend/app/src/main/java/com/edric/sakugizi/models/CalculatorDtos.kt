package com.edric.sakugizi.models

data class CalculateRecipeRequestDto(
    val recipeId: String,
    val portionScaling: Double? = null,
    val targetQuantity: Double? = null
)

data class CalculateCustomRequestDto(
    val name: String? = null,
    val items: List<IngredientLineRequestDto>
)

data class CalculatorItemDto(
    val ingredientId: String,
    val ingredientName: String,
    val unitId: String,
    val unitName: String,
    val quantity: Double,
    val calories: Double,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val estimatedPrice: Double
)

data class CalculatorResultDto(
    val name: String,
    val portionScaling: Double,
    val items: List<CalculatorItemDto>,
    val nutrition: NutritionSummaryDto
)

package com.edric.sakugizi.data.dtos.reference

data class RecipeDto(
    val id: String,
    val name: String,
    val imagePath: String? = null,
    val ingredients: List<RecipeIngredientDto> = emptyList(),
    val nutrition: NutritionSummaryDto = NutritionSummaryDto(),
    val createdAt: String = "",
    val updatedAt: String = ""
)

package com.edric.sakugizi.data.dtos.mealhistory

import com.edric.sakugizi.data.dtos.reference.NutritionSummaryDto
import com.edric.sakugizi.data.dtos.reference.RecipeIngredientDto

data class CustomMealDto(
    val id: String,
    val name: String,
    val ingredients: List<RecipeIngredientDto> = emptyList(),
    val nutrition: NutritionSummaryDto = NutritionSummaryDto(),
    val createdAt: String = "",
    val updatedAt: String = ""
)

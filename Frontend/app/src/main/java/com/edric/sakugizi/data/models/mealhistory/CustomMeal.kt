package com.edric.sakugizi.data.models.mealhistory

import com.edric.sakugizi.data.models.reference.NutritionSummary
import com.edric.sakugizi.data.models.reference.RecipeIngredient

data class CustomMeal(
    val id: String,
    val name: String,
    val ingredients: List<RecipeIngredient> = emptyList(),
    val nutrition: NutritionSummary = NutritionSummary()
)

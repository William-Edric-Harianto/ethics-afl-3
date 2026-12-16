package com.edric.sakugizi.data.models.reference

data class Recipe(
    val id: String,
    val name: String,
    val imagePath: String? = null,
    val ingredients: List<RecipeIngredient> = emptyList(),
    val nutrition: NutritionSummary = NutritionSummary()
)

package com.edric.sakugizi.data.models.mealhistory

import com.edric.sakugizi.data.models.reference.IngredientLine

data class CustomMealInput(
    val name: String,
    val ingredients: List<IngredientLine>
)

package com.edric.sakugizi.data.models.mealhistory

import com.edric.sakugizi.data.models.reference.MealSlot
import com.edric.sakugizi.data.models.reference.NutritionSummary
import com.edric.sakugizi.data.models.reference.Recipe

data class MealHistory(
    val id: String,
    val userId: String,
    val eatenAt: String,
    val mealSlotId: String,
    val mealSlot: MealSlot,
    val recipeId: String? = null,
    val customMealId: String? = null,
    val recipe: Recipe? = null,
    val customMeal: CustomMeal? = null,
    val nutrition: NutritionSummary = NutritionSummary()
)

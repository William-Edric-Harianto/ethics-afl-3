package com.edric.sakugizi.data.models.mealplan

import com.edric.sakugizi.data.models.reference.MealSlot
import com.edric.sakugizi.data.models.reference.NutritionSummary
import com.edric.sakugizi.data.models.reference.Recipe

data class PlannedMeal(
    val id: String,
    val mealPlanId: String,
    val recipeId: String,
    val mealSlotId: String,
    val date: String,
    val portionScaling: Double,
    val isEaten: Boolean,
    val mealSlot: MealSlot,
    val recipe: Recipe,
    val nutrition: NutritionSummary = NutritionSummary(),
    val missingIngredients: List<MissingIngredient> = emptyList()
)

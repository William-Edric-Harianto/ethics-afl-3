package com.edric.sakugizi.data.dtos.mealplan

import com.edric.sakugizi.data.dtos.reference.MealSlotDto
import com.edric.sakugizi.data.dtos.reference.NutritionSummaryDto
import com.edric.sakugizi.data.dtos.reference.RecipeDto

data class PlannedMealDto(
    val id: String,
    val mealPlanId: String,
    val recipeId: String,
    val mealSlotId: String,
    val date: String,
    val portionScaling: Double,
    val isEaten: Boolean,
    val mealSlot: MealSlotDto,
    val recipe: RecipeDto,
    val nutrition: NutritionSummaryDto = NutritionSummaryDto(),
    val missingIngredients: List<MissingIngredientDto> = emptyList(),
    val createdAt: String = "",
    val updatedAt: String = ""
)

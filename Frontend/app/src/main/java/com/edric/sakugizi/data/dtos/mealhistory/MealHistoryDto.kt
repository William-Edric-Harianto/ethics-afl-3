package com.edric.sakugizi.data.dtos.mealhistory

import com.edric.sakugizi.data.dtos.reference.MealSlotDto
import com.edric.sakugizi.data.dtos.reference.NutritionSummaryDto
import com.edric.sakugizi.data.dtos.reference.RecipeDto

data class MealHistoryDto(
    val id: String,
    val userId: String,
    val eatenAt: String,
    val mealSlotId: String,
    val mealSlot: MealSlotDto,
    val recipeId: String? = null,
    val customMealId: String? = null,
    val recipe: RecipeDto? = null,
    val customMeal: CustomMealDto? = null,
    val nutrition: NutritionSummaryDto = NutritionSummaryDto(),
    val createdAt: String = "",
    val updatedAt: String = ""
)

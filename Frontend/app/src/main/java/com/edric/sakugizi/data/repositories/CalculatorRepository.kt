package com.edric.sakugizi.data.repositories

import com.edric.sakugizi.data.dtos.CalculateCustomRequestDto
import com.edric.sakugizi.data.dtos.CalculateRecipeRequestDto
import com.edric.sakugizi.data.remote.toDto
import com.edric.sakugizi.data.remote.toModel
import com.edric.sakugizi.data.models.CalculatorResult
import com.edric.sakugizi.data.models.IngredientLine
import com.edric.sakugizi.services.CalculatorService

class CalculatorRepository(private val api: CalculatorService) {
    suspend fun calculateRecipe(
        recipeId: String,
        portionScaling: Double? = null,
        targetQuantity: Double? = null
    ): CalculatorResult = api.calculateRecipe(
        CalculateRecipeRequestDto(
            recipeId = recipeId,
            portionScaling = portionScaling,
            targetQuantity = targetQuantity
        )
    ).toModel()

    suspend fun calculateCustom(
        name: String? = null,
        items: List<IngredientLine>
    ): CalculatorResult = api.calculateCustom(
        CalculateCustomRequestDto(
            name = name?.trim()?.ifEmpty { null },
            items = items.map { it.toDto() }
        )
    ).toModel()
}

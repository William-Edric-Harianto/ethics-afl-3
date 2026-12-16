package com.edric.sakugizi.data.dtos.calculator

import com.edric.sakugizi.data.dtos.reference.NutritionSummaryDto

data class CalculatorResultDto(
    val name: String,
    val portionScaling: Double,
    val items: List<CalculatorItemDto>,
    val nutrition: NutritionSummaryDto
)

package com.edric.sakugizi.data.models.calculator

import com.edric.sakugizi.data.models.reference.NutritionSummary

data class CalculatorResult(
    val name: String,
    val portionScaling: Double,
    val items: List<CalculatorItem>,
    val nutrition: NutritionSummary
)

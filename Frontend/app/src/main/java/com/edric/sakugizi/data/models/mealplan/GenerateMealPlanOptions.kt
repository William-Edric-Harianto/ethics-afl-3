package com.edric.sakugizi.data.models.mealplan

data class GenerateMealPlanOptions(
    val horizon: String,
    val days: Int? = null,
    val mealSlotId: String? = null,
    val startDate: String? = null,
    val useBudget: Boolean? = null,
    val prioritizeFridge: Boolean? = null,
    val dailyGoalKcal: Int? = null
)

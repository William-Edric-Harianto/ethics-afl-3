package com.edric.sakugizi.data.models.user

data class BodyCalibration(
    val id: String,
    val height: Double,
    val weight: Double,
    val activityLevel: Double,
    val tdeeEstimate: Double,
    val tdeeActual: Double,
    val bmrEstimate: Double,
    val targetGoal: String,
    val suggestedGoalKcal: Int,
    val macroTargets: MacroTargets = MacroTargets(),
    val lastUpdated: String = "",
    val userId: String = ""
)

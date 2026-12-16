package com.edric.sakugizi.data.dtos.user

data class BodyCalibrationDto(
    val id: String,
    val height: Double,
    val weight: Double,
    val activityLevel: Double,
    val tdeeEstimate: Double,
    val tdeeActual: Double,
    val bmrEstimate: Double,
    val targetGoal: String,
    val suggestedGoalKcal: Int,
    val macroTargets: MacroTargetsDto = MacroTargetsDto(),
    val lastUpdated: String = "",
    val userId: String = "",
    val createdAt: String = "",
    val updatedAt: String = ""
)

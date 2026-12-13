package com.edric.sakugizi.models

data class MacroTargetsDto(
    val goalKcal: Int = 1800,
    val carbsGrams: Int = 225,
    val proteinGrams: Int = 113,
    val fatGrams: Int = 50
)

data class BodyCalibrationDto(
    val id: String,
    val age: Int,
    val height: Double,
    val weight: Double,
    val sex: String,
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

data class CreateBodyCalibrationRequestDto(
    val age: Int,
    val height: Double,
    val weight: Double,
    val sex: String,
    val activityLevel: Double,
    val targetGoal: String,
    val tdeeCalibration: Int? = null,
    val tdeeActual: Double? = null
)

data class UpdateBodyCalibrationRequestDto(
    val age: Int? = null,
    val height: Double? = null,
    val weight: Double? = null,
    val sex: String? = null,
    val activityLevel: Double? = null,
    val targetGoal: String? = null,
    val tdeeCalibration: Int? = null,
    val tdeeActual: Double? = null
)

data class UserProfileDto(
    val id: String,
    val username: String,
    val budget: Double = 50000.0,
    val latestCalibration: BodyCalibrationDto? = null,
    val createdAt: String = "",
    val updatedAt: String = ""
)

data class UpdateUserRequestDto(
    val username: String? = null,
    val password: String? = null,
    val budget: Double? = null
)

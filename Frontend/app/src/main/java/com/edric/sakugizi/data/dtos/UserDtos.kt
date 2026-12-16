package com.edric.sakugizi.data.dtos

data class MacroTargetsDto(
    val goalKcal: Int = 1800,
    val carbsGrams: Int = 225,
    val proteinGrams: Int = 113,
    val fatGrams: Int = 50
)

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

data class CreateBodyCalibrationRequestDto(
    val height: Double,
    val weight: Double,
    val activityLevel: Double,
    val targetGoal: String,
    val tdeeCalibration: Int? = null,
    val tdeeActual: Double? = null
)

data class UpdateBodyCalibrationRequestDto(
    val height: Double? = null,
    val weight: Double? = null,
    val activityLevel: Double? = null,
    val targetGoal: String? = null,
    val tdeeCalibration: Int? = null,
    val tdeeActual: Double? = null
)

data class UserProfileDto(
    val id: String,
    val username: String,
    val budget: Long = 50000L,
    val birthday: String = "",
    val sex: String = "MALE",
    val age: Int = 0,
    val latestCalibration: BodyCalibrationDto? = null,
    val createdAt: String = "",
    val updatedAt: String = ""
)

data class UpdateUserRequestDto(
    val username: String? = null,
    val password: String? = null,
    val budget: Long? = null,
    val birthday: String? = null,
    val sex: String? = null
)

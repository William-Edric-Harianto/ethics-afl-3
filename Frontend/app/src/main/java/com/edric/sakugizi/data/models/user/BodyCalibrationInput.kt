package com.edric.sakugizi.data.models.user

data class BodyCalibrationInput(
    val height: Double,
    val weight: Double,
    val activityLevel: Double,
    val targetGoal: String,
    val tdeeCalibration: Int? = null,
    val tdeeActual: Double? = null
)

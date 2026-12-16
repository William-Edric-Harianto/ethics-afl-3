package com.edric.sakugizi.data.models.user

data class UserProfile(
    val id: String,
    val username: String,
    val budget: Long = 50000L,
    val birthday: String = "",
    val sex: String = "MALE",
    val age: Int = 0,
    val latestCalibration: BodyCalibration? = null
)

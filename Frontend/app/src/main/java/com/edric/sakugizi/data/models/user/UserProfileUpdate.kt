package com.edric.sakugizi.data.models.user

data class UserProfileUpdate(
    val username: String? = null,
    val password: String? = null,
    val budget: Long? = null,
    val birthday: String? = null,
    val sex: String? = null
)

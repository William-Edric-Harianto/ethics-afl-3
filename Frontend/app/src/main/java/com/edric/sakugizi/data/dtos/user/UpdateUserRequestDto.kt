package com.edric.sakugizi.data.dtos.user

data class UpdateUserRequestDto(
    val username: String? = null,
    val password: String? = null,
    val budget: Long? = null,
    val birthday: String? = null,
    val sex: String? = null
)

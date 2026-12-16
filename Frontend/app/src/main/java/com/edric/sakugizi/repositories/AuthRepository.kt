package com.edric.sakugizi.repositories

import com.edric.sakugizi.dtos.CredentialsDto
import com.edric.sakugizi.dtos.RegisterRequestDto
import com.edric.sakugizi.models.AuthSession
import com.edric.sakugizi.services.AuthService

class AuthRepository(private val api: AuthService) {
    suspend fun login(username: String, password: String): AuthSession =
        api.login(CredentialsDto(username = username.trim().lowercase(), password = password)).toModel()

    suspend fun register(
        username: String,
        password: String,
        birthday: String,
        sex: String,
        budget: Long? = null
    ): AuthSession = api.register(
        RegisterRequestDto(
            username = username.trim().lowercase(),
            password = password,
            birthday = birthday.trim(),
            sex = sex.trim().uppercase(),
            budget = budget
        )
    ).toModel()
}

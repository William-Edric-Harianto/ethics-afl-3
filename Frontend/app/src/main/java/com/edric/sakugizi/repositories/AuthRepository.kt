package com.edric.sakugizi.repositories

import com.edric.sakugizi.models.CredentialsDto
import com.edric.sakugizi.models.RegisterRequestDto
import com.edric.sakugizi.services.AuthService

class AuthRepository(private val api: AuthService) {
    suspend fun login(username: String, password: String) =
        api.login(CredentialsDto(username = username.trim().lowercase(), password = password))

    suspend fun register(username: String, password: String, budget: Double? = null) =
        api.register(
            RegisterRequestDto(
                username = username.trim().lowercase(),
                password = password,
                budget = budget
            )
        )
}

package com.edric.sakugizi.repositories

import com.edric.sakugizi.models.CreateBodyCalibrationRequestDto
import com.edric.sakugizi.models.UpdateBodyCalibrationRequestDto
import com.edric.sakugizi.models.UpdateUserRequestDto
import com.edric.sakugizi.services.ProfileService

class ProfileRepository(private val api: ProfileService) {
    suspend fun me(token: String) = api.me("Bearer $token")

    suspend fun updateMe(token: String, request: UpdateUserRequestDto) =
        api.updateMe("Bearer $token", request)

    suspend fun bodyCalibrations(token: String) = api.bodyCalibrations("Bearer $token")

    suspend fun latestBodyCalibration(token: String) = api.latestBodyCalibration("Bearer $token")

    suspend fun createBodyCalibration(token: String, request: CreateBodyCalibrationRequestDto) =
        api.createBodyCalibration("Bearer $token", request)

    suspend fun updateBodyCalibration(
        token: String,
        id: String,
        request: UpdateBodyCalibrationRequestDto
    ) = api.updateBodyCalibration("Bearer $token", id, request)

    suspend fun deleteBodyCalibration(token: String, id: String) =
        api.deleteBodyCalibration("Bearer $token", id)

    suspend fun clearBodyCalibrations(token: String) =
        api.clearBodyCalibrations("Bearer $token")
}

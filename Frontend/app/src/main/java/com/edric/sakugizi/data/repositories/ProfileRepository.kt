package com.edric.sakugizi.data.repositories

import com.edric.sakugizi.data.remote.toDto
import com.edric.sakugizi.data.remote.toModel
import com.edric.sakugizi.data.models.user.BodyCalibration
import com.edric.sakugizi.data.models.user.BodyCalibrationInput
import com.edric.sakugizi.data.models.user.BodyCalibrationUpdate
import com.edric.sakugizi.data.models.user.UserProfile
import com.edric.sakugizi.data.models.user.UserProfileUpdate
import com.edric.sakugizi.services.ProfileService

class ProfileRepository(private val api: ProfileService) {
    suspend fun me(token: String): UserProfile =
        api.me("Bearer $token").toModel()

    suspend fun updateMe(token: String, update: UserProfileUpdate): UserProfile =
        api.updateMe("Bearer $token", update.toDto()).toModel()

    suspend fun bodyCalibrations(token: String): List<BodyCalibration> =
        api.bodyCalibrations("Bearer $token").map { it.toModel() }

    suspend fun latestBodyCalibration(token: String): BodyCalibration =
        api.latestBodyCalibration("Bearer $token").toModel()

    suspend fun createBodyCalibration(token: String, input: BodyCalibrationInput): BodyCalibration =
        api.createBodyCalibration("Bearer $token", input.toDto()).toModel()

    suspend fun updateBodyCalibration(
        token: String,
        id: String,
        update: BodyCalibrationUpdate
    ): BodyCalibration = api.updateBodyCalibration("Bearer $token", id, update.toDto()).toModel()

    suspend fun deleteBodyCalibration(token: String, id: String) =
        api.deleteBodyCalibration("Bearer $token", id)

    suspend fun clearBodyCalibrations(token: String) =
        api.clearBodyCalibrations("Bearer $token")
}

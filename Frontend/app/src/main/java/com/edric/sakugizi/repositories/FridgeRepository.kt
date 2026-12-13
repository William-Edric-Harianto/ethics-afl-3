package com.edric.sakugizi.repositories

import com.edric.sakugizi.models.AddFridgeItemRequestDto
import com.edric.sakugizi.models.FridgeEntryDto
import com.edric.sakugizi.models.SubtractFridgeItemRequestDto
import com.edric.sakugizi.models.UpdateFridgeItemRequestDto
import com.edric.sakugizi.services.FridgeService
import retrofit2.HttpException

class FridgeRepository(private val api: FridgeService) {
    suspend fun list(token: String, search: String? = null) =
        api.listFridge("Bearer $token", search?.trim()?.ifEmpty { null })

    suspend fun get(token: String, id: String) =
        api.getFridgeItem("Bearer $token", id)

    suspend fun add(token: String, ingredientId: String, unitId: String, quantity: Double) =
        api.add("Bearer $token", AddFridgeItemRequestDto(ingredientId, unitId, quantity))

    suspend fun update(token: String, id: String, request: UpdateFridgeItemRequestDto) =
        api.update("Bearer $token", id, request)

    /**
     * Subtracts [amount] from a fridge entry.
     * Returns the updated [FridgeEntryDto] (HTTP 200) or null if the entry was depleted and removed (HTTP 204).
     */
    suspend fun subtract(token: String, id: String, amount: Double): FridgeEntryDto? {
        val response = api.subtract("Bearer $token", id, SubtractFridgeItemRequestDto(amount))
        if (!response.isSuccessful) {
            throw HttpException(response)
        }
        if (response.code() == 204) {
            return null
        }
        return response.body()
    }

    suspend fun delete(token: String, id: String) =
        api.deleteFridgeItem("Bearer $token", id)

    suspend fun clearAll(token: String) =
        api.clearAll("Bearer $token")
}

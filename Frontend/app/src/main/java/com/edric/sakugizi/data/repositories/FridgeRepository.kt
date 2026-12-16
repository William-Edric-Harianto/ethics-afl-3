package com.edric.sakugizi.data.repositories

import com.edric.sakugizi.data.dtos.fridge.AddFridgeItemRequestDto
import com.edric.sakugizi.data.dtos.fridge.SubtractFridgeItemRequestDto
import com.edric.sakugizi.data.remote.toDto
import com.edric.sakugizi.data.remote.toModel
import com.edric.sakugizi.data.models.fridge.FridgeEntry
import com.edric.sakugizi.data.models.fridge.FridgeEntryUpdate
import com.edric.sakugizi.data.models.fridge.FridgeList
import com.edric.sakugizi.services.FridgeService
import retrofit2.HttpException

class FridgeRepository(private val api: FridgeService) {
    suspend fun list(token: String, search: String? = null): FridgeList =
        api.listFridge("Bearer $token", search?.trim()?.ifEmpty { null }).toModel()

    suspend fun get(token: String, id: String): FridgeEntry =
        api.getFridgeItem("Bearer $token", id).toModel()

    suspend fun add(token: String, ingredientId: String, unit: String, quantity: Double): FridgeEntry =
        api.add("Bearer $token", AddFridgeItemRequestDto(ingredientId, unit, quantity)).toModel()

    suspend fun update(token: String, id: String, update: FridgeEntryUpdate): FridgeEntry =
        api.update("Bearer $token", id, update.toDto()).toModel()

    /**
     * Subtracts [amount] from a fridge entry.
     * Returns the updated [FridgeEntry] (HTTP 200) or null if the entry was depleted and removed (HTTP 204).
     */
    suspend fun subtract(token: String, id: String, amount: Double): FridgeEntry? {
        val response = api.subtract("Bearer $token", id, SubtractFridgeItemRequestDto(amount))
        if (!response.isSuccessful) {
            throw HttpException(response)
        }
        if (response.code() == 204) {
            return null
        }
        return response.body()?.toModel()
    }

    suspend fun delete(token: String, id: String) =
        api.deleteFridgeItem("Bearer $token", id)

    suspend fun clearAll(token: String) =
        api.clearAll("Bearer $token")
}

package com.edric.sakugizi.repositories

import com.edric.sakugizi.services.ReferenceService

class ReferenceRepository(private val api: ReferenceService) {
    suspend fun units() = api.units()
    suspend fun mealSlots() = api.mealSlots()
    suspend fun ingredients(search: String? = null) = api.ingredients(search?.trim()?.ifEmpty { null })
    suspend fun ingredient(id: String) = api.ingredient(id)
    suspend fun recipes(search: String? = null) = api.recipes(search?.trim()?.ifEmpty { null })
    suspend fun recipe(id: String) = api.recipe(id)
}

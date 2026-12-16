package com.edric.sakugizi.data.repositories

import com.edric.sakugizi.data.remote.toModel
import com.edric.sakugizi.data.models.reference.Ingredient
import com.edric.sakugizi.data.models.reference.MealSlot
import com.edric.sakugizi.data.models.reference.Recipe
import com.edric.sakugizi.services.ReferenceService

class ReferenceRepository(private val api: ReferenceService) {
    suspend fun units(): List<String> = api.units()

    suspend fun mealSlots(): List<MealSlot> = api.mealSlots().map { it.toModel() }

    suspend fun ingredients(search: String? = null): List<Ingredient> =
        api.ingredients(search?.trim()?.ifEmpty { null }).map { it.toModel() }

    suspend fun ingredient(id: String): Ingredient = api.ingredient(id).toModel()

    suspend fun recipes(search: String? = null): List<Recipe> =
        api.recipes(search?.trim()?.ifEmpty { null }).map { it.toModel() }

    suspend fun recipe(id: String): Recipe = api.recipe(id).toModel()
}

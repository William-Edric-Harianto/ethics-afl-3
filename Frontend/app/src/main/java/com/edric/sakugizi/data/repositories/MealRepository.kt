package com.edric.sakugizi.data.repositories

import com.edric.sakugizi.data.remote.toDto
import com.edric.sakugizi.data.remote.toModel
import com.edric.sakugizi.data.models.mealhistory.CustomMeal
import com.edric.sakugizi.data.models.mealhistory.CustomMealInput
import com.edric.sakugizi.data.models.mealhistory.MealHistory
import com.edric.sakugizi.data.models.mealhistory.MealHistoryInput
import com.edric.sakugizi.data.models.mealhistory.MealHistorySummary
import com.edric.sakugizi.data.models.mealhistory.MealHistoryUpdate
import com.edric.sakugizi.services.MealService

class MealRepository(private val api: MealService) {
    suspend fun listHistory(
        token: String,
        date: String? = null,
        startDate: String? = null,
        endDate: String? = null,
        mealSlotId: String? = null
    ): List<MealHistory> = api.listHistory("Bearer $token", date, startDate, endDate, mealSlotId)
        .map { it.toModel() }

    suspend fun summary(
        token: String,
        date: String? = null,
        period: String = "daily"
    ): MealHistorySummary = api.summary("Bearer $token", date, period).toModel()

    suspend fun getHistory(token: String, id: String): MealHistory =
        api.getHistory("Bearer $token", id).toModel()

    suspend fun createHistory(token: String, input: MealHistoryInput): MealHistory =
        api.createHistory("Bearer $token", input.toDto()).toModel()

    suspend fun updateHistory(token: String, id: String, update: MealHistoryUpdate): MealHistory =
        api.updateHistory("Bearer $token", id, update.toDto()).toModel()

    suspend fun deleteHistory(token: String, id: String) =
        api.deleteHistory("Bearer $token", id)

    suspend fun listCustomMeals(token: String): List<CustomMeal> =
        api.listCustomMeals("Bearer $token").map { it.toModel() }

    suspend fun createCustomMeal(token: String, input: CustomMealInput): CustomMeal =
        api.createCustomMeal("Bearer $token", input.toDto()).toModel()

    suspend fun deleteCustomMeal(token: String, id: String) =
        api.deleteCustomMeal("Bearer $token", id)
}

package com.edric.sakugizi.repositories

import com.edric.sakugizi.models.CreateCustomMealRequestDto
import com.edric.sakugizi.models.CreateMealHistoryRequestDto
import com.edric.sakugizi.models.UpdateMealHistoryRequestDto
import com.edric.sakugizi.services.MealService

class MealRepository(private val api: MealService) {
    suspend fun listHistory(
        token: String,
        date: String? = null,
        startDate: String? = null,
        endDate: String? = null,
        mealSlotId: String? = null
    ) = api.listHistory("Bearer $token", date, startDate, endDate, mealSlotId)

    suspend fun summary(
        token: String,
        date: String? = null,
        period: String = "daily"
    ) = api.summary("Bearer $token", date, period)

    suspend fun getHistory(token: String, id: String) =
        api.getHistory("Bearer $token", id)

    suspend fun createHistory(token: String, request: CreateMealHistoryRequestDto) =
        api.createHistory("Bearer $token", request)

    suspend fun updateHistory(token: String, id: String, request: UpdateMealHistoryRequestDto) =
        api.updateHistory("Bearer $token", id, request)

    suspend fun deleteHistory(token: String, id: String) =
        api.deleteHistory("Bearer $token", id)

    suspend fun listCustomMeals(token: String) =
        api.listCustomMeals("Bearer $token")

    suspend fun createCustomMeal(token: String, request: CreateCustomMealRequestDto) =
        api.createCustomMeal("Bearer $token", request)

    suspend fun deleteCustomMeal(token: String, id: String) =
        api.deleteCustomMeal("Bearer $token", id)
}

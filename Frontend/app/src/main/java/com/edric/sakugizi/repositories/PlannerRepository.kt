package com.edric.sakugizi.repositories

import com.edric.sakugizi.models.CreateMealPlanRequestDto
import com.edric.sakugizi.models.EatPlannedMealRequestDto
import com.edric.sakugizi.models.GenerateMealPlanRequestDto
import com.edric.sakugizi.models.UpdatePlannedMealRequestDto
import com.edric.sakugizi.services.PlannerService

class PlannerRepository(private val api: PlannerService) {
    suspend fun list(token: String) = api.listMealPlans("Bearer $token")

    suspend fun get(token: String, id: String) = api.getMealPlan("Bearer $token", id)

    suspend fun create(token: String, request: CreateMealPlanRequestDto) =
        api.create("Bearer $token", request)

    suspend fun generate(token: String, request: GenerateMealPlanRequestDto) =
        api.generate("Bearer $token", request)

    suspend fun delete(token: String, id: String) =
        api.deleteMealPlan("Bearer $token", id)

    suspend fun updatePlannedMeal(
        token: String,
        planId: String,
        plannedMealId: String,
        request: UpdatePlannedMealRequestDto
    ) = api.updatePlannedMeal("Bearer $token", planId, plannedMealId, request)

    suspend fun eatPlannedMeal(
        token: String,
        planId: String,
        plannedMealId: String,
        deductFridge: Boolean = false,
        eatenAt: String? = null
    ) = api.eatPlannedMeal(
        "Bearer $token",
        planId,
        plannedMealId,
        EatPlannedMealRequestDto(deductFridge = deductFridge, eatenAt = eatenAt)
    )
}

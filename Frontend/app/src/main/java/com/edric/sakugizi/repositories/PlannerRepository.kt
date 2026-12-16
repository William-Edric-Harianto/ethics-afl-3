package com.edric.sakugizi.repositories

import com.edric.sakugizi.dtos.EatPlannedMealRequestDto
import com.edric.sakugizi.models.EatPlannedMealResult
import com.edric.sakugizi.models.GenerateMealPlanOptions
import com.edric.sakugizi.models.MealPlan
import com.edric.sakugizi.models.MealPlanInput
import com.edric.sakugizi.models.PlannedMeal
import com.edric.sakugizi.models.PlannedMealUpdate
import com.edric.sakugizi.services.PlannerService

class PlannerRepository(private val api: PlannerService) {
    suspend fun list(token: String): List<MealPlan> =
        api.listMealPlans("Bearer $token").map { it.toModel() }

    suspend fun get(token: String, id: String): MealPlan =
        api.getMealPlan("Bearer $token", id).toModel()

    suspend fun create(token: String, input: MealPlanInput): MealPlan =
        api.create("Bearer $token", input.toDto()).toModel()

    suspend fun generate(token: String, options: GenerateMealPlanOptions): MealPlan =
        api.generate("Bearer $token", options.toDto()).toModel()

    suspend fun delete(token: String, id: String) =
        api.deleteMealPlan("Bearer $token", id)

    suspend fun updatePlannedMeal(
        token: String,
        planId: String,
        plannedMealId: String,
        update: PlannedMealUpdate
    ): PlannedMeal = api.updatePlannedMeal("Bearer $token", planId, plannedMealId, update.toDto()).toModel()

    suspend fun eatPlannedMeal(
        token: String,
        planId: String,
        plannedMealId: String,
        deductFridge: Boolean = false,
        eatenAt: String? = null
    ): EatPlannedMealResult = api.eatPlannedMeal(
        "Bearer $token",
        planId,
        plannedMealId,
        EatPlannedMealRequestDto(deductFridge = deductFridge, eatenAt = eatenAt)
    ).toModel()
}

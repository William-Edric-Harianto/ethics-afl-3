package com.edric.sakugizi.data.repositories

import com.edric.sakugizi.data.dtos.mealplan.EatPlannedMealRequestDto
import com.edric.sakugizi.data.remote.toDto
import com.edric.sakugizi.data.remote.toModel
import com.edric.sakugizi.data.models.mealplan.EatPlannedMealResult
import com.edric.sakugizi.data.models.mealplan.GenerateMealPlanOptions
import com.edric.sakugizi.data.models.mealplan.MealPlan
import com.edric.sakugizi.data.models.mealplan.MealPlanInput
import com.edric.sakugizi.data.models.mealplan.PlannedMeal
import com.edric.sakugizi.data.models.mealplan.PlannedMealUpdate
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

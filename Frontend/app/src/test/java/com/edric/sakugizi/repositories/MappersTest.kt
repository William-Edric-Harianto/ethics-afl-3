package com.edric.sakugizi.repositories

import com.edric.sakugizi.data.dtos.auth.AuthResponseDto
import com.edric.sakugizi.data.dtos.user.BodyCalibrationDto
import com.edric.sakugizi.data.dtos.calculator.CalculatorItemDto
import com.edric.sakugizi.data.dtos.calculator.CalculatorResultDto
import com.edric.sakugizi.data.dtos.mealhistory.CustomMealDto
import com.edric.sakugizi.data.dtos.mealhistory.DailyNutritionPointDto
import com.edric.sakugizi.data.dtos.mealplan.EatPlannedMealResponseDto
import com.edric.sakugizi.data.dtos.fridge.FridgeEntryDto
import com.edric.sakugizi.data.dtos.fridge.FridgeListDto
import com.edric.sakugizi.data.dtos.reference.IngredientDto
import com.edric.sakugizi.data.dtos.reference.MacroEnergyShareDto
import com.edric.sakugizi.data.dtos.user.MacroTargetsDto
import com.edric.sakugizi.data.dtos.mealhistory.MealHistoryDto
import com.edric.sakugizi.data.dtos.mealhistory.MealHistorySummaryDto
import com.edric.sakugizi.data.dtos.mealplan.MealPlanDto
import com.edric.sakugizi.data.dtos.reference.MealSlotDto
import com.edric.sakugizi.data.dtos.mealplan.MissingIngredientDto
import com.edric.sakugizi.data.dtos.reference.NutritionSummaryDto
import com.edric.sakugizi.data.dtos.mealplan.PlannedMealDto
import com.edric.sakugizi.data.dtos.reference.RecipeDto
import com.edric.sakugizi.data.dtos.reference.RecipeIngredientDto
import com.edric.sakugizi.data.dtos.user.UserProfileDto
import com.edric.sakugizi.data.models.user.BodyCalibrationInput
import com.edric.sakugizi.data.models.user.BodyCalibrationUpdate
import com.edric.sakugizi.data.models.mealhistory.CustomMealInput
import com.edric.sakugizi.data.models.fridge.FridgeEntryUpdate
import com.edric.sakugizi.data.models.mealplan.GenerateMealPlanOptions
import com.edric.sakugizi.data.models.reference.IngredientLine
import com.edric.sakugizi.data.models.mealhistory.MealHistoryInput
import com.edric.sakugizi.data.models.mealhistory.MealHistoryUpdate
import com.edric.sakugizi.data.models.mealplan.MealPlanInput
import com.edric.sakugizi.data.models.mealplan.PlannedMealInput
import com.edric.sakugizi.data.models.mealplan.PlannedMealUpdate
import com.edric.sakugizi.data.models.reference.SakuUnits
import com.edric.sakugizi.data.models.user.UserProfileUpdate
import com.edric.sakugizi.data.remote.toDto
import com.edric.sakugizi.data.remote.toModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MappersTest {

    private val slotDto = MealSlotDto("s1", "Sarapan", "2026-01-01T00:00:00Z", "2026-01-01T00:00:00Z")
    private val ingredientDto = IngredientDto(
        id = "i1",
        name = "Beras putih",
        price = 1645L,
        protein = 7.0,
        calorie = 360.0,
        fat = 1.0,
        carbs = 79.0,
        grams = 100.0,
        milliliters = 0.0,
        imagePath = "/images/ingredient/rice.png",
        createdAt = "2026-01-01T00:00:00Z",
        updatedAt = "2026-01-01T00:00:00Z"
    )
    private val nutritionDto = NutritionSummaryDto(
        calories = 360,
        protein = 7.0,
        carbs = 79.0,
        fat = 1.0,
        estimatedPrice = 1645.0,
        macroEnergyShare = MacroEnergyShareDto(90, 8, 2)
    )
    private val recipeIngredientDto = RecipeIngredientDto(
        id = "ri1",
        quantity = 100.0,
        unit = SakuUnits.GRAM,
        ingredientId = "i1",
        ingredient = ingredientDto,
        calories = 360.0,
        protein = 7.0,
        carbs = 79.0,
        fat = 1.0,
        estimatedPrice = 1645.0
    )
    private val recipeDto = RecipeDto(
        id = "r1",
        name = "Nasi Putih",
        imagePath = "/images/recipe/rice.png",
        ingredients = listOf(recipeIngredientDto),
        nutrition = nutritionDto,
        createdAt = "2026-01-01T00:00:00Z",
        updatedAt = "2026-01-01T00:00:00Z"
    )

    @Test
    fun `response DTOs map cleanly to domain models`() {
        assertEquals("tok-123", AuthResponseDto("tok-123").toModel().accessToken)

        val calDto = BodyCalibrationDto(
            id = "bc1",
            height = 165.0,
            weight = 58.0,
            activityLevel = 1.55,
            tdeeEstimate = 2100.0,
            tdeeActual = 2150.0,
            bmrEstimate = 1350.0,
            targetGoal = "Pertahankan Berat Badan",
            suggestedGoalKcal = 2150,
            macroTargets = MacroTargetsDto(2150, 269, 134, 60),
            lastUpdated = "2026-01-01T00:00:00Z",
            userId = "u1"
        )
        val user = UserProfileDto(
            id = "u1",
            username = "rani",
            budget = 45000L,
            birthday = "2004-05-10",
            sex = "FEMALE",
            age = 22,
            latestCalibration = calDto
        ).toModel()
        assertEquals("rani", user.username)
        assertEquals(2150, user.latestCalibration?.suggestedGoalKcal)
        assertEquals(269, user.latestCalibration?.macroTargets?.carbsGrams)

        val calc = CalculatorResultDto(
            name = "Nasi Putih",
            portionScaling = 1.5,
            items = listOf(CalculatorItemDto("i1", "Beras putih", SakuUnits.GRAM, 150.0, 540.0, 10.5, 118.5, 1.5, 2467.5)),
            nutrition = nutritionDto
        ).toModel()
        assertEquals(1.5, calc.portionScaling, 0.001)
        assertEquals(1, calc.items.size)
        assertEquals(90, calc.nutrition.macroEnergyShare.carbsPercent)

        val fridge = FridgeListDto(
            items = listOf(FridgeEntryDto("f1", "u1", 500.0, SakuUnits.GRAM, "i1", ingredientDto, 8225.0)),
            totalItems = 1,
            totalEstimatedValue = 8225.0
        ).toModel()
        assertEquals(1, fridge.totalItems)
        assertEquals("Beras putih", fridge.items.single().ingredient.name)

        val customMealDto = CustomMealDto("cm1", "Omelet", listOf(recipeIngredientDto), nutritionDto)
        val historyDto = MealHistoryDto(
            id = "mh1",
            userId = "u1",
            eatenAt = "2026-12-13T07:30:00.000Z",
            mealSlotId = "s1",
            mealSlot = slotDto,
            recipeId = "r1",
            customMealId = null,
            recipe = recipeDto,
            customMeal = customMealDto,
            nutrition = nutritionDto
        )
        val history = historyDto.toModel()
        assertEquals("Sarapan", history.mealSlot.name)
        assertEquals("Nasi Putih", history.recipe?.name)
        assertEquals("Omelet", history.customMeal?.name)

        val summary = MealHistorySummaryDto(
            period = "weekly",
            startDate = "2026-12-07",
            endDate = "2026-12-13",
            daysCount = 7,
            averageCalories = 360,
            totalCalories = 2520,
            dailyBreakdown = listOf(DailyNutritionPointDto("2026-12-13", 360, 7.0, 79.0, 1.0, 1))
        ).toModel()
        assertEquals(1, summary.dailyBreakdown.size)
        assertEquals(360, summary.dailyBreakdown.single().calories)

        val plannedDto = PlannedMealDto(
            id = "pm1",
            mealPlanId = "mp1",
            recipeId = "r1",
            mealSlotId = "s1",
            date = "2026-12-13",
            portionScaling = 1.0,
            isEaten = true,
            mealSlot = slotDto,
            recipe = recipeDto,
            nutrition = nutritionDto,
            missingIngredients = listOf(MissingIngredientDto("i1", "Beras putih", SakuUnits.GRAM, 100.0, 50.0, 50.0))
        )
        val plan = MealPlanDto("mp1", "u1", listOf(plannedDto), 360, 1645.0).toModel()
        assertEquals(1, plan.plannedMeals.size)
        assertEquals(50.0, plan.plannedMeals.single().missingIngredients.single().missingQuantity, 0.001)

        val eatResult = EatPlannedMealResponseDto(plannedDto, historyDto).toModel()
        assertTrue(eatResult.plannedMeal.isEaten)
        assertEquals("mh1", eatResult.mealHistory.id)
    }

    @Test
    fun `domain input and update models map cleanly to request DTOs`() {
        val userDto = UserProfileUpdate(username = "new_user", budget = 35000L).toDto()
        assertEquals("new_user", userDto.username)
        assertEquals(35000L, userDto.budget)

        val calInputDto = BodyCalibrationInput(170.0, 65.0, 1.55, "Turun Berat Badan", -50).toDto()
        assertEquals(170.0, calInputDto.height, 0.001)
        assertEquals(-50, calInputDto.tdeeCalibration)

        val calUpdateDto = BodyCalibrationUpdate(targetGoal = "Naik Berat Badan").toDto()
        assertEquals("Naik Berat Badan", calUpdateDto.targetGoal)

        val fridgeUpdateDto = FridgeEntryUpdate(quantity = 200.0, unit = SakuUnits.GRAM).toDto()
        assertEquals(200.0, fridgeUpdateDto.quantity ?: 0.0, 0.001)

        val mealInputDto = MealHistoryInput(
            mealSlotId = "s1",
            customMeal = CustomMealInput("Campur", listOf(IngredientLine("i1", SakuUnits.GRAM, 100.0)))
        ).toDto()
        assertNotNull(mealInputDto.customMeal)
        assertEquals(100.0, mealInputDto.customMeal!!.ingredients.single().quantity, 0.001)

        val mealUpdateDto = MealHistoryUpdate(mealSlotId = "s2").toDto()
        assertEquals("s2", mealUpdateDto.mealSlotId)

        val planInputDto = MealPlanInput(listOf(PlannedMealInput("r1", "s1", "2026-12-13", 1.2, false))).toDto()
        assertEquals(1, planInputDto.plannedMeals.size)

        val genDto = GenerateMealPlanOptions(horizon = "MULTI_DAY", days = 3, useBudget = true).toDto()
        assertEquals("MULTI_DAY", genDto.horizon)
        assertEquals(3, genDto.days)

        val pmUpdateDto = PlannedMealUpdate(recipeId = "r2", portionScaling = 0.8).toDto()
        assertEquals("r2", pmUpdateDto.recipeId)
    }
}

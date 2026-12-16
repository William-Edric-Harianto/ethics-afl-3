package com.edric.sakugizi.data.remote

import com.edric.sakugizi.data.dtos.auth.AuthResponseDto
import com.edric.sakugizi.data.dtos.user.BodyCalibrationDto
import com.edric.sakugizi.data.dtos.calculator.CalculatorItemDto
import com.edric.sakugizi.data.dtos.calculator.CalculatorResultDto
import com.edric.sakugizi.data.dtos.user.CreateBodyCalibrationRequestDto
import com.edric.sakugizi.data.dtos.mealhistory.CreateCustomMealRequestDto
import com.edric.sakugizi.data.dtos.mealhistory.CreateMealHistoryRequestDto
import com.edric.sakugizi.data.dtos.mealplan.CreateMealPlanRequestDto
import com.edric.sakugizi.data.dtos.mealhistory.CustomMealDto
import com.edric.sakugizi.data.dtos.mealhistory.DailyNutritionPointDto
import com.edric.sakugizi.data.dtos.mealplan.EatPlannedMealResponseDto
import com.edric.sakugizi.data.dtos.fridge.FridgeEntryDto
import com.edric.sakugizi.data.dtos.fridge.FridgeListDto
import com.edric.sakugizi.data.dtos.mealplan.GenerateMealPlanRequestDto
import com.edric.sakugizi.data.dtos.reference.IngredientDto
import com.edric.sakugizi.data.dtos.reference.IngredientLineRequestDto
import com.edric.sakugizi.data.dtos.reference.MacroEnergyShareDto
import com.edric.sakugizi.data.dtos.user.MacroTargetsDto
import com.edric.sakugizi.data.dtos.mealhistory.MealHistoryDto
import com.edric.sakugizi.data.dtos.mealhistory.MealHistorySummaryDto
import com.edric.sakugizi.data.dtos.mealplan.MealPlanDto
import com.edric.sakugizi.data.dtos.reference.MealSlotDto
import com.edric.sakugizi.data.dtos.mealplan.MissingIngredientDto
import com.edric.sakugizi.data.dtos.reference.NutritionSummaryDto
import com.edric.sakugizi.data.dtos.mealplan.PlannedMealDto
import com.edric.sakugizi.data.dtos.mealplan.PlannedMealInputDto
import com.edric.sakugizi.data.dtos.reference.RecipeDto
import com.edric.sakugizi.data.dtos.reference.RecipeIngredientDto
import com.edric.sakugizi.data.dtos.user.UpdateBodyCalibrationRequestDto
import com.edric.sakugizi.data.dtos.fridge.UpdateFridgeItemRequestDto
import com.edric.sakugizi.data.dtos.mealhistory.UpdateMealHistoryRequestDto
import com.edric.sakugizi.data.dtos.mealplan.UpdatePlannedMealRequestDto
import com.edric.sakugizi.data.dtos.user.UpdateUserRequestDto
import com.edric.sakugizi.data.dtos.user.UserProfileDto
import com.edric.sakugizi.data.models.auth.AuthSession
import com.edric.sakugizi.data.models.user.BodyCalibration
import com.edric.sakugizi.data.models.user.BodyCalibrationInput
import com.edric.sakugizi.data.models.user.BodyCalibrationUpdate
import com.edric.sakugizi.data.models.calculator.CalculatorItem
import com.edric.sakugizi.data.models.calculator.CalculatorResult
import com.edric.sakugizi.data.models.mealhistory.CustomMeal
import com.edric.sakugizi.data.models.mealhistory.CustomMealInput
import com.edric.sakugizi.data.models.mealhistory.DailyNutritionPoint
import com.edric.sakugizi.data.models.mealplan.EatPlannedMealResult
import com.edric.sakugizi.data.models.fridge.FridgeEntry
import com.edric.sakugizi.data.models.fridge.FridgeEntryUpdate
import com.edric.sakugizi.data.models.fridge.FridgeList
import com.edric.sakugizi.data.models.mealplan.GenerateMealPlanOptions
import com.edric.sakugizi.data.models.reference.Ingredient
import com.edric.sakugizi.data.models.reference.IngredientLine
import com.edric.sakugizi.data.models.reference.MacroEnergyShare
import com.edric.sakugizi.data.models.user.MacroTargets
import com.edric.sakugizi.data.models.mealhistory.MealHistory
import com.edric.sakugizi.data.models.mealhistory.MealHistoryInput
import com.edric.sakugizi.data.models.mealhistory.MealHistorySummary
import com.edric.sakugizi.data.models.mealhistory.MealHistoryUpdate
import com.edric.sakugizi.data.models.mealplan.MealPlan
import com.edric.sakugizi.data.models.mealplan.MealPlanInput
import com.edric.sakugizi.data.models.reference.MealSlot
import com.edric.sakugizi.data.models.mealplan.MissingIngredient
import com.edric.sakugizi.data.models.reference.NutritionSummary
import com.edric.sakugizi.data.models.mealplan.PlannedMeal
import com.edric.sakugizi.data.models.mealplan.PlannedMealInput
import com.edric.sakugizi.data.models.mealplan.PlannedMealUpdate
import com.edric.sakugizi.data.models.reference.Recipe
import com.edric.sakugizi.data.models.reference.RecipeIngredient
import com.edric.sakugizi.data.models.user.UserProfile
import com.edric.sakugizi.data.models.user.UserProfileUpdate

private fun <T> safeList(value: List<T>?): List<T> = value ?: emptyList()
private fun safeString(value: String?, fallback: String = ""): String = value ?: fallback
private fun <T> safeObj(value: T?, fallback: () -> T): T = value ?: fallback()

fun AuthResponseDto.toModel(): AuthSession = AuthSession(
    accessToken = accessToken
)

fun MealSlotDto.toModel(): MealSlot = MealSlot(
    id = id,
    name = name
)

fun MacroEnergyShareDto.toModel(): MacroEnergyShare = MacroEnergyShare(
    carbsPercent = carbsPercent,
    proteinPercent = proteinPercent,
    fatPercent = fatPercent
)

fun NutritionSummaryDto.toModel(): NutritionSummary = NutritionSummary(
    calories = calories,
    protein = protein,
    carbs = carbs,
    fat = fat,
    estimatedPrice = estimatedPrice,
    macroEnergyShare = safeObj(macroEnergyShare) { MacroEnergyShareDto() }.toModel()
)

fun IngredientDto.toModel(): Ingredient = Ingredient(
    id = id,
    name = name,
    price = price,
    protein = protein,
    calorie = calorie,
    fat = fat,
    carbs = carbs,
    grams = grams,
    milliliters = milliliters,
    imagePath = imagePath
)

fun IngredientLine.toDto(): IngredientLineRequestDto = IngredientLineRequestDto(
    ingredientId = ingredientId,
    unit = unit,
    quantity = quantity
)

fun RecipeIngredientDto.toModel(): RecipeIngredient = RecipeIngredient(
    id = id,
    quantity = quantity,
    unit = unit,
    ingredientId = ingredientId,
    ingredient = ingredient.toModel(),
    calories = calories,
    protein = protein,
    carbs = carbs,
    fat = fat,
    estimatedPrice = estimatedPrice
)

fun RecipeDto.toModel(): Recipe = Recipe(
    id = id,
    name = name,
    imagePath = imagePath,
    ingredients = safeList(ingredients).map { it.toModel() },
    nutrition = safeObj(nutrition) { NutritionSummaryDto() }.toModel()
)

fun MacroTargetsDto.toModel(): MacroTargets = MacroTargets(
    goalKcal = goalKcal,
    carbsGrams = carbsGrams,
    proteinGrams = proteinGrams,
    fatGrams = fatGrams
)

fun BodyCalibrationDto.toModel(): BodyCalibration = BodyCalibration(
    id = id,
    height = height,
    weight = weight,
    activityLevel = activityLevel,
    tdeeEstimate = tdeeEstimate,
    tdeeActual = tdeeActual,
    bmrEstimate = bmrEstimate,
    targetGoal = targetGoal,
    suggestedGoalKcal = suggestedGoalKcal,
    macroTargets = safeObj(macroTargets) { MacroTargetsDto() }.toModel(),
    lastUpdated = safeString(lastUpdated),
    userId = safeString(userId)
)

fun BodyCalibrationInput.toDto(): CreateBodyCalibrationRequestDto = CreateBodyCalibrationRequestDto(
    height = height,
    weight = weight,
    activityLevel = activityLevel,
    targetGoal = targetGoal,
    tdeeCalibration = tdeeCalibration,
    tdeeActual = tdeeActual
)

fun BodyCalibrationUpdate.toDto(): UpdateBodyCalibrationRequestDto = UpdateBodyCalibrationRequestDto(
    height = height,
    weight = weight,
    activityLevel = activityLevel,
    targetGoal = targetGoal,
    tdeeCalibration = tdeeCalibration,
    tdeeActual = tdeeActual
)

fun UserProfileDto.toModel(): UserProfile = UserProfile(
    id = id,
    username = username,
    budget = budget,
    birthday = safeString(birthday),
    sex = safeString(sex, "MALE"),
    age = age,
    latestCalibration = latestCalibration?.toModel()
)

fun UserProfileUpdate.toDto(): UpdateUserRequestDto = UpdateUserRequestDto(
    username = username,
    password = password,
    budget = budget,
    birthday = birthday,
    sex = sex
)

fun CalculatorItemDto.toModel(): CalculatorItem = CalculatorItem(
    ingredientId = ingredientId,
    ingredientName = ingredientName,
    unit = unit,
    quantity = quantity,
    calories = calories,
    protein = protein,
    carbs = carbs,
    fat = fat,
    estimatedPrice = estimatedPrice
)

fun CalculatorResultDto.toModel(): CalculatorResult = CalculatorResult(
    name = name,
    portionScaling = portionScaling,
    items = safeList(items).map { it.toModel() },
    nutrition = safeObj(nutrition) { NutritionSummaryDto() }.toModel()
)

fun FridgeEntryDto.toModel(): FridgeEntry = FridgeEntry(
    id = id,
    userId = userId,
    quantity = quantity,
    unit = unit,
    ingredientId = ingredientId,
    ingredient = ingredient.toModel(),
    estimatedPrice = estimatedPrice
)

fun FridgeListDto.toModel(): FridgeList = FridgeList(
    items = safeList(items).map { it.toModel() },
    totalItems = totalItems,
    totalEstimatedValue = totalEstimatedValue
)

fun FridgeEntryUpdate.toDto(): UpdateFridgeItemRequestDto = UpdateFridgeItemRequestDto(
    quantity = quantity,
    unit = unit
)

fun CustomMealDto.toModel(): CustomMeal = CustomMeal(
    id = id,
    name = name,
    ingredients = safeList(ingredients).map { it.toModel() },
    nutrition = safeObj(nutrition) { NutritionSummaryDto() }.toModel()
)

fun CustomMealInput.toDto(): CreateCustomMealRequestDto = CreateCustomMealRequestDto(
    name = name,
    ingredients = ingredients.map { it.toDto() }
)

fun MealHistoryDto.toModel(): MealHistory = MealHistory(
    id = id,
    userId = userId,
    eatenAt = eatenAt,
    mealSlotId = mealSlotId,
    mealSlot = mealSlot.toModel(),
    recipeId = recipeId,
    customMealId = customMealId,
    recipe = recipe?.toModel(),
    customMeal = customMeal?.toModel(),
    nutrition = safeObj(nutrition) { NutritionSummaryDto() }.toModel()
)

fun MealHistoryInput.toDto(): CreateMealHistoryRequestDto = CreateMealHistoryRequestDto(
    mealSlotId = mealSlotId,
    eatenAt = eatenAt,
    recipeId = recipeId,
    customMealId = customMealId,
    customMeal = customMeal?.toDto()
)

fun MealHistoryUpdate.toDto(): UpdateMealHistoryRequestDto = UpdateMealHistoryRequestDto(
    mealSlotId = mealSlotId,
    eatenAt = eatenAt,
    recipeId = recipeId,
    customMealId = customMealId
)

fun DailyNutritionPointDto.toModel(): DailyNutritionPoint = DailyNutritionPoint(
    date = date,
    calories = calories,
    protein = protein,
    carbs = carbs,
    fat = fat,
    mealCount = mealCount
)

fun MealHistorySummaryDto.toModel(): MealHistorySummary = MealHistorySummary(
    period = safeString(period, "daily"),
    startDate = safeString(startDate),
    endDate = safeString(endDate),
    daysCount = daysCount,
    averageCalories = averageCalories,
    averageProtein = averageProtein,
    averageCarbs = averageCarbs,
    averageFat = averageFat,
    totalCalories = totalCalories,
    totalProtein = totalProtein,
    totalCarbs = totalCarbs,
    totalFat = totalFat,
    targets = safeObj(targets) { MacroTargetsDto() }.toModel(),
    dailyBreakdown = safeList(dailyBreakdown).map { it.toModel() }
)

fun MissingIngredientDto.toModel(): MissingIngredient = MissingIngredient(
    ingredientId = ingredientId,
    ingredientName = ingredientName,
    unit = unit,
    requiredQuantity = requiredQuantity,
    availableQuantity = availableQuantity,
    missingQuantity = missingQuantity
)

fun PlannedMealDto.toModel(): PlannedMeal = PlannedMeal(
    id = id,
    mealPlanId = mealPlanId,
    recipeId = recipeId,
    mealSlotId = mealSlotId,
    date = date,
    portionScaling = portionScaling,
    isEaten = isEaten,
    mealSlot = mealSlot.toModel(),
    recipe = recipe.toModel(),
    nutrition = safeObj(nutrition) { NutritionSummaryDto() }.toModel(),
    missingIngredients = safeList(missingIngredients).map { it.toModel() }
)

fun MealPlanDto.toModel(): MealPlan = MealPlan(
    id = id,
    userId = userId,
    plannedMeals = safeList(plannedMeals).map { it.toModel() },
    totalCalories = totalCalories,
    totalEstimatedPrice = totalEstimatedPrice
)

fun PlannedMealInput.toDto(): PlannedMealInputDto = PlannedMealInputDto(
    recipeId = recipeId,
    mealSlotId = mealSlotId,
    date = date,
    portionScaling = portionScaling,
    isEaten = isEaten
)

fun MealPlanInput.toDto(): CreateMealPlanRequestDto = CreateMealPlanRequestDto(
    plannedMeals = plannedMeals.map { it.toDto() }
)

fun GenerateMealPlanOptions.toDto(): GenerateMealPlanRequestDto = GenerateMealPlanRequestDto(
    horizon = horizon,
    days = days,
    mealSlotId = mealSlotId,
    startDate = startDate,
    useBudget = useBudget,
    prioritizeFridge = prioritizeFridge,
    dailyGoalKcal = dailyGoalKcal
)

fun PlannedMealUpdate.toDto(): UpdatePlannedMealRequestDto = UpdatePlannedMealRequestDto(
    recipeId = recipeId,
    mealSlotId = mealSlotId,
    date = date,
    portionScaling = portionScaling,
    isEaten = isEaten
)

fun EatPlannedMealResponseDto.toModel(): EatPlannedMealResult = EatPlannedMealResult(
    plannedMeal = plannedMeal.toModel(),
    mealHistory = mealHistory.toModel()
)

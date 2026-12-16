package com.edric.sakugizi.repositories

import com.edric.sakugizi.data.models.user.BodyCalibrationInput
import com.edric.sakugizi.data.models.user.BodyCalibrationUpdate
import com.edric.sakugizi.data.models.mealhistory.CustomMealInput
import com.edric.sakugizi.data.models.mealplan.GenerateMealPlanOptions
import com.edric.sakugizi.data.models.reference.IngredientLine
import com.edric.sakugizi.data.models.mealhistory.MealHistoryInput
import com.edric.sakugizi.data.models.mealplan.PlannedMealUpdate
import com.edric.sakugizi.data.models.reference.SakuUnits
import com.edric.sakugizi.data.models.user.UserProfileUpdate
import com.edric.sakugizi.data.repositories.AuthRepository
import com.edric.sakugizi.data.repositories.CalculatorRepository
import com.edric.sakugizi.data.repositories.FridgeRepository
import com.edric.sakugizi.data.repositories.MealRepository
import com.edric.sakugizi.data.repositories.PlannerRepository
import com.edric.sakugizi.data.repositories.ProfileRepository
import com.edric.sakugizi.data.repositories.ReferenceRepository
import com.edric.sakugizi.services.AuthService
import com.edric.sakugizi.services.CalculatorService
import com.edric.sakugizi.services.FridgeService
import com.edric.sakugizi.services.MealService
import com.edric.sakugizi.services.PlannerService
import com.edric.sakugizi.services.ProfileService
import com.edric.sakugizi.services.ReferenceService
import com.edric.sakugizi.services.createRetrofit
import com.google.gson.JsonParser
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException

class SakuRepositoriesTest {
    private lateinit var server: MockWebServer
    private lateinit var authRepository: AuthRepository
    private lateinit var referenceRepository: ReferenceRepository
    private lateinit var calculatorRepository: CalculatorRepository
    private lateinit var profileRepository: ProfileRepository
    private lateinit var fridgeRepository: FridgeRepository
    private lateinit var mealRepository: MealRepository
    private lateinit var plannerRepository: PlannerRepository

    private val slotJson = """{"id":"s1","name":"Sarapan","createdAt":"2026-01-01T00:00:00Z","updatedAt":"2026-01-01T00:00:00Z"}"""
    private val ingredientJson = """{"id":"i1","name":"Beras putih","price":1645,"protein":7,"calorie":360,"fat":1,"carbs":79,"grams":100,"milliliters":0,"imagePath":"/images/ingredient/rice.png","createdAt":"2026-01-01T00:00:00Z","updatedAt":"2026-01-01T00:00:00Z"}"""
    private val nutritionJson = """{"calories":360,"protein":7,"carbs":79,"fat":1,"estimatedPrice":1645,"macroEnergyShare":{"carbsPercent":90,"proteinPercent":8,"fatPercent":2}}"""
    private val recipeJson = """{"id":"r1","name":"Nasi Putih","imagePath":"/images/recipe/rice.png","ingredients":[],"nutrition":$nutritionJson,"createdAt":"2026-01-01T00:00:00Z","updatedAt":"2026-01-01T00:00:00Z"}"""
    private val fridgeEntryJson = """{"id":"fi1","userId":"usr1","quantity":500,"unit":"gram","ingredientId":"i1","ingredient":$ingredientJson,"estimatedPrice":8225,"createdAt":"2026-01-01T00:00:00Z","updatedAt":"2026-01-01T00:00:00Z"}"""
    private val calibrationJson = """{"id":"bc1","height":160,"weight":55,"activityLevel":1.55,"tdeeEstimate":2139,"tdeeActual":2139,"bmrEstimate":1380,"targetGoal":"Pertahankan Berat Badan","suggestedGoalKcal":2139,"macroTargets":{"goalKcal":2139,"carbsGrams":267,"proteinGrams":134,"fatGrams":59},"lastUpdated":"2026-01-01T00:00:00Z","userId":"usr1","createdAt":"2026-01-01T00:00:00Z","updatedAt":"2026-01-01T00:00:00Z"}"""
    private val userJson = """{"id":"usr1","username":"rani_sehat","budget":50000,"birthday":"2004-05-10","sex":"FEMALE","age":22,"latestCalibration":$calibrationJson,"createdAt":"2026-01-01T00:00:00Z","updatedAt":"2026-01-01T00:00:00Z"}"""
    private val mealHistoryJson = """{"id":"mh1","userId":"usr1","eatenAt":"2026-12-13T07:30:00.000Z","mealSlotId":"s1","mealSlot":$slotJson,"recipeId":"r1","customMealId":null,"recipe":$recipeJson,"customMeal":null,"nutrition":$nutritionJson,"createdAt":"2026-01-01T00:00:00Z","updatedAt":"2026-01-01T00:00:00Z"}"""
    private val plannedMealJson = """{"id":"pm1","mealPlanId":"mp1","recipeId":"r1","mealSlotId":"s1","date":"2026-12-13","portionScaling":1.0,"isEaten":false,"mealSlot":$slotJson,"recipe":$recipeJson,"nutrition":$nutritionJson,"missingIngredients":[],"createdAt":"2026-01-01T00:00:00Z","updatedAt":"2026-01-01T00:00:00Z"}"""
    private val mealPlanJson = """{"id":"mp1","userId":"usr1","plannedMeals":[$plannedMealJson],"totalCalories":360,"totalEstimatedPrice":1645,"createdAt":"2026-01-01T00:00:00Z","updatedAt":"2026-01-01T00:00:00Z"}"""

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val retrofit = createRetrofit(server.url("/").toString())
        authRepository = AuthRepository(retrofit.create(AuthService::class.java))
        referenceRepository = ReferenceRepository(retrofit.create(ReferenceService::class.java))
        calculatorRepository = CalculatorRepository(retrofit.create(CalculatorService::class.java))
        profileRepository = ProfileRepository(retrofit.create(ProfileService::class.java))
        fridgeRepository = FridgeRepository(retrofit.create(FridgeService::class.java))
        mealRepository = MealRepository(retrofit.create(MealService::class.java))
        plannerRepository = PlannerRepository(retrofit.create(PlannerService::class.java))
    }

    @After
    fun tearDown() = server.shutdown()

    @Test
    fun `authentication trims and lowercases username sends birthday and sex and omits null optional fields`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(201).setBody("""{"accessToken":"reg-token"}"""))
        assertEquals(
            "reg-token",
            authRepository.register(" Rani_Sehat ", "secret123", "2004-05-10", "female").accessToken
        )
        val regReq = server.takeRequest()
        assertEquals("POST", regReq.method)
        assertEquals("/auth/register", regReq.path)
        val regBody = JsonParser.parseString(regReq.body.readUtf8()).asJsonObject
        assertEquals("rani_sehat", regBody["username"].asString)
        assertEquals("2004-05-10", regBody["birthday"].asString)
        assertEquals("FEMALE", regBody["sex"].asString)
        assertFalse(regBody.has("budget"))

        server.enqueue(MockResponse().setBody("""{"accessToken":"login-token"}"""))
        assertEquals("login-token", authRepository.login("Rani_Sehat", "secret123").accessToken)
        val loginReq = server.takeRequest()
        assertEquals("POST", loginReq.method)
        assertEquals("/auth/login", loginReq.path)
    }

    @Test
    fun `public reference and calculator endpoints work without authorization and omit null fields`() = runBlocking {
        server.enqueue(MockResponse().setBody("""["gram","militer"]"""))
        assertEquals(SakuUnits.ALL, referenceRepository.units())
        assertEquals("/units", server.takeRequest().path)

        server.enqueue(MockResponse().setBody("[$slotJson]"))
        assertEquals("Sarapan", referenceRepository.mealSlots().single().name)
        assertEquals("/meal-slots", server.takeRequest().path)

        server.enqueue(MockResponse().setBody("[$ingredientJson]"))
        val ing = referenceRepository.ingredients("beras").single()
        assertEquals("Beras putih", ing.name)
        assertEquals(1645L, ing.price)
        assertEquals("/ingredients?search=beras", server.takeRequest().path)

        server.enqueue(MockResponse().setBody("[$recipeJson]"))
        assertEquals("Nasi Putih", referenceRepository.recipes().single().name)
        assertEquals("/recipes", server.takeRequest().path)

        val calcRes = """{"name":"Nasi Putih","portionScaling":1.5,"items":[],"nutrition":$nutritionJson}"""
        server.enqueue(MockResponse().setBody(calcRes))
        val recipeCalc = calculatorRepository.calculateRecipe(recipeId = "r1", portionScaling = 1.5)
        assertEquals(1.5, recipeCalc.portionScaling, 0.001)
        val calcReq = server.takeRequest()
        assertEquals("/calculator/recipe", calcReq.path)
        val calcBody = JsonParser.parseString(calcReq.body.readUtf8()).asJsonObject
        assertEquals("r1", calcBody["recipeId"].asString)
        assertFalse(calcBody.has("targetQuantity"))

        server.enqueue(MockResponse().setBody(calcRes))
        calculatorRepository.calculateCustom(
            name = "Racikan",
            items = listOf(IngredientLine("i1", SakuUnits.GRAM, 100.0))
        )
        val customReq = server.takeRequest()
        assertEquals("/calculator/custom", customReq.path)
        val customBody = JsonParser.parseString(customReq.body.readUtf8()).asJsonObject
        val firstItem = customBody["items"].asJsonArray[0].asJsonObject
        assertEquals("gram", firstItem["unit"].asString)
        assertFalse(firstItem.has("unitId"))
    }

    @Test
    fun `profile and body calibration operations send bearer tokens and omit null patch fields`() = runBlocking {
        server.enqueue(MockResponse().setBody(userJson))
        val me = profileRepository.me("tok")
        assertEquals("rani_sehat", me.username)
        assertEquals(50000L, me.budget)
        assertEquals("2004-05-10", me.birthday)
        assertEquals("FEMALE", me.sex)
        assertEquals(22, me.age)
        val meReq = server.takeRequest()
        assertEquals("Bearer tok", meReq.getHeader("Authorization"))
        assertEquals("/users/me", meReq.path)

        server.enqueue(MockResponse().setBody(userJson))
        profileRepository.updateMe("tok", UserProfileUpdate(budget = 40000L))
        val patchUser = server.takeRequest()
        assertEquals("PATCH", patchUser.method)
        val patchBody = JsonParser.parseString(patchUser.body.readUtf8()).asJsonObject
        assertEquals(40000L, patchBody["budget"].asLong)
        assertFalse(patchBody.has("username"))
        assertFalse(patchBody.has("password"))
        assertFalse(patchBody.has("birthday"))
        assertFalse(patchBody.has("sex"))

        server.enqueue(MockResponse().setResponseCode(201).setBody(calibrationJson))
        profileRepository.createBodyCalibration(
            "tok",
            BodyCalibrationInput(160.0, 55.0, 1.55, "Pertahankan Berat Badan", 0)
        )
        val createCalReq = server.takeRequest()
        assertEquals("/body-calibrations", createCalReq.path)
        val createCalBody = JsonParser.parseString(createCalReq.body.readUtf8()).asJsonObject
        assertFalse(createCalBody.has("age"))
        assertFalse(createCalBody.has("sex"))

        server.enqueue(MockResponse().setBody(calibrationJson))
        profileRepository.updateBodyCalibration("tok", "bc1", BodyCalibrationUpdate(tdeeCalibration = 100))
        val patchCal = server.takeRequest()
        assertEquals("/body-calibrations/bc1", patchCal.path)
        val calBody = JsonParser.parseString(patchCal.body.readUtf8()).asJsonObject
        assertEquals(100, calBody["tdeeCalibration"].asInt)
        assertFalse(calBody.has("age"))
        assertFalse(calBody.has("sex"))

        server.enqueue(MockResponse().setResponseCode(204))
        profileRepository.clearBodyCalibrations("tok")
        val clearReq = server.takeRequest()
        assertEquals("DELETE", clearReq.method)
        assertEquals("/body-calibrations", clearReq.path)
    }

    @Test
    fun `fridge subtract handles both 200 remaining entry and 204 depleted entry`() = runBlocking {
        server.enqueue(MockResponse().setBody("""{"items":[$fridgeEntryJson],"totalItems":1,"totalEstimatedValue":8225}"""))
        val listRes = fridgeRepository.list("tok")
        assertEquals(1, listRes.totalItems)
        assertEquals("gram", listRes.items.single().unit)
        assertEquals("/fridge", server.takeRequest().path)

        server.enqueue(MockResponse().setResponseCode(201).setBody(fridgeEntryJson))
        fridgeRepository.add("tok", "i1", SakuUnits.GRAM, 500.0)
        val addReq = server.takeRequest()
        assertEquals("POST", addReq.method)
        val addBody = JsonParser.parseString(addReq.body.readUtf8()).asJsonObject
        assertEquals("gram", addBody["unit"].asString)
        assertFalse(addBody.has("unitId"))

        server.enqueue(MockResponse().setResponseCode(200).setBody(fridgeEntryJson))
        val remaining = fridgeRepository.subtract("tok", "fi1", 100.0)
        assertNotNull(remaining)
        assertEquals("/fridge/fi1/subtract", server.takeRequest().path)

        server.enqueue(MockResponse().setResponseCode(204))
        val depleted = fridgeRepository.subtract("tok", "fi1", 500.0)
        assertNull(depleted)
        assertEquals("/fridge/fi1/subtract", server.takeRequest().path)

        server.enqueue(MockResponse().setResponseCode(204))
        fridgeRepository.clearAll("tok")
        val clearReq = server.takeRequest()
        assertEquals("DELETE", clearReq.method)
        assertEquals("/fridge", clearReq.path)
    }

    @Test
    fun `meal history and meal planner operations match backend routes and payloads`() = runBlocking {
        server.enqueue(MockResponse().setBody("[$mealHistoryJson]"))
        assertEquals(1, mealRepository.listHistory("tok", date = "2026-12-13").size)
        assertEquals("/meal-history?date=2026-12-13", server.takeRequest().path)

        val summaryJson = """{"period":"weekly","startDate":"2026-12-07","endDate":"2026-12-13","daysCount":7,"averageCalories":360,"averageProtein":7,"averageCarbs":79,"averageFat":1,"totalCalories":2520,"totalProtein":49,"totalCarbs":553,"totalFat":7,"targets":{"goalKcal":1800,"carbsGrams":225,"proteinGrams":113,"fatGrams":50},"dailyBreakdown":[]}"""
        server.enqueue(MockResponse().setBody(summaryJson))
        assertEquals("weekly", mealRepository.summary("tok", date = "2026-12-13", period = "weekly").period)
        assertEquals("/meal-history/summary?date=2026-12-13&period=weekly", server.takeRequest().path)

        server.enqueue(MockResponse().setResponseCode(201).setBody(mealHistoryJson))
        mealRepository.createHistory(
            "tok",
            MealHistoryInput(
                mealSlotId = "s1",
                customMeal = CustomMealInput("Omelet", listOf(IngredientLine("i1", SakuUnits.GRAM, 100.0)))
            )
        )
        val createMeal = server.takeRequest()
        assertEquals("/meal-history", createMeal.path)
        val createBody = JsonParser.parseString(createMeal.body.readUtf8()).asJsonObject
        assertTrue(createBody.has("customMeal"))
        assertFalse(createBody.has("recipeId"))

        server.enqueue(MockResponse().setResponseCode(201).setBody(mealPlanJson))
        plannerRepository.generate("tok", GenerateMealPlanOptions(horizon = "ONE_DAY", useBudget = true, prioritizeFridge = true))
        assertEquals("/meal-plans/generate", server.takeRequest().path)

        server.enqueue(MockResponse().setBody(plannedMealJson))
        plannerRepository.updatePlannedMeal("tok", "mp1", "pm1", PlannedMealUpdate(recipeId = "r1", portionScaling = 1.2))
        assertEquals("/meal-plans/mp1/meals/pm1", server.takeRequest().path)

        server.enqueue(MockResponse().setBody("""{"plannedMeal":$plannedMealJson,"mealHistory":$mealHistoryJson}"""))
        plannerRepository.eatPlannedMeal("tok", "mp1", "pm1", deductFridge = true)
        val eatReq = server.takeRequest()
        assertEquals("/meal-plans/mp1/meals/pm1/eat", eatReq.path)
        assertTrue(JsonParser.parseString(eatReq.body.readUtf8()).asJsonObject["deductFridge"].asBoolean)
    }

    @Test
    fun `backend HTTP errors propagate to the caller`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(401).setBody("""{"error":"Invalid username or password"}"""))
        try {
            authRepository.login("rani_sehat", "wrong")
            throw AssertionError("Expected HttpException")
        } catch (error: HttpException) {
            assertEquals(401, error.code())
        }
    }
}

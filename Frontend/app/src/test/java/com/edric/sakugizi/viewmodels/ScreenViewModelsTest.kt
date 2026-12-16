package com.edric.sakugizi.viewmodels

import android.content.Context
import com.edric.sakugizi.data.dtos.fridge.AddFridgeItemRequestDto
import com.edric.sakugizi.data.dtos.auth.AuthResponseDto
import com.edric.sakugizi.data.dtos.user.BodyCalibrationDto
import com.edric.sakugizi.data.dtos.calculator.CalculateCustomRequestDto
import com.edric.sakugizi.data.dtos.calculator.CalculateRecipeRequestDto
import com.edric.sakugizi.data.dtos.calculator.CalculatorItemDto
import com.edric.sakugizi.data.dtos.calculator.CalculatorResultDto
import com.edric.sakugizi.data.dtos.user.CreateBodyCalibrationRequestDto
import com.edric.sakugizi.data.dtos.mealhistory.CreateCustomMealRequestDto
import com.edric.sakugizi.data.dtos.mealhistory.CreateMealHistoryRequestDto
import com.edric.sakugizi.data.dtos.mealplan.CreateMealPlanRequestDto
import com.edric.sakugizi.data.dtos.auth.CredentialsDto
import com.edric.sakugizi.data.dtos.mealhistory.CustomMealDto
import com.edric.sakugizi.data.dtos.mealplan.EatPlannedMealRequestDto
import com.edric.sakugizi.data.dtos.mealplan.EatPlannedMealResponseDto
import com.edric.sakugizi.data.dtos.fridge.FridgeEntryDto
import com.edric.sakugizi.data.dtos.fridge.FridgeListDto
import com.edric.sakugizi.data.dtos.mealplan.GenerateMealPlanRequestDto
import com.edric.sakugizi.data.dtos.reference.IngredientDto
import com.edric.sakugizi.data.dtos.reference.MacroEnergyShareDto
import com.edric.sakugizi.data.dtos.user.MacroTargetsDto
import com.edric.sakugizi.data.dtos.mealhistory.MealHistoryDto
import com.edric.sakugizi.data.dtos.mealhistory.MealHistorySummaryDto
import com.edric.sakugizi.data.dtos.mealplan.MealPlanDto
import com.edric.sakugizi.data.dtos.reference.MealSlotDto
import com.edric.sakugizi.data.dtos.reference.NutritionSummaryDto
import com.edric.sakugizi.data.dtos.mealplan.PlannedMealDto
import com.edric.sakugizi.data.dtos.reference.RecipeDto
import com.edric.sakugizi.data.dtos.reference.RecipeIngredientDto
import com.edric.sakugizi.data.dtos.auth.RegisterRequestDto
import com.edric.sakugizi.data.dtos.fridge.SubtractFridgeItemRequestDto
import com.edric.sakugizi.data.dtos.user.UpdateBodyCalibrationRequestDto
import com.edric.sakugizi.data.dtos.fridge.UpdateFridgeItemRequestDto
import com.edric.sakugizi.data.dtos.mealhistory.UpdateMealHistoryRequestDto
import com.edric.sakugizi.data.dtos.mealplan.UpdatePlannedMealRequestDto
import com.edric.sakugizi.data.dtos.user.UpdateUserRequestDto
import com.edric.sakugizi.data.dtos.user.UserProfileDto
import com.edric.sakugizi.data.models.helpers.SakuDateUtils
import com.edric.sakugizi.data.models.reference.SakuUnits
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
import com.edric.sakugizi.ui.SakuFormatters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import retrofit2.HttpException
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], manifest = Config.NONE)
class ScreenViewModelsTest {
    private val api = FakeSakuApi()
    private val preferences = RuntimeEnvironment.getApplication()
        .getSharedPreferences("test_auth_session", Context.MODE_PRIVATE)
    private lateinit var app: AppViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        preferences.edit().clear().commit()
        app = createApp()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createApp() = AppViewModel(
        authRepository = AuthRepository(api),
        referenceRepository = ReferenceRepository(api),
        calculatorRepository = CalculatorRepository(api),
        profileRepository = ProfileRepository(api),
        fridgeRepository = FridgeRepository(api),
        mealRepository = MealRepository(api),
        plannerRepository = PlannerRepository(api),
        preferences = preferences
    )

    @Test
    fun `authentication validates birthday sex credentials and persists session and display name`() {
        val model = AuthViewModel(app)
        var completed = false

        model.setUsername("ab")
        model.setPassword("123456")
        model.login { completed = true }
        assertNotNull(model.requestState.value.error)
        assertFalse(completed)
        assertNull(app.uiState.value.token)

        model.setNickname("Rani")
        model.setUsername("rani_sehat")
        model.setPassword("secret123")

        // Missing birthday rejected before calling API
        model.register { completed = true }
        assertEquals("Pilih tanggal lahir yang valid (format YYYY-MM-DD, usia 1–120 tahun).", model.requestState.value.error)
        assertFalse(completed)

        // Missing sex rejected before calling API
        model.setBirthday("2004-05-10")
        model.register { completed = true }
        assertEquals("Pilih jenis kelamin kamu terlebih dahulu.", model.requestState.value.error)
        assertFalse(completed)

        // Short password rejected
        model.setSex("Perempuan")
        model.setPassword("12345")
        model.register { completed = true }
        assertEquals("Kata sandi pendaftaran minimal 6 karakter.", model.requestState.value.error)
        assertFalse(completed)

        // Complete valid registration succeeds and forwards birthday + FEMALE
        model.setPassword("secret123")
        model.register { completed = true }
        assertTrue(completed)
        assertTrue(model.uiState.value.authSucceeded)
        model.consumeAuthSuccess()
        assertFalse(model.uiState.value.authSucceeded)
        assertEquals("2004-05-10", api.lastRegisterRequest?.birthday)
        assertEquals("FEMALE", api.lastRegisterRequest?.sex)
        assertEquals("register-token", app.uiState.value.token)
        assertEquals("Rani", app.uiState.value.displayName)
        assertEquals(1, app.uiState.value.sessionVersion)

        val restored = createApp()
        assertEquals("register-token", restored.uiState.value.token)
        assertEquals("Rani", restored.uiState.value.displayName)
        assertEquals(1, restored.uiState.value.sessionVersion)
    }

    @Test
    fun `logout and 401 expiry clear persisted credentials and feature state`() {
        val auth = AuthViewModel(app)
        app.setSession("valid-token", "Rani")
        val fridge = FridgeViewModel(app.fridgeRepository) { auth.logout(expired = true) }

        fridge.load("valid-token", 1)
        assertEquals(1, fridge.uiState.value.items.size)

        api.unauthorized = true
        fridge.load("expired-token", 2)
        assertTrue(fridge.uiState.value.items.isEmpty())
        assertNull(app.uiState.value.token)
        assertNull(app.uiState.value.displayName)
        assertEquals("Sesi kamu sudah berakhir. Silakan masuk kembali.", auth.uiState.value.loginMessage)
        assertNull(fridge.requestState.value.error)

        val reopened = createApp()
        assertNull(reopened.uiState.value.token)
        assertEquals(1, reopened.uiState.value.sessionVersion)
    }

    @Test
    fun `new session replaces pending fridge load without exposing stale data`() {
        val firstGate = CompletableDeferred<Unit>()
        val secondGate = CompletableDeferred<Unit>()
        api.fridgeGates["Bearer first"] = firstGate
        api.fridgeGates["Bearer second"] = secondGate
        val model = FridgeViewModel(app.fridgeRepository) { throw AssertionError("Unexpected expiry") }

        model.load("first", 1)
        assertTrue(model.requestState.value.loading)

        model.load("second", 2)
        assertTrue(api.cancelledTokens.contains("Bearer first"))
        assertEquals(2, model.uiState.value.loadedSession)
        assertTrue(model.uiState.value.items.isEmpty())

        firstGate.complete(Unit)
        assertTrue(model.uiState.value.items.isEmpty())
        secondGate.complete(Unit)
        assertEquals(1, model.uiState.value.items.size)
        assertFalse(model.requestState.value.loading)
    }

    @Test
    fun `calculator works in guest mode and builds recipe or custom meal history requests`() {
        val calc = CalculatorViewModel(app.referenceRepository, app.calculatorRepository)
        calc.loadCatalog()
        assertTrue(calc.uiState.value.catalogLoaded)
        assertEquals(2, calc.uiState.value.recipes.size)
        assertEquals(SakuUnits.ALL, calc.uiState.value.units)

        val recipe = calc.uiState.value.recipes.first()
        calc.selectRecipe(recipe)
        var ready = false
        calc.calculateSelectedRecipe(recipe) { ready = true }
        assertTrue(ready)
        val exactReq = calc.buildMealHistoryRequest("Sarapan")
        assertNotNull(exactReq)
        assertEquals(recipe.id, exactReq?.recipeId)
        assertNull(exactReq?.customMeal)

        calc.setQuantityText("2")
        calc.calculateSelectedRecipe(recipe) {}
        val scaledReq = calc.buildMealHistoryRequest("Makan Siang")
        assertNotNull(scaledReq?.customMeal)
        assertNull(scaledReq?.recipeId)
        assertEquals(SakuUnits.GRAM, scaledReq?.customMeal?.ingredients?.first()?.unit)

        calc.selectIngredient(calc.uiState.value.ingredients.first())
        calc.setWeightText("150")
        calc.addBasketItem()
        assertEquals(1, calc.uiState.value.basket.size)
        assertEquals(SakuUnits.GRAM, calc.uiState.value.basket.first().unit)
        calc.setMixName("Racikan Pagi")
        calc.calculateCustomBasket {}
        assertEquals("Racikan Pagi", calc.uiState.value.result?.name)
    }

    @Test
    fun `fridge subtract handles partial remaining and full depletion`() {
        val fridge = FridgeViewModel(app.fridgeRepository) {}
        fridge.load("tok", 1)
        assertEquals(1, fridge.uiState.value.items.size)

        fridge.subtractItem("tok", "fi1", 100.0)
        assertEquals(1, fridge.uiState.value.items.size)
        assertEquals(400.0, fridge.uiState.value.items.first().quantity, 0.01)

        fridge.subtractItem("tok", "fi1", 400.0)
        assertTrue(fridge.uiState.value.items.isEmpty())
        assertEquals(0, fridge.uiState.value.totalItems)
    }

    @Test
    fun `profile, home tracker, and planner update state across mutations`() {
        val profile = ProfileViewModel(app.profileRepository, app.mealRepository) {}
        profile.load("tok", 1)
        assertEquals("rani_sehat", profile.uiState.value.user?.username)
        assertEquals("2004-05-10", profile.uiState.value.user?.birthday)
        assertEquals("FEMALE", profile.uiState.value.user?.sex)

        profile.saveBudget("tok", 45000L, "Harian")
        assertEquals(45000L, profile.uiState.value.dailyBudget)

        profile.saveBodyBmr("tok", "Laki-laki", "2003-04-15", 65.0, 172.0)
        assertEquals(1380, profile.uiState.value.bmr)
        assertEquals("2003-04-15", profile.uiState.value.user?.birthday)
        assertEquals("MALE", profile.uiState.value.user?.sex)

        profile.saveActivityTdee("tok", 1.725, 100)
        assertNotNull(profile.uiState.value.user?.latestCalibration)

        profile.deleteBodyData("tok")
        assertNull(profile.uiState.value.user?.latestCalibration)

        val home = HomeTrackerViewModel(app.mealRepository) {}
        home.load("tok", 1)
        assertEquals(1, home.uiState.value.dailyMeals.size)
        home.deleteMeal("tok", "mh1")
        assertTrue(home.uiState.value.dailyMeals.isEmpty())

        val planner = PlannerViewModel(app.plannerRepository) {}
        planner.generatePlan("tok", "1 Hari", 1, null, true, true, 1800) {}
        assertEquals(1, planner.uiState.value.plans.size)
        val plan = planner.uiState.value.plans.first()
        planner.eatPlannedMeal("tok", plan.id, plan.plannedMeals.first(), false) {}
        assertTrue(planner.uiState.value.plans.first().plannedMeals.first().isEaten)
    }

    @Test
    fun `regression checks for budget settings load, account calibration refresh, portion cap, and rupiah format`() {
        // Negative rupiah places minus sign before Rp
        assertEquals("-Rp15.000", SakuFormatters.formatRupiah(-15000L))
        assertEquals("Rp0", SakuFormatters.formatRupiah(0L))

        // Calculator enforces backend portionScaling <= 100 limit in porsi mode
        val calc = CalculatorViewModel(app.referenceRepository, app.calculatorRepository)
        calc.loadCatalog()
        val recipe = calc.uiState.value.recipes.first()
        calc.selectRecipe(recipe)
        calc.setQuantityText("150")
        var called = false
        calc.calculateSelectedRecipe(recipe) { called = true }
        assertFalse(called)
        assertNotNull(calc.requestState.value.error)

        // loadBudgetSettings loads both profile and period spending without cancelling /users/me
        val profile = ProfileViewModel(app.profileRepository, app.mealRepository) {}
        profile.loadBudgetSettings("tok", 1, "Mingguan")
        assertEquals("rani_sehat", profile.uiState.value.user?.username)
        assertEquals("Mingguan", profile.uiState.value.budgetPeriod)
        assertEquals(7145.0, profile.uiState.value.periodSpent, 0.01)

        // saveAccount refreshes existing body calibration when birthday or sex changes
        profile.saveBodyBmr("tok", "Perempuan", "2004-05-10", 55.0, 160.0)
        assertEquals(0, api.updateBodyCalibrationCalls)
        profile.saveAccount(
            token = "tok",
            newUsername = "rani_sehat",
            newPassword = null,
            newBirthday = "2002-01-15",
            newSexLabel = "Laki-laki"
        ) {}
        assertEquals(1, api.updateBodyCalibrationCalls)
        assertEquals("2002-01-15", profile.uiState.value.user?.birthday)
        assertEquals("MALE", profile.uiState.value.user?.sex)
    }

    private class FakeSakuApi :
        AuthService, ReferenceService, CalculatorService,
        ProfileService, FridgeService, MealService, PlannerService {

        var unauthorized = false
        var lastRegisterRequest: RegisterRequestDto? = null
        var updateBodyCalibrationCalls = 0
        val fridgeGates = mutableMapOf<String, CompletableDeferred<Unit>>()
        val cancelledTokens = mutableSetOf<String>()

        private val sarapanSlot = MealSlotDto("s1", "Sarapan")
        private val siangSlot = MealSlotDto("s2", "Makan Siang")
        private val rice = IngredientDto("i1", "Beras putih", 1645L, 7.0, 360.0, 1.0, 79.0, 100.0, 0.0, "/images/ingredient/rice.png")
        private val chicken = IngredientDto("i2", "Dada ayam", 5500L, 31.0, 165.0, 4.0, 0.0, 100.0, 0.0, "/images/ingredient/chicken.png")
        private val nutrition = NutritionSummaryDto(525, 38.0, 79.0, 5.0, 7145.0, MacroEnergyShareDto(61, 30, 9))
        private val recipe1 = RecipeDto(
            id = "r1",
            name = "Nasi Ayam",
            imagePath = "/images/recipe/chicken.png",
            ingredients = listOf(
                RecipeIngredientDto("ri1", 100.0, SakuUnits.GRAM, "i1", rice),
                RecipeIngredientDto("ri2", 100.0, SakuUnits.GRAM, "i2", chicken)
            ),
            nutrition = nutrition
        )
        private val recipe2 = recipe1.copy(id = "r2", name = "Nasi Ayam Pelangi")
        private var currentUser = UserProfileDto("usr1", "rani_sehat", 50000L, "2004-05-10", "FEMALE", 22, null)
        private val fridgeEntries = mutableListOf(
            FridgeEntryDto("fi1", "usr1", 500.0, SakuUnits.GRAM, "i1", rice, 8225.0)
        )
        private val historyEntries = mutableListOf(
            MealHistoryDto("mh1", "usr1", "${SakuDateUtils.todayDateKey()}T07:30:00.000Z", "s1", sarapanSlot, "r1", null, recipe1, null, nutrition)
        )
        private val planEntries = mutableListOf<MealPlanDto>()

        private fun checkAuth() {
            if (unauthorized) {
                throw HttpException(
                    Response.error<Any>(
                        401,
                        """{"error":"Unauthorized"}""".toResponseBody("application/json".toMediaType())
                    )
                )
            }
        }

        override suspend fun login(credentials: CredentialsDto): AuthResponseDto {
            checkAuth()
            return AuthResponseDto("login-token")
        }

        override suspend fun register(request: RegisterRequestDto): AuthResponseDto {
            checkAuth()
            lastRegisterRequest = request
            return AuthResponseDto("register-token")
        }

        override suspend fun units() = SakuUnits.ALL
        override suspend fun mealSlots() = listOf(sarapanSlot, siangSlot)
        override suspend fun ingredients(search: String?) = listOf(rice, chicken)
        override suspend fun ingredient(id: String) = rice
        override suspend fun recipes(search: String?) = listOf(recipe1, recipe2)
        override suspend fun recipe(id: String) = recipe1

        override suspend fun calculateRecipe(request: CalculateRecipeRequestDto): CalculatorResultDto {
            val scale = request.portionScaling ?: 1.0
            return CalculatorResultDto(
                name = recipe1.name,
                portionScaling = scale,
                items = listOf(CalculatorItemDto("i1", rice.name, SakuUnits.GRAM, 100.0 * scale, 360.0 * scale, 7.0 * scale, 79.0 * scale, 1.0 * scale, 1645.0 * scale)),
                nutrition = nutrition
            )
        }

        override suspend fun calculateCustom(request: CalculateCustomRequestDto) = CalculatorResultDto(
            name = request.name ?: "Racikan",
            portionScaling = 1.0,
            items = request.items.map {
                CalculatorItemDto(it.ingredientId, rice.name, it.unit, it.quantity, 360.0, 7.0, 79.0, 1.0, 1645.0)
            },
            nutrition = nutrition
        )

        override suspend fun me(authorization: String): UserProfileDto {
            checkAuth()
            return currentUser
        }

        override suspend fun updateMe(authorization: String, request: UpdateUserRequestDto): UserProfileDto {
            checkAuth()
            val nextBirthday = request.birthday ?: currentUser.birthday
            currentUser = currentUser.copy(
                username = request.username ?: currentUser.username,
                budget = request.budget ?: currentUser.budget,
                birthday = nextBirthday,
                sex = request.sex ?: currentUser.sex,
                age = SakuDateUtils.calculateAge(nextBirthday) ?: currentUser.age
            )
            return currentUser
        }

        override suspend fun bodyCalibrations(authorization: String): List<BodyCalibrationDto> {
            checkAuth()
            return listOfNotNull(currentUser.latestCalibration)
        }

        override suspend fun latestBodyCalibration(authorization: String): BodyCalibrationDto {
            checkAuth()
            return requireNotNull(currentUser.latestCalibration)
        }

        override suspend fun createBodyCalibration(
            authorization: String,
            request: CreateBodyCalibrationRequestDto
        ): BodyCalibrationDto {
            checkAuth()
            val cal = BodyCalibrationDto(
                id = "bc1",
                height = request.height,
                weight = request.weight,
                activityLevel = request.activityLevel,
                tdeeEstimate = 2139.0,
                tdeeActual = 2139.0,
                bmrEstimate = 1380.0,
                targetGoal = request.targetGoal,
                suggestedGoalKcal = 2139,
                macroTargets = MacroTargetsDto(2139, 267, 134, 59)
            )
            currentUser = currentUser.copy(latestCalibration = cal)
            return cal
        }

        override suspend fun updateBodyCalibration(
            authorization: String,
            id: String,
            request: UpdateBodyCalibrationRequestDto
        ): BodyCalibrationDto {
            checkAuth()
            updateBodyCalibrationCalls += 1
            val base = requireNotNull(currentUser.latestCalibration)
            val updated = base.copy(
                height = request.height ?: base.height,
                weight = request.weight ?: base.weight,
                activityLevel = request.activityLevel ?: base.activityLevel,
                tdeeActual = base.tdeeEstimate + (request.tdeeCalibration ?: 0),
                targetGoal = request.targetGoal ?: base.targetGoal
            )
            currentUser = currentUser.copy(latestCalibration = updated)
            return updated
        }

        override suspend fun deleteBodyCalibration(authorization: String, id: String) {
            checkAuth()
            currentUser = currentUser.copy(latestCalibration = null)
        }

        override suspend fun clearBodyCalibrations(authorization: String) {
            checkAuth()
            currentUser = currentUser.copy(latestCalibration = null)
        }

        override suspend fun listFridge(authorization: String, search: String?): FridgeListDto {
            checkAuth()
            fridgeGates[authorization]?.let { gate ->
                try {
                    gate.await()
                } catch (e: CancellationException) {
                    cancelledTokens.add(authorization)
                    throw e
                }
            }
            return FridgeListDto(fridgeEntries.toList(), fridgeEntries.size, fridgeEntries.sumOf { it.estimatedPrice })
        }

        override suspend fun getFridgeItem(authorization: String, id: String) = fridgeEntries.first { it.id == id }

        override suspend fun add(authorization: String, request: AddFridgeItemRequestDto): FridgeEntryDto {
            checkAuth()
            val added = FridgeEntryDto("fi-new", "usr1", request.quantity, request.unit, request.ingredientId, rice, 1645.0)
            fridgeEntries.add(added)
            return added
        }

        override suspend fun update(authorization: String, id: String, request: UpdateFridgeItemRequestDto) =
            fridgeEntries.first { it.id == id }

        override suspend fun subtract(
            authorization: String,
            id: String,
            request: SubtractFridgeItemRequestDto
        ): Response<FridgeEntryDto> {
            checkAuth()
            val idx = fridgeEntries.indexOfFirst { it.id == id }
            val current = fridgeEntries[idx]
            val remaining = current.quantity - request.amount
            return if (remaining <= 0.0) {
                fridgeEntries.removeAt(idx)
                Response.success<FridgeEntryDto>(204, null)
            } else {
                val updated = current.copy(quantity = remaining)
                fridgeEntries[idx] = updated
                Response.success(updated)
            }
        }

        override suspend fun deleteFridgeItem(authorization: String, id: String) {
            checkAuth()
            fridgeEntries.removeAll { it.id == id }
        }

        override suspend fun clearAll(authorization: String) {
            checkAuth()
            fridgeEntries.clear()
        }

        override suspend fun listHistory(
            authorization: String,
            date: String?,
            startDate: String?,
            endDate: String?,
            mealSlotId: String?
        ): List<MealHistoryDto> {
            checkAuth()
            return historyEntries.toList()
        }

        override suspend fun summary(authorization: String, date: String?, period: String): MealHistorySummaryDto {
            checkAuth()
            return MealHistorySummaryDto(period = period, totalCalories = historyEntries.sumOf { it.nutrition.calories })
        }

        override suspend fun getHistory(authorization: String, id: String) = historyEntries.first { it.id == id }

        override suspend fun createHistory(authorization: String, request: CreateMealHistoryRequestDto): MealHistoryDto {
            checkAuth()
            val created = MealHistoryDto("mh-new", "usr1", request.eatenAt ?: "${SakuDateUtils.todayDateKey()}T12:00:00.000Z", request.mealSlotId, sarapanSlot, request.recipeId, null, recipe1, null, nutrition)
            historyEntries.add(created)
            return created
        }

        override suspend fun updateHistory(authorization: String, id: String, request: UpdateMealHistoryRequestDto) =
            historyEntries.first { it.id == id }

        override suspend fun deleteHistory(authorization: String, id: String) {
            checkAuth()
            historyEntries.removeAll { it.id == id }
        }

        override suspend fun listCustomMeals(authorization: String) = emptyList<CustomMealDto>()
        override suspend fun createCustomMeal(authorization: String, request: CreateCustomMealRequestDto) =
            CustomMealDto("cm1", request.name)
        override suspend fun deleteCustomMeal(authorization: String, id: String) {}

        override suspend fun listMealPlans(authorization: String): List<MealPlanDto> {
            checkAuth()
            return planEntries.toList()
        }

        override suspend fun getMealPlan(authorization: String, id: String) = planEntries.first { it.id == id }

        override suspend fun create(authorization: String, request: CreateMealPlanRequestDto) = planEntries.first()

        override suspend fun deleteMealPlan(authorization: String, id: String) {
            checkAuth()
            planEntries.removeAll { it.id == id }
        }

        override suspend fun generate(authorization: String, request: GenerateMealPlanRequestDto): MealPlanDto {
            checkAuth()
            val today = request.startDate ?: SakuDateUtils.todayDateKey()
            val pm1 = PlannedMealDto("pm1", "mp1", recipe1.id, sarapanSlot.id, today, 1.0, false, sarapanSlot, recipe1, nutrition)
            val pm2 = PlannedMealDto("pm2", "mp1", recipe2.id, siangSlot.id, today, 1.0, false, siangSlot, recipe2, nutrition)
            val plan = MealPlanDto("mp1", "usr1", listOf(pm1, pm2), 1050, 14290.0)
            planEntries.add(0, plan)
            return plan
        }

        override suspend fun updatePlannedMeal(
            authorization: String,
            planId: String,
            plannedMealId: String,
            request: UpdatePlannedMealRequestDto
        ): PlannedMealDto {
            checkAuth()
            val plan = planEntries.first { it.id == planId }
            return plan.plannedMeals.first { it.id == plannedMealId }.copy(recipeId = request.recipeId ?: recipe1.id)
        }

        override suspend fun eatPlannedMeal(
            authorization: String,
            planId: String,
            plannedMealId: String,
            request: EatPlannedMealRequestDto
        ): EatPlannedMealResponseDto {
            checkAuth()
            val plan = planEntries.first { it.id == planId }
            val eaten = plan.plannedMeals.first { it.id == plannedMealId }.copy(isEaten = true)
            val history = MealHistoryDto("mh-eaten", "usr1", "${eaten.date}T12:00:00.000Z", eaten.mealSlotId, eaten.mealSlot, eaten.recipeId, null, eaten.recipe, null, eaten.nutrition)
            return EatPlannedMealResponseDto(eaten, history)
        }
    }
}

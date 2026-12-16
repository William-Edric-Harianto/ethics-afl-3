package com.edric.sakugizi

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.edric.sakugizi.models.AddFridgeItemRequestDto
import com.edric.sakugizi.models.AuthResponseDto
import com.edric.sakugizi.models.BodyCalibrationDto
import com.edric.sakugizi.models.CalculateCustomRequestDto
import com.edric.sakugizi.models.CalculateRecipeRequestDto
import com.edric.sakugizi.models.CalculatorItemDto
import com.edric.sakugizi.models.CalculatorResultDto
import com.edric.sakugizi.models.CreateBodyCalibrationRequestDto
import com.edric.sakugizi.models.CreateCustomMealRequestDto
import com.edric.sakugizi.models.CreateMealHistoryRequestDto
import com.edric.sakugizi.models.CreateMealPlanRequestDto
import com.edric.sakugizi.models.CredentialsDto
import com.edric.sakugizi.models.CustomMealDto
import com.edric.sakugizi.models.EatPlannedMealRequestDto
import com.edric.sakugizi.models.EatPlannedMealResponseDto
import com.edric.sakugizi.models.FridgeEntryDto
import com.edric.sakugizi.models.FridgeListDto
import com.edric.sakugizi.models.GenerateMealPlanRequestDto
import com.edric.sakugizi.models.IngredientDto
import com.edric.sakugizi.models.MealHistoryDto
import com.edric.sakugizi.models.MealHistorySummaryDto
import com.edric.sakugizi.models.MealPlanDto
import com.edric.sakugizi.models.MealSlotDto
import com.edric.sakugizi.models.NutritionSummaryDto
import com.edric.sakugizi.models.PlannedMealDto
import com.edric.sakugizi.models.RecipeDto
import com.edric.sakugizi.models.RegisterRequestDto
import com.edric.sakugizi.models.SakuUnits
import com.edric.sakugizi.models.SubtractFridgeItemRequestDto
import com.edric.sakugizi.models.UpdateBodyCalibrationRequestDto
import com.edric.sakugizi.models.UpdateFridgeItemRequestDto
import com.edric.sakugizi.models.UpdateMealHistoryRequestDto
import com.edric.sakugizi.models.UpdatePlannedMealRequestDto
import com.edric.sakugizi.models.UpdateUserRequestDto
import com.edric.sakugizi.models.UserProfileDto
import com.edric.sakugizi.navigation.CalculatorDestination
import com.edric.sakugizi.navigation.FridgeDestination
import com.edric.sakugizi.navigation.HomeDestination
import com.edric.sakugizi.navigation.LoginDestination
import com.edric.sakugizi.navigation.PlannerDestination
import com.edric.sakugizi.navigation.ProfileHubDestination
import com.edric.sakugizi.repositories.AuthRepository
import com.edric.sakugizi.repositories.CalculatorRepository
import com.edric.sakugizi.repositories.FridgeRepository
import com.edric.sakugizi.repositories.MealRepository
import com.edric.sakugizi.repositories.PlannerRepository
import com.edric.sakugizi.repositories.ProfileRepository
import com.edric.sakugizi.repositories.ReferenceRepository
import com.edric.sakugizi.services.AuthService
import com.edric.sakugizi.services.CalculatorService
import com.edric.sakugizi.services.FridgeService
import com.edric.sakugizi.services.MealService
import com.edric.sakugizi.services.PlannerService
import com.edric.sakugizi.services.ProfileService
import com.edric.sakugizi.services.ReferenceService
import com.edric.sakugizi.ui.theme.SakuGiziTheme
import com.edric.sakugizi.viewmodels.AppViewModel
import com.edric.sakugizi.views.SakuGiziApp
import kotlin.reflect.KClass
import okhttp3.ResponseBody
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.HttpException
import retrofit2.Response

@RunWith(AndroidJUnit4::class)
class NavigationTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private lateinit var nav: NavHostController
    private val api = FakeNavApi()
    private val preferences = InstrumentationRegistry.getInstrumentation().targetContext
        .getSharedPreferences("navigation_test_session", Context.MODE_PRIVATE)
        .also { it.edit().clear().commit() }

    private fun createApp() = AppViewModel(
        AuthRepository(api),
        ReferenceRepository(api),
        CalculatorRepository(api),
        ProfileRepository(api),
        FridgeRepository(api),
        MealRepository(api),
        PlannerRepository(api),
        preferences
    )

    private fun start(app: AppViewModel = createApp(), startDestination: Any = CalculatorDestination) {
        compose.setContent {
            SakuGiziTheme {
                nav = rememberNavController()
                SakuGiziApp(app = app, navController = nav, startDestination = startDestination)
            }
        }
    }

    private fun click(text: String) = compose.onNode(hasText(text) and hasClickAction()).performClick()
    private fun assertRoute(route: KClass<*>) = compose.runOnIdle {
        assertTrue(nav.currentDestination?.hasRoute(route) == true)
    }

    @Test
    fun guestCalculatorPromptsLoginGateForProtectedTabs() {
        start()
        compose.onNodeWithText("Kalkulator Gizi").assertIsDisplayed()
        compose.onNodeWithText("Mode Tamu").assertIsDisplayed()

        click("Kulkas")
        compose.onNodeWithText("Yuk, Masuk Dulu!").assertIsDisplayed()
        click("Masuk ke Akun")
        assertRoute(LoginDestination::class)

        compose.onNodeWithText("cth: rani_sehat").performTextInput("rani_sehat")
        compose.onNodeWithText("Minimal 6 karakter").performTextInput("secret123")
        click("Masuk")
        assertRoute(FridgeDestination::class)

        // Switching tabs after login should navigate directly without prompting login gate again
        click("Rencana")
        assertRoute(PlannerDestination::class)
        click("Profil")
        assertRoute(ProfileHubDestination::class)
        click("Beranda")
        assertRoute(HomeDestination::class)
    }

    @Test
    fun persistedSessionOpensHomeWithoutLogin() {
        val app = createApp()
        app.setSession("saved-token", "Rani")
        start(app = createApp(), startDestination = HomeDestination)
        compose.onNodeWithText("Halo, Rani!").assertIsDisplayed()
        assertRoute(HomeDestination::class)
    }

    @Test
    fun protectedDestinationWithoutSessionRedirectsToCalculator() {
        start()
        compose.runOnIdle { nav.navigate(FridgeDestination) }
        compose.onNodeWithText("Kalkulator Gizi").assertIsDisplayed()
        assertRoute(CalculatorDestination::class)
        assertNull(createApp().uiState.value.token)
    }

    private class FakeNavApi :
        AuthService, ReferenceService, CalculatorService,
        ProfileService, FridgeService, MealService, PlannerService {

        var expired = false
        private val slot = MealSlotDto("s1", "Sarapan")
        private val ingredient = IngredientDto("i1", "Beras putih", 1645L, 7.0, 360.0, 1.0, 79.0, 100.0, 0.0)
        private val recipe = RecipeDto("r1", "Ayam Bakar Madu", "/images/recipe/chicken.png", emptyList(), NutritionSummaryDto(285, 27.0, 15.0, 13.0, 18000.0))
        private val user = UserProfileDto("usr1", "rani_sehat", 50000L, "2004-05-10", "FEMALE", 22, null)

        private fun check() {
            if (expired) throw HttpException(Response.error<Any>(401, ResponseBody.create(null, "")))
        }

        override suspend fun login(credentials: CredentialsDto) = AuthResponseDto("token")
        override suspend fun register(request: RegisterRequestDto) = AuthResponseDto("token")
        override suspend fun units() = SakuUnits.ALL
        override suspend fun mealSlots() = listOf(slot)
        override suspend fun ingredients(search: String?) = listOf(ingredient)
        override suspend fun ingredient(id: String) = ingredient
        override suspend fun recipes(search: String?) = listOf(recipe)
        override suspend fun recipe(id: String) = recipe
        override suspend fun calculateRecipe(request: CalculateRecipeRequestDto) =
            CalculatorResultDto(recipe.name, 1.0, emptyList<CalculatorItemDto>(), recipe.nutrition)
        override suspend fun calculateCustom(request: CalculateCustomRequestDto) =
            CalculatorResultDto("Racikan", 1.0, emptyList(), recipe.nutrition)
        override suspend fun me(authorization: String): UserProfileDto { check(); return user }
        override suspend fun updateMe(authorization: String, request: UpdateUserRequestDto): UserProfileDto { check(); return user }
        override suspend fun bodyCalibrations(authorization: String) = emptyList<BodyCalibrationDto>()
        override suspend fun latestBodyCalibration(authorization: String) = throw NoSuchElementException()
        override suspend fun createBodyCalibration(authorization: String, request: CreateBodyCalibrationRequestDto) = throw UnsupportedOperationException()
        override suspend fun updateBodyCalibration(authorization: String, id: String, request: UpdateBodyCalibrationRequestDto) = throw UnsupportedOperationException()
        override suspend fun deleteBodyCalibration(authorization: String, id: String) {}
        override suspend fun clearBodyCalibrations(authorization: String) {}
        override suspend fun listFridge(authorization: String, search: String?): FridgeListDto { check(); return FridgeListDto() }
        override suspend fun getFridgeItem(authorization: String, id: String) = throw NoSuchElementException()
        override suspend fun add(authorization: String, request: AddFridgeItemRequestDto) = throw UnsupportedOperationException()
        override suspend fun update(authorization: String, id: String, request: UpdateFridgeItemRequestDto) = throw UnsupportedOperationException()
        override suspend fun subtract(authorization: String, id: String, request: SubtractFridgeItemRequestDto): Response<FridgeEntryDto> = Response.success<FridgeEntryDto>(204, null)
        override suspend fun deleteFridgeItem(authorization: String, id: String) {}
        override suspend fun clearAll(authorization: String) {}
        override suspend fun listHistory(authorization: String, date: String?, startDate: String?, endDate: String?, mealSlotId: String?) = emptyList<MealHistoryDto>()
        override suspend fun summary(authorization: String, date: String?, period: String) = MealHistorySummaryDto(period = period)
        override suspend fun getHistory(authorization: String, id: String) = throw NoSuchElementException()
        override suspend fun createHistory(authorization: String, request: CreateMealHistoryRequestDto) = throw UnsupportedOperationException()
        override suspend fun updateHistory(authorization: String, id: String, request: UpdateMealHistoryRequestDto) = throw UnsupportedOperationException()
        override suspend fun deleteHistory(authorization: String, id: String) {}
        override suspend fun listCustomMeals(authorization: String) = emptyList<CustomMealDto>()
        override suspend fun createCustomMeal(authorization: String, request: CreateCustomMealRequestDto) = CustomMealDto("cm1", request.name)
        override suspend fun deleteCustomMeal(authorization: String, id: String) {}
        override suspend fun listMealPlans(authorization: String) = emptyList<MealPlanDto>()
        override suspend fun getMealPlan(authorization: String, id: String) = throw NoSuchElementException()
        override suspend fun create(authorization: String, request: CreateMealPlanRequestDto) = throw UnsupportedOperationException()
        override suspend fun generate(authorization: String, request: GenerateMealPlanRequestDto) = throw UnsupportedOperationException()
        override suspend fun deleteMealPlan(authorization: String, id: String) {}
        override suspend fun updatePlannedMeal(authorization: String, planId: String, plannedMealId: String, request: UpdatePlannedMealRequestDto) = throw UnsupportedOperationException()
        override suspend fun eatPlannedMeal(authorization: String, planId: String, plannedMealId: String, request: EatPlannedMealRequestDto): EatPlannedMealResponseDto = throw UnsupportedOperationException()
    }
}

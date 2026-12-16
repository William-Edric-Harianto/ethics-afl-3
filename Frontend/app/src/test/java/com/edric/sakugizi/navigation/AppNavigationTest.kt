package com.edric.sakugizi.navigation

import android.content.Context
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.createGraph
import androidx.navigation.toRoute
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
import com.edric.sakugizi.viewmodels.AppViewModel
import com.edric.sakugizi.viewmodels.AuthViewModel
import com.edric.sakugizi.viewmodels.CalculatorViewModel
import com.edric.sakugizi.viewmodels.FridgeViewModel
import com.edric.sakugizi.viewmodels.HomeTrackerViewModel
import com.edric.sakugizi.viewmodels.PlannerViewModel
import com.edric.sakugizi.viewmodels.ProfileViewModel
import com.edric.sakugizi.ui.MainTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], manifest = Config.NONE)
class AppNavigationTest {
    private lateinit var navController: NavHostController

    @Before
    fun setUp() {
        val context = RuntimeEnvironment.getApplication()
        val preferences = context.getSharedPreferences("app_nav_test", Context.MODE_PRIVATE)
            .also { it.edit().clear().commit() }
        val retrofit = createRetrofit("http://localhost:3000/")
        val app = AppViewModel(
            authRepository = AuthRepository(retrofit.create(AuthService::class.java)),
            referenceRepository = ReferenceRepository(retrofit.create(ReferenceService::class.java)),
            calculatorRepository = CalculatorRepository(retrofit.create(CalculatorService::class.java)),
            profileRepository = ProfileRepository(retrofit.create(ProfileService::class.java)),
            fridgeRepository = FridgeRepository(retrofit.create(FridgeService::class.java)),
            mealRepository = MealRepository(retrofit.create(MealService::class.java)),
            plannerRepository = PlannerRepository(retrofit.create(PlannerService::class.java)),
            preferences = preferences
        )
        val authViewModel = AuthViewModel(app)
        val calculatorViewModel = CalculatorViewModel(app.referenceRepository, app.calculatorRepository)
        val homeViewModel = HomeTrackerViewModel(app.mealRepository) {}
        val fridgeViewModel = FridgeViewModel(app.fridgeRepository) {}
        val plannerViewModel = PlannerViewModel(app.plannerRepository) {}
        val profileViewModel = ProfileViewModel(app.profileRepository, app.mealRepository) {}

        navController = NavHostController(context).apply {
            navigatorProvider.addNavigator(ComposeNavigator())
            graph = createGraph(startDestination = SplashRoute) {
                launchNavigation(navController = this@apply, app = app)
                authNavigation(
                    navController = this@apply,
                    authViewModel = authViewModel,
                    onBack = {},
                    onAuthSuccess = {}
                )
                homeNavigation(
                    navController = this@apply,
                    app = app,
                    homeViewModel = homeViewModel,
                    profileViewModel = profileViewModel,
                    calculatorViewModel = calculatorViewModel,
                    onSetNotice = {}
                )
                calculatorNavigation(
                    navController = this@apply,
                    app = app,
                    calculatorViewModel = calculatorViewModel,
                    homeViewModel = homeViewModel,
                    onRequireLoginForMeal = {},
                    onSetNotice = {}
                )
                plannerNavigation(
                    navController = this@apply,
                    app = app,
                    plannerViewModel = plannerViewModel,
                    profileViewModel = profileViewModel,
                    fridgeViewModel = fridgeViewModel,
                    calculatorViewModel = calculatorViewModel,
                    homeViewModel = homeViewModel
                )
                fridgeNavigation(
                    navController = this@apply,
                    app = app,
                    fridgeViewModel = fridgeViewModel,
                    calculatorViewModel = calculatorViewModel
                )
                profileNavigation(
                    navController = this@apply,
                    app = app,
                    profileViewModel = profileViewModel,
                    onSetNotice = {},
                    onLogout = {}
                )
            }
        }
    }

    @Test
    fun `start destination is splash and launch routes are full-screen and unprotected`() {
        assertTrue(navController.currentDestination?.hasRoute<SplashRoute>() == true)
        assertTrue(navController.currentDestination.isFullScreenLaunchRoute())
        assertFalse(navController.currentDestination.isProtectedRoute())
        assertNull(navController.currentDestination.toMainTab())

        navController.navigate(OnboardingRoute(isReplay = false)) {
            popUpTo<SplashRoute> { inclusive = true }
            launchSingleTop = true
        }
        assertTrue(navController.currentDestination?.hasRoute<OnboardingRoute>() == true)
        assertTrue(navController.currentDestination.isFullScreenLaunchRoute())
        assertFalse(navController.currentDestination.isProtectedRoute())
        assertFalse(navController.currentBackStackEntry!!.toRoute<OnboardingRoute>().isReplay)
        assertNull(navController.previousBackStackEntry)
    }

    @Test
    fun `nested auth graph opens login by default, supports register switch, and pops cleanly`() {
        navController.navigateClearingBackStack(CalculatorRoute)
        assertTrue(navController.currentDestination?.hasRoute<CalculatorRoute>() == true)

        // Navigating to AuthGraph opens its startDestination (LoginRoute)
        navController.navigateSingleTop(AuthGraph)
        assertTrue(navController.currentDestination?.hasRoute<LoginRoute>() == true)
        assertTrue(navController.currentDestination.isAuthRoute())
        assertFalse(navController.currentDestination.isProtectedRoute())
        assertNull(navController.currentDestination.toMainTab())

        // Switching Login -> Register replaces Login on the back stack
        navController.navigate(RegisterRoute) {
            popUpTo<LoginRoute> { inclusive = true }
            launchSingleTop = true
        }
        assertTrue(navController.currentDestination?.hasRoute<RegisterRoute>() == true)
        assertTrue(navController.currentDestination.isAuthRoute())

        // Single pop returns directly to CalculatorRoute (AuthGraph is popped completely)
        assertTrue(navController.popBackStack())
        assertTrue(navController.currentDestination?.hasRoute<CalculatorRoute>() == true)
    }

    @Test
    fun `direct navigation to RegisterRoute inside AuthGraph pops back to previous screen`() {
        navController.navigateClearingBackStack(CalculatorRoute)
        navController.navigateSingleTop(RegisterRoute)
        assertTrue(navController.currentDestination?.hasRoute<RegisterRoute>() == true)
        assertTrue(navController.currentDestination.isAuthRoute())

        assertTrue(navController.popBackStack())
        assertTrue(navController.currentDestination?.hasRoute<CalculatorRoute>() == true)
    }

    @Test
    fun `replay onboarding passes typed argument and pops back to profile hub`() {
        navController.navigateToRootTab(MainTab.Profil)
        assertTrue(navController.currentDestination?.hasRoute<ProfileHubRoute>() == true)

        navController.navigateSingleTop(OnboardingRoute(isReplay = true))
        assertTrue(navController.currentDestination?.hasRoute<OnboardingRoute>() == true)
        assertTrue(navController.currentBackStackEntry!!.toRoute<OnboardingRoute>().isReplay)

        assertTrue(navController.popBackStack())
        assertTrue(navController.currentDestination?.hasRoute<ProfileHubRoute>() == true)
    }

    @Test
    fun `route classification and back stack management work across all feature routes`() {
        // Guest-accessible calculator routes
        navController.navigateToRootTab(MainTab.Hitung)
        assertEquals(MainTab.Hitung, navController.currentDestination.toMainTab())
        assertTrue(navController.currentDestination.isAtTabRoot(MainTab.Hitung))
        assertFalse(navController.currentDestination.isProtectedRoute())

        navController.navigateSingleTop(NutritionResultRoute)
        assertEquals(MainTab.Hitung, navController.currentDestination.toMainTab())
        assertFalse(navController.currentDestination.isAtTabRoot(MainTab.Hitung))
        assertFalse(navController.currentDestination.isProtectedRoute())

        // Protected tab routes and sub-routes
        val protectedChecks = listOf(
            HomeRoute to MainTab.Beranda,
            PlannerRoute to MainTab.Rencana,
            PlannerSetupRoute to MainTab.Rencana,
            FridgeRoute to MainTab.Kulkas,
            AddFridgeItemRoute to MainTab.Kulkas,
            ProfileHubRoute to MainTab.Profil,
            BudgetSettingsRoute to MainTab.Profil,
            BodyBmrRoute to MainTab.Profil,
            ActivityTdeeRoute to MainTab.Profil,
            GoalTargetRoute to MainTab.Profil,
            EditAccountRoute to MainTab.Profil
        )
        for ((route, expectedTab) in protectedChecks) {
            navController.navigateSingleTop(route)
            assertEquals(expectedTab, navController.currentDestination.toMainTab())
            assertTrue("Expected $route to be protected", navController.currentDestination.isProtectedRoute())
            assertFalse(navController.currentDestination.isFullScreenLaunchRoute())
        }

        // navigateToRootTab clears the back stack
        navController.navigateToRootTab(MainTab.Beranda)
        assertTrue(navController.currentDestination?.hasRoute<HomeRoute>() == true)
        assertNull(navController.previousBackStackEntry)

        // navigateSingleTop avoids duplicate stacking when tapped repeatedly
        navController.navigateSingleTop(BudgetSettingsRoute)
        navController.navigateSingleTop(BudgetSettingsRoute)
        assertTrue(navController.currentDestination?.hasRoute<BudgetSettingsRoute>() == true)
        assertTrue(navController.previousBackStackEntry?.destination?.hasRoute<HomeRoute>() == true)
        assertTrue(navController.popBackStack())
        assertTrue(navController.currentDestination?.hasRoute<HomeRoute>() == true)
        assertNull(navController.previousBackStackEntry)
    }

    @Test
    fun `start destination helpers classify routes accurately before first back stack entry`() {
        assertTrue(SplashRoute.isFullScreenLaunchStartDestination())
        assertTrue(OnboardingRoute().isFullScreenLaunchStartDestination())
        assertTrue(OnboardingRoute(isReplay = true).isFullScreenLaunchStartDestination())
        assertFalse(CalculatorRoute.isFullScreenLaunchStartDestination())

        assertEquals(MainTab.Beranda, HomeRoute.toMainTabStartDestination())
        assertEquals(MainTab.Hitung, CalculatorRoute.toMainTabStartDestination())
        assertEquals(MainTab.Hitung, NutritionResultRoute.toMainTabStartDestination())
        assertEquals(MainTab.Rencana, PlannerRoute.toMainTabStartDestination())
        assertEquals(MainTab.Kulkas, FridgeRoute.toMainTabStartDestination())
        assertEquals(MainTab.Profil, ProfileHubRoute.toMainTabStartDestination())
        assertNull(SplashRoute.toMainTabStartDestination())
        assertNull(LoginRoute.toMainTabStartDestination())
    }
}

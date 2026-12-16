package com.edric.sakugizi.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.edric.sakugizi.data.models.mealhistory.MealHistoryInput
import com.edric.sakugizi.viewmodels.AppViewModel
import com.edric.sakugizi.viewmodels.AuthViewModel
import com.edric.sakugizi.viewmodels.CalculatorViewModel
import com.edric.sakugizi.viewmodels.FridgeViewModel
import com.edric.sakugizi.viewmodels.HomeTrackerViewModel
import com.edric.sakugizi.viewmodels.PlannerViewModel
import com.edric.sakugizi.viewmodels.ProfileViewModel
import com.edric.sakugizi.ui.AuthMode
import com.edric.sakugizi.ui.MainTab
import com.edric.sakugizi.ui.screen.profil.ActivityTdeeScreen
import com.edric.sakugizi.ui.screen.kulkas.AddFridgeItemScreen
import com.edric.sakugizi.ui.screen.auth.AuthScreen
import com.edric.sakugizi.ui.screen.profil.BodyBmrScreen
import com.edric.sakugizi.ui.screen.profil.BudgetSettingsScreen
import com.edric.sakugizi.ui.screen.hitung.CalculatorScreen
import com.edric.sakugizi.ui.screen.profil.EditAccountScreen
import com.edric.sakugizi.ui.screen.kulkas.FridgeScreen
import com.edric.sakugizi.ui.screen.profil.GoalTargetScreen
import com.edric.sakugizi.ui.screen.beranda.HomeTrackerScreen
import com.edric.sakugizi.ui.screen.hitung.NutritionResultScreen
import com.edric.sakugizi.ui.screen.onboarding.OnboardingScreen
import com.edric.sakugizi.ui.screen.rencana.PlannerScreen
import com.edric.sakugizi.ui.screen.rencana.PlannerSetupScreen
import com.edric.sakugizi.ui.screen.profil.ProfileHubScreen
import com.edric.sakugizi.ui.screen.splash.SplashScreen

fun NavHostController.navigateSingleTop(route: Any) {
    navigate(route) {
        launchSingleTop = true
    }
}

fun NavHostController.navigateClearingBackStack(route: Any) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

fun NavHostController.navigateToRootTab(tab: MainTab) {
    if (currentDestination.isAtTabRoot(tab)) return
    navigateClearingBackStack(tab.rootRoute())
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: Any = SplashRoute,
    app: AppViewModel,
    authViewModel: AuthViewModel,
    calculatorViewModel: CalculatorViewModel,
    homeViewModel: HomeTrackerViewModel,
    fridgeViewModel: FridgeViewModel,
    plannerViewModel: PlannerViewModel,
    profileViewModel: ProfileViewModel,
    onAuthBack: () -> Unit,
    onAuthSuccess: () -> Unit,
    onRequireLoginForMeal: (MealHistoryInput) -> Unit,
    onSetNotice: (String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {
        launchNavigation(
            navController = navController,
            app = app
        )
        authNavigation(
            navController = navController,
            authViewModel = authViewModel,
            onBack = onAuthBack,
            onAuthSuccess = onAuthSuccess
        )
        homeNavigation(
            navController = navController,
            app = app,
            homeViewModel = homeViewModel,
            profileViewModel = profileViewModel,
            calculatorViewModel = calculatorViewModel,
            onSetNotice = onSetNotice
        )
        calculatorNavigation(
            navController = navController,
            app = app,
            calculatorViewModel = calculatorViewModel,
            homeViewModel = homeViewModel,
            onRequireLoginForMeal = onRequireLoginForMeal,
            onSetNotice = onSetNotice
        )
        plannerNavigation(
            navController = navController,
            app = app,
            plannerViewModel = plannerViewModel,
            profileViewModel = profileViewModel,
            fridgeViewModel = fridgeViewModel,
            calculatorViewModel = calculatorViewModel,
            homeViewModel = homeViewModel
        )
        fridgeNavigation(
            navController = navController,
            app = app,
            fridgeViewModel = fridgeViewModel,
            calculatorViewModel = calculatorViewModel
        )
        profileNavigation(
            navController = navController,
            app = app,
            profileViewModel = profileViewModel,
            onSetNotice = onSetNotice,
            onLogout = onLogout
        )
    }
}

internal fun NavGraphBuilder.launchNavigation(
    navController: NavHostController,
    app: AppViewModel
) {
    composable<SplashRoute> {
        SplashScreen(
            onFinished = {
                val current = app.uiState.value
                val nextRoute: Any = when {
                    !current.introDone -> OnboardingRoute(isReplay = false)
                    current.token != null -> HomeRoute
                    else -> CalculatorRoute
                }
                navController.navigate(nextRoute) {
                    popUpTo<SplashRoute> { inclusive = true }
                    launchSingleTop = true
                }
            }
        )
    }

    composable<OnboardingRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<OnboardingRoute>()
        OnboardingScreen(
            onComplete = {
                if (route.isReplay) {
                    if (!navController.popBackStack()) {
                        val fallback: Any = if (app.uiState.value.token != null) {
                            HomeRoute
                        } else {
                            CalculatorRoute
                        }
                        navController.navigateClearingBackStack(fallback)
                    }
                } else {
                    app.markIntroDone()
                    val targetRoute: Any = if (app.uiState.value.token != null) {
                        HomeRoute
                    } else {
                        CalculatorRoute
                    }
                    navController.navigateClearingBackStack(targetRoute)
                }
            }
        )
    }
}

internal fun NavGraphBuilder.authNavigation(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    navigation<AuthGraph>(startDestination = LoginRoute) {
        composable<LoginRoute> {
            AuthScreen(
                mode = AuthMode.Masuk,
                authViewModel = authViewModel,
                onSwitchMode = {
                    navController.navigate(RegisterRoute) {
                        popUpTo<LoginRoute> { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onBack = onBack,
                onAuthSuccess = onAuthSuccess
            )
        }

        composable<RegisterRoute> {
            AuthScreen(
                mode = AuthMode.Daftar,
                authViewModel = authViewModel,
                onSwitchMode = {
                    navController.navigate(LoginRoute) {
                        popUpTo<RegisterRoute> { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onBack = onBack,
                onAuthSuccess = onAuthSuccess
            )
        }
    }
}

internal fun NavGraphBuilder.homeNavigation(
    navController: NavHostController,
    app: AppViewModel,
    homeViewModel: HomeTrackerViewModel,
    profileViewModel: ProfileViewModel,
    calculatorViewModel: CalculatorViewModel,
    onSetNotice: (String) -> Unit
) {
    composable<HomeRoute> {
        val appState by app.uiState.collectAsStateWithLifecycle()
        appState.token?.let { activeToken ->
            HomeTrackerScreen(
                homeViewModel = homeViewModel,
                profileViewModel = profileViewModel,
                displayName = appState.displayName,
                token = activeToken,
                sessionVersion = appState.sessionVersion,
                onAddMealForSlot = { slot, date ->
                    calculatorViewModel.setActiveMealContext(slot, date)
                    onSetNotice("")
                    navController.navigateToRootTab(MainTab.Hitung)
                },
                onOpenBudget = { navController.navigateSingleTop(BudgetSettingsRoute) },
                onOpenTarget = { navController.navigateSingleTop(GoalTargetRoute) }
            )
        }
    }
}

internal fun NavGraphBuilder.calculatorNavigation(
    navController: NavHostController,
    app: AppViewModel,
    calculatorViewModel: CalculatorViewModel,
    homeViewModel: HomeTrackerViewModel,
    onRequireLoginForMeal: (MealHistoryInput) -> Unit,
    onSetNotice: (String) -> Unit
) {
    composable<CalculatorRoute> {
        val appState by app.uiState.collectAsStateWithLifecycle()
        CalculatorScreen(
            calculatorViewModel = calculatorViewModel,
            loggedIn = appState.token != null,
            onResultReady = {
                navController.navigateSingleTop(NutritionResultRoute)
            }
        )
    }

    composable<NutritionResultRoute> {
        val calcState by calculatorViewModel.uiState.collectAsStateWithLifecycle()
        val result = calcState.result
        if (result == null) {
            LaunchedEffect(Unit) {
                navController.popBackStack()
            }
        } else {
            NutritionResultScreen(
                result = result,
                artKind = calcState.resultArtKind,
                amountLabel = calcState.resultAmountLabel,
                initialSlot = calcState.activeMealSlot,
                availableSlots = calcState.mealSlots.map { it.name },
                homeViewModel = homeViewModel,
                onBack = { navController.popBackStack() },
                onSave = { slotName ->
                    val req = calculatorViewModel.buildMealHistoryRequest(slotName)
                    if (req != null) {
                        val activeToken = app.uiState.value.token
                        if (activeToken == null) {
                            onRequireLoginForMeal(req)
                        } else {
                            homeViewModel.logMeal(activeToken, req) {
                                onSetNotice("Berhasil dicatat!")
                                navController.navigateToRootTab(MainTab.Beranda)
                            }
                        }
                    }
                },
                onCalculateAgain = { navController.popBackStack() }
            )
        }
    }
}

internal fun NavGraphBuilder.plannerNavigation(
    navController: NavHostController,
    app: AppViewModel,
    plannerViewModel: PlannerViewModel,
    profileViewModel: ProfileViewModel,
    fridgeViewModel: FridgeViewModel,
    calculatorViewModel: CalculatorViewModel,
    homeViewModel: HomeTrackerViewModel
) {
    composable<PlannerRoute> {
        val appState by app.uiState.collectAsStateWithLifecycle()
        appState.token?.let { activeToken ->
            PlannerScreen(
                plannerViewModel = plannerViewModel,
                profileViewModel = profileViewModel,
                calculatorViewModel = calculatorViewModel,
                token = activeToken,
                sessionVersion = appState.sessionVersion,
                onOpenSetup = { navController.navigateSingleTop(PlannerSetupRoute) },
                onMealLogged = { deductedFridge ->
                    homeViewModel.load(activeToken, appState.sessionVersion, force = true)
                    if (deductedFridge) {
                        fridgeViewModel.load(activeToken, appState.sessionVersion, force = true)
                    }
                }
            )
        }
    }

    composable<PlannerSetupRoute> {
        val appState by app.uiState.collectAsStateWithLifecycle()
        appState.token?.let { activeToken ->
            PlannerSetupScreen(
                plannerViewModel = plannerViewModel,
                profileViewModel = profileViewModel,
                fridgeViewModel = fridgeViewModel,
                calculatorViewModel = calculatorViewModel,
                token = activeToken,
                sessionVersion = appState.sessionVersion,
                onBack = { navController.popBackStack() },
                onOpenTarget = { navController.navigateSingleTop(GoalTargetRoute) },
                onOpenBudget = { navController.navigateSingleTop(BudgetSettingsRoute) },
                onGenerated = { navController.popBackStack() }
            )
        }
    }
}

internal fun NavGraphBuilder.fridgeNavigation(
    navController: NavHostController,
    app: AppViewModel,
    fridgeViewModel: FridgeViewModel,
    calculatorViewModel: CalculatorViewModel
) {
    composable<FridgeRoute> {
        val appState by app.uiState.collectAsStateWithLifecycle()
        appState.token?.let { activeToken ->
            FridgeScreen(
                fridgeViewModel = fridgeViewModel,
                calculatorViewModel = calculatorViewModel,
                token = activeToken,
                sessionVersion = appState.sessionVersion,
                onOpenAdd = { navController.navigateSingleTop(AddFridgeItemRoute) }
            )
        }
    }

    composable<AddFridgeItemRoute> {
        val appState by app.uiState.collectAsStateWithLifecycle()
        appState.token?.let { activeToken ->
            AddFridgeItemScreen(
                fridgeViewModel = fridgeViewModel,
                calculatorViewModel = calculatorViewModel,
                token = activeToken,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}

internal fun NavGraphBuilder.profileNavigation(
    navController: NavHostController,
    app: AppViewModel,
    profileViewModel: ProfileViewModel,
    onSetNotice: (String) -> Unit,
    onLogout: () -> Unit
) {
    composable<ProfileHubRoute> {
        val appState by app.uiState.collectAsStateWithLifecycle()
        appState.token?.let { activeToken ->
            ProfileHubScreen(
                profileViewModel = profileViewModel,
                displayName = appState.displayName,
                token = activeToken,
                sessionVersion = appState.sessionVersion,
                onOpenBudget = { navController.navigateSingleTop(BudgetSettingsRoute) },
                onOpenBody = { navController.navigateSingleTop(BodyBmrRoute) },
                onOpenActivity = { navController.navigateSingleTop(ActivityTdeeRoute) },
                onOpenTarget = { navController.navigateSingleTop(GoalTargetRoute) },
                onOpenAccount = { navController.navigateSingleTop(EditAccountRoute) },
                onReplayOnboarding = {
                    onSetNotice("")
                    navController.navigateSingleTop(OnboardingRoute(isReplay = true))
                },
                onLogout = onLogout
            )
        }
    }

    composable<BudgetSettingsRoute> {
        val appState by app.uiState.collectAsStateWithLifecycle()
        appState.token?.let { activeToken ->
            BudgetSettingsScreen(
                profileViewModel = profileViewModel,
                token = activeToken,
                sessionVersion = appState.sessionVersion,
                onBack = { navController.popBackStack() }
            )
        }
    }

    composable<BodyBmrRoute> {
        val appState by app.uiState.collectAsStateWithLifecycle()
        appState.token?.let { activeToken ->
            BodyBmrScreen(
                profileViewModel = profileViewModel,
                token = activeToken,
                sessionVersion = appState.sessionVersion,
                onBack = { navController.popBackStack() },
                onNextActivity = { navController.navigateSingleTop(ActivityTdeeRoute) }
            )
        }
    }

    composable<ActivityTdeeRoute> {
        val appState by app.uiState.collectAsStateWithLifecycle()
        appState.token?.let { activeToken ->
            ActivityTdeeScreen(
                profileViewModel = profileViewModel,
                token = activeToken,
                sessionVersion = appState.sessionVersion,
                onBack = { navController.popBackStack() },
                onOpenBody = { navController.navigateSingleTop(BodyBmrRoute) },
                onNextTarget = { navController.navigateSingleTop(GoalTargetRoute) }
            )
        }
    }

    composable<GoalTargetRoute> {
        val appState by app.uiState.collectAsStateWithLifecycle()
        appState.token?.let { activeToken ->
            GoalTargetScreen(
                profileViewModel = profileViewModel,
                token = activeToken,
                sessionVersion = appState.sessionVersion,
                onBack = { navController.popBackStack() },
                onOpenBody = { navController.navigateSingleTop(BodyBmrRoute) }
            )
        }
    }

    composable<EditAccountRoute> {
        val appState by app.uiState.collectAsStateWithLifecycle()
        appState.token?.let { activeToken ->
            EditAccountScreen(
                profileViewModel = profileViewModel,
                displayName = appState.displayName,
                token = activeToken,
                sessionVersion = appState.sessionVersion,
                onBack = { navController.popBackStack() },
                onUpdateDisplayName = { app.updateDisplayName(it) }
            )
        }
    }
}

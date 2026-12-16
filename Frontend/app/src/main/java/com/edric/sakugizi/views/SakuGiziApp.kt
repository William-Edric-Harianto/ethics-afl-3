package com.edric.sakugizi.views

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.edric.sakugizi.navigation.ActivityTdeeDestination
import com.edric.sakugizi.navigation.AddFridgeItemDestination
import com.edric.sakugizi.navigation.BodyBmrDestination
import com.edric.sakugizi.navigation.BudgetSettingsDestination
import com.edric.sakugizi.navigation.CalculatorDestination
import com.edric.sakugizi.navigation.EditAccountDestination
import com.edric.sakugizi.navigation.FridgeDestination
import com.edric.sakugizi.navigation.GoalTargetDestination
import com.edric.sakugizi.navigation.HomeDestination
import com.edric.sakugizi.navigation.LoginDestination
import com.edric.sakugizi.navigation.NutritionResultDestination
import com.edric.sakugizi.navigation.OnboardingDestination
import com.edric.sakugizi.navigation.PlannerDestination
import com.edric.sakugizi.navigation.PlannerSetupDestination
import com.edric.sakugizi.navigation.ProfileHubDestination
import com.edric.sakugizi.navigation.RegisterDestination
import com.edric.sakugizi.navigation.SplashDestination
import com.edric.sakugizi.ui.theme.SakuCanvasBg
import com.edric.sakugizi.viewmodels.AppViewModel
import com.edric.sakugizi.viewmodels.AuthViewModel
import com.edric.sakugizi.viewmodels.CalculatorViewModel
import com.edric.sakugizi.viewmodels.FridgeViewModel
import com.edric.sakugizi.viewmodels.HomeTrackerViewModel
import com.edric.sakugizi.viewmodels.PlannerViewModel
import com.edric.sakugizi.viewmodels.ProfileViewModel

@Composable
fun SakuGiziApp(
    app: AppViewModel = viewModel(factory = AppViewModel.Factory),
    navController: NavHostController = rememberNavController(),
    startDestination: Any = SplashDestination
) {
    val authViewModel: AuthViewModel = viewModel(factory = viewModelFactory {
        initializer { AuthViewModel(app) }
    })
    val calculatorViewModel: CalculatorViewModel = viewModel(factory = viewModelFactory {
        initializer { CalculatorViewModel(app.referenceRepository, app.calculatorRepository) }
    })
    val homeViewModel: HomeTrackerViewModel = viewModel(factory = viewModelFactory {
        initializer { HomeTrackerViewModel(app.mealRepository) { authViewModel.logout(expired = true) } }
    })
    val fridgeViewModel: FridgeViewModel = viewModel(factory = viewModelFactory {
        initializer { FridgeViewModel(app.fridgeRepository) { authViewModel.logout(expired = true) } }
    })
    val plannerViewModel: PlannerViewModel = viewModel(factory = viewModelFactory {
        initializer { PlannerViewModel(app.plannerRepository) { authViewModel.logout(expired = true) } }
    })
    val profileViewModel: ProfileViewModel = viewModel(factory = viewModelFactory {
        initializer {
            ProfileViewModel(app.profileRepository, app.mealRepository) {
                authViewModel.logout(expired = true)
            }
        }
    })

    val appState by app.uiState.collectAsStateWithLifecycle()
    val token = appState.token
    val loggedIn = token != null

    var notice by remember { mutableStateOf("") }
    var showLoginGate by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<UiPendingAction?>(null) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    LaunchedEffect(token, navBackStackEntry) {
        if (token == null) {
            homeViewModel.clearSession()
            fridgeViewModel.clearSession()
            plannerViewModel.clearSession()
            profileViewModel.clearSession()
            val isProtected = currentDestination?.let { dest ->
                !dest.hasRoute<SplashDestination>() &&
                    !dest.hasRoute<OnboardingDestination>() &&
                    !dest.hasRoute<CalculatorDestination>() &&
                    !dest.hasRoute<NutritionResultDestination>() &&
                    !dest.hasRoute<LoginDestination>() &&
                    !dest.hasRoute<RegisterDestination>()
            } == true
            if (isProtected) {
                val nextDest: Any = if (authViewModel.uiState.value.loginMessage != null) {
                    LoginDestination
                } else {
                    CalculatorDestination
                }
                navController.navigate(nextDest) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            }
        }
    }

    LaunchedEffect(token, appState.sessionVersion) {
        if (token != null) {
            profileViewModel.load(token, appState.sessionVersion)
        }
    }

    val isFullScreenLaunch = if (currentDestination == null) {
        startDestination == SplashDestination || startDestination == OnboardingDestination
    } else {
        currentDestination.hasRoute<SplashDestination>() ||
            currentDestination.hasRoute<OnboardingDestination>()
    }

    val selectedTab: MainTab? = when {
        currentDestination == null -> when (startDestination) {
            HomeDestination -> MainTab.Beranda
            CalculatorDestination, NutritionResultDestination -> MainTab.Hitung
            PlannerDestination, PlannerSetupDestination -> MainTab.Rencana
            FridgeDestination, AddFridgeItemDestination -> MainTab.Kulkas
            ProfileHubDestination, BudgetSettingsDestination, BodyBmrDestination,
            ActivityTdeeDestination, GoalTargetDestination, EditAccountDestination -> MainTab.Profil
            else -> null
        }
        currentDestination.hasRoute<LoginDestination>() ||
            currentDestination.hasRoute<RegisterDestination>() -> null
        currentDestination.hasRoute<HomeDestination>() -> MainTab.Beranda
        currentDestination.hasRoute<CalculatorDestination>() ||
            currentDestination.hasRoute<NutritionResultDestination>() -> MainTab.Hitung
        currentDestination.hasRoute<PlannerDestination>() ||
            currentDestination.hasRoute<PlannerSetupDestination>() -> MainTab.Rencana
        currentDestination.hasRoute<FridgeDestination>() ||
            currentDestination.hasRoute<AddFridgeItemDestination>() -> MainTab.Kulkas
        currentDestination.hasRoute<ProfileHubDestination>() ||
            currentDestination.hasRoute<BudgetSettingsDestination>() ||
            currentDestination.hasRoute<BodyBmrDestination>() ||
            currentDestination.hasRoute<ActivityTdeeDestination>() ||
            currentDestination.hasRoute<GoalTargetDestination>() ||
            currentDestination.hasRoute<EditAccountDestination>() -> MainTab.Profil
        else -> null
    }

    fun navigateToRootTab(tab: MainTab) {
        val activeDestination = navController.currentDestination
        val alreadyAtRoot = when (tab) {
            MainTab.Beranda -> activeDestination?.hasRoute<HomeDestination>() == true
            MainTab.Hitung -> activeDestination?.hasRoute<CalculatorDestination>() == true
            MainTab.Rencana -> activeDestination?.hasRoute<PlannerDestination>() == true
            MainTab.Kulkas -> activeDestination?.hasRoute<FridgeDestination>() == true
            MainTab.Profil -> activeDestination?.hasRoute<ProfileHubDestination>() == true
        }
        if (alreadyAtRoot) return

        val dest: Any = when (tab) {
            MainTab.Beranda -> HomeDestination
            MainTab.Hitung -> CalculatorDestination
            MainTab.Rencana -> PlannerDestination
            MainTab.Kulkas -> FridgeDestination
            MainTab.Profil -> ProfileHubDestination
        }
        navController.navigate(dest) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun handleTabClick(tab: MainTab) {
        val isSignedIn = app.uiState.value.token != null
        if (!isSignedIn && tab != MainTab.Hitung) {
            pendingAction = UiPendingAction.OpenTab(tab)
            showLoginGate = true
            return
        }
        notice = ""
        navigateToRootTab(tab)
    }

    fun handleAuthSuccess() {
        val freshToken = app.uiState.value.token ?: return
        val freshVersion = app.uiState.value.sessionVersion
        val action = pendingAction
        pendingAction = null
        profileViewModel.load(freshToken, freshVersion, force = true)
        when (action) {
            is UiPendingAction.SaveMeal -> {
                homeViewModel.logMeal(freshToken, action.request) {
                    notice = "Makanan berhasil dicatat ke Beranda!"
                    navigateToRootTab(MainTab.Beranda)
                }
            }
            is UiPendingAction.OpenTab -> {
                notice = "Selamat datang kembali!"
                navigateToRootTab(action.tab)
            }
            null -> {
                notice = "Selamat datang di SakuGizi!"
                navigateToRootTab(MainTab.Beranda)
            }
        }
    }

    fun handleLogout() {
        homeViewModel.clearSession()
        fridgeViewModel.clearSession()
        plannerViewModel.clearSession()
        profileViewModel.clearSession()
        pendingAction = null
        authViewModel.logout(expired = false)
        notice = "Kamu kembali ke Mode Tamu. Masuk lagi kapan saja, ya."
        navigateToRootTab(MainTab.Hitung)
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(SakuCanvasBg),
        containerColor = SakuCanvasBg,
        topBar = {
            if (!isFullScreenLaunch) {
                SakuTopAppBar(
                    onBellClick = {
                        notice = if (notice.isNotEmpty()) {
                            ""
                        } else {
                            "Semangat! Jangan lupa makan siang dan minum air, ya."
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (!isFullScreenLaunch) {
                SakuBottomNavBar(
                    selectedTab = selectedTab,
                    onSelectTab = { handleTabClick(it) }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SakuCanvasBg)
                .then(if (isFullScreenLaunch) Modifier else Modifier.padding(innerPadding))
        ) {
            if (!isFullScreenLaunch && notice.isNotEmpty()) {
                SakuNoticeBanner(
                    message = notice,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                )
            }

            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.weight(1f),
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None },
                popEnterTransition = { EnterTransition.None },
                popExitTransition = { ExitTransition.None }
            ) {
                composable<SplashDestination> {
                    SplashView(
                        onFinished = {
                            val nextDest: Any = when {
                                !app.uiState.value.introDone -> OnboardingDestination
                                app.uiState.value.token != null -> HomeDestination
                                else -> CalculatorDestination
                            }
                            navController.navigate(nextDest) {
                                popUpTo<SplashDestination> { inclusive = true }
                            }
                        }
                    )
                }

                composable<OnboardingDestination> {
                    OnboardingView(
                        onComplete = {
                            app.markIntroDone()
                            val targetDest: Any = if (app.uiState.value.token != null) {
                                HomeDestination
                            } else {
                                CalculatorDestination
                            }
                            navController.navigate(targetDest) {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        }
                    )
                }

                composable<LoginDestination> {
                    AuthView(
                        mode = AuthMode.Masuk,
                        authViewModel = authViewModel,
                        onSwitchMode = {
                            navController.navigate(RegisterDestination) {
                                popUpTo<LoginDestination> { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onBack = {
                            pendingAction = null
                            if (!navController.popBackStack()) {
                                navigateToRootTab(MainTab.Hitung)
                            }
                        },
                        onSubmit = { authViewModel.login { handleAuthSuccess() } }
                    )
                }

                composable<RegisterDestination> {
                    AuthView(
                        mode = AuthMode.Daftar,
                        authViewModel = authViewModel,
                        onSwitchMode = {
                            navController.navigate(LoginDestination) {
                                popUpTo<RegisterDestination> { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onBack = {
                            pendingAction = null
                            if (!navController.popBackStack()) {
                                navigateToRootTab(MainTab.Hitung)
                            }
                        },
                        onSubmit = { authViewModel.register { handleAuthSuccess() } }
                    )
                }

                composable<HomeDestination> {
                    token?.let { activeToken ->
                        HomeTrackerView(
                            homeViewModel = homeViewModel,
                            profileViewModel = profileViewModel,
                            displayName = appState.displayName,
                            token = activeToken,
                            sessionVersion = appState.sessionVersion,
                            onAddMealForSlot = { slot, date ->
                                calculatorViewModel.setActiveMealContext(slot, date)
                                notice = ""
                                navigateToRootTab(MainTab.Hitung)
                            },
                            onOpenBudget = { navController.navigate(BudgetSettingsDestination) },
                            onOpenTarget = { navController.navigate(GoalTargetDestination) }
                        )
                    }
                }

                composable<CalculatorDestination> {
                    CalculatorView(
                        calculatorViewModel = calculatorViewModel,
                        loggedIn = loggedIn,
                        onResultReady = {
                            navController.navigate(NutritionResultDestination)
                        }
                    )
                }

                composable<NutritionResultDestination> {
                    val calcState by calculatorViewModel.uiState.collectAsStateWithLifecycle()
                    calcState.result?.let { result ->
                        NutritionResultView(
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
                                        pendingAction = UiPendingAction.SaveMeal(req)
                                        showLoginGate = true
                                    } else {
                                        homeViewModel.logMeal(activeToken, req) {
                                            notice = "Berhasil dicatat!"
                                            navigateToRootTab(MainTab.Beranda)
                                        }
                                    }
                                }
                            },
                            onCalculateAgain = { navController.popBackStack() }
                        )
                    }
                }

                composable<PlannerDestination> {
                    token?.let { activeToken ->
                        PlannerView(
                            plannerViewModel = plannerViewModel,
                            profileViewModel = profileViewModel,
                            calculatorViewModel = calculatorViewModel,
                            token = activeToken,
                            sessionVersion = appState.sessionVersion,
                            onOpenSetup = { navController.navigate(PlannerSetupDestination) },
                            onMealLogged = { deductedFridge ->
                                homeViewModel.load(activeToken, appState.sessionVersion, force = true)
                                if (deductedFridge) {
                                    fridgeViewModel.load(activeToken, appState.sessionVersion, force = true)
                                }
                            }
                        )
                    }
                }

                composable<PlannerSetupDestination> {
                    token?.let { activeToken ->
                        PlannerSetupView(
                            plannerViewModel = plannerViewModel,
                            profileViewModel = profileViewModel,
                            fridgeViewModel = fridgeViewModel,
                            calculatorViewModel = calculatorViewModel,
                            token = activeToken,
                            sessionVersion = appState.sessionVersion,
                            onBack = { navController.popBackStack() },
                            onOpenTarget = { navController.navigate(GoalTargetDestination) },
                            onOpenBudget = { navController.navigate(BudgetSettingsDestination) },
                            onGenerated = { navController.popBackStack() }
                        )
                    }
                }

                composable<FridgeDestination> {
                    token?.let { activeToken ->
                        FridgeView(
                            fridgeViewModel = fridgeViewModel,
                            calculatorViewModel = calculatorViewModel,
                            token = activeToken,
                            sessionVersion = appState.sessionVersion,
                            onOpenAdd = { navController.navigate(AddFridgeItemDestination) }
                        )
                    }
                }

                composable<AddFridgeItemDestination> {
                    token?.let { activeToken ->
                        AddFridgeItemView(
                            fridgeViewModel = fridgeViewModel,
                            calculatorViewModel = calculatorViewModel,
                            token = activeToken,
                            onBack = { navController.popBackStack() },
                            onSaved = { navController.popBackStack() }
                        )
                    }
                }

                composable<ProfileHubDestination> {
                    token?.let { activeToken ->
                        ProfileHubView(
                            profileViewModel = profileViewModel,
                            displayName = appState.displayName,
                            token = activeToken,
                            sessionVersion = appState.sessionVersion,
                            onOpenBudget = { navController.navigate(BudgetSettingsDestination) },
                            onOpenBody = { navController.navigate(BodyBmrDestination) },
                            onOpenActivity = { navController.navigate(ActivityTdeeDestination) },
                            onOpenTarget = { navController.navigate(GoalTargetDestination) },
                            onOpenAccount = { navController.navigate(EditAccountDestination) },
                            onReplayOnboarding = {
                                notice = ""
                                navController.navigate(OnboardingDestination) {
                                    launchSingleTop = true
                                }
                            },
                            onLogout = { handleLogout() }
                        )
                    }
                }

                composable<BudgetSettingsDestination> {
                    token?.let { activeToken ->
                        BudgetSettingsView(
                            profileViewModel = profileViewModel,
                            token = activeToken,
                            sessionVersion = appState.sessionVersion,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }

                composable<BodyBmrDestination> {
                    token?.let { activeToken ->
                        BodyBmrView(
                            profileViewModel = profileViewModel,
                            token = activeToken,
                            sessionVersion = appState.sessionVersion,
                            onBack = { navController.popBackStack() },
                            onNextActivity = { navController.navigate(ActivityTdeeDestination) }
                        )
                    }
                }

                composable<ActivityTdeeDestination> {
                    token?.let { activeToken ->
                        ActivityTdeeView(
                            profileViewModel = profileViewModel,
                            token = activeToken,
                            sessionVersion = appState.sessionVersion,
                            onBack = { navController.popBackStack() },
                            onOpenBody = { navController.navigate(BodyBmrDestination) },
                            onNextTarget = { navController.navigate(GoalTargetDestination) }
                        )
                    }
                }

                composable<GoalTargetDestination> {
                    token?.let { activeToken ->
                        GoalTargetView(
                            profileViewModel = profileViewModel,
                            token = activeToken,
                            sessionVersion = appState.sessionVersion,
                            onBack = { navController.popBackStack() },
                            onOpenBody = { navController.navigate(BodyBmrDestination) }
                        )
                    }
                }

                composable<EditAccountDestination> {
                    token?.let { activeToken ->
                        EditAccountView(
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
        }
    }

    if (showLoginGate) {
        LoginGateBottomSheet(
            onDismiss = {
                showLoginGate = false
                pendingAction = null
            },
            onSelectAuth = { authMode ->
                showLoginGate = false
                val target: Any = if (authMode == AuthMode.Daftar) RegisterDestination else LoginDestination
                navController.navigate(target) {
                    launchSingleTop = true
                }
            }
        )
    }
}

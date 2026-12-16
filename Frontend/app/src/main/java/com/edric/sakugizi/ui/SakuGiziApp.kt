package com.edric.sakugizi.ui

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
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.edric.sakugizi.navigation.AppNavHost
import com.edric.sakugizi.navigation.AuthGraph
import com.edric.sakugizi.navigation.CalculatorRoute
import com.edric.sakugizi.navigation.LoginRoute
import com.edric.sakugizi.navigation.RegisterRoute
import com.edric.sakugizi.navigation.SplashRoute
import com.edric.sakugizi.navigation.isFullScreenLaunchRoute
import com.edric.sakugizi.navigation.isFullScreenLaunchStartDestination
import com.edric.sakugizi.navigation.isProtectedRoute
import com.edric.sakugizi.navigation.navigateClearingBackStack
import com.edric.sakugizi.navigation.navigateSingleTop
import com.edric.sakugizi.navigation.navigateToRootTab
import com.edric.sakugizi.navigation.toMainTab
import com.edric.sakugizi.navigation.toMainTabStartDestination
import com.edric.sakugizi.ui.theme.SakuCanvasBg
import com.edric.sakugizi.ui.widget.auth.LoginGateBottomSheet
import com.edric.sakugizi.ui.widget.general.SakuBottomNavBar
import com.edric.sakugizi.ui.widget.general.SakuNoticeBanner
import com.edric.sakugizi.ui.widget.general.SakuTopAppBar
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
    startDestination: Any = SplashRoute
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
            if (currentDestination.isProtectedRoute()) {
                val nextRoute: Any = if (authViewModel.uiState.value.loginMessage != null) {
                    AuthGraph
                } else {
                    CalculatorRoute
                }
                navController.navigateClearingBackStack(nextRoute)
            }
        }
    }

    LaunchedEffect(token, appState.sessionVersion) {
        if (token != null) {
            profileViewModel.load(token, appState.sessionVersion)
        }
    }

    val isFullScreenLaunch = if (currentDestination == null) {
        startDestination.isFullScreenLaunchStartDestination()
    } else {
        currentDestination.isFullScreenLaunchRoute()
    }

    val selectedTab: MainTab? = if (currentDestination == null) {
        startDestination.toMainTabStartDestination()
    } else {
        currentDestination.toMainTab()
    }

    fun handleTabClick(tab: MainTab) {
        val isSignedIn = app.uiState.value.token != null
        if (!isSignedIn && tab != MainTab.Hitung) {
            pendingAction = UiPendingAction.OpenTab(tab)
            showLoginGate = true
            return
        }
        notice = ""
        navController.navigateToRootTab(tab)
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
                    navController.navigateToRootTab(MainTab.Beranda)
                }
            }
            is UiPendingAction.OpenTab -> {
                notice = "Selamat datang kembali!"
                navController.navigateToRootTab(action.tab)
            }
            null -> {
                notice = "Selamat datang di SakuGizi!"
                navController.navigateToRootTab(MainTab.Beranda)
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
        navController.navigateToRootTab(MainTab.Hitung)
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

            AppNavHost(
                navController = navController,
                startDestination = startDestination,
                app = app,
                authViewModel = authViewModel,
                calculatorViewModel = calculatorViewModel,
                homeViewModel = homeViewModel,
                fridgeViewModel = fridgeViewModel,
                plannerViewModel = plannerViewModel,
                profileViewModel = profileViewModel,
                onAuthBack = {
                    pendingAction = null
                    if (!navController.popBackStack()) {
                        navController.navigateToRootTab(MainTab.Hitung)
                    }
                },
                onAuthSuccess = { handleAuthSuccess() },
                onRequireLoginForMeal = { request ->
                    pendingAction = UiPendingAction.SaveMeal(request)
                    showLoginGate = true
                },
                onSetNotice = { notice = it },
                onLogout = { handleLogout() },
                modifier = Modifier.weight(1f)
            )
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
                val target: Any = if (authMode == AuthMode.Daftar) RegisterRoute else LoginRoute
                navController.navigateSingleTop(target)
            }
        )
    }
}

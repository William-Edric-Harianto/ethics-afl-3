package com.edric.sakugizi.navigation

import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import com.edric.sakugizi.ui.MainTab
import kotlinx.serialization.Serializable

// Launch & Onboarding Flow
@Serializable data object SplashRoute
@Serializable data class OnboardingRoute(val isReplay: Boolean = false)

// Authentication Flow (Nested Navigation Graph)
@Serializable data object AuthGraph
@Serializable data object LoginRoute
@Serializable data object RegisterRoute

// Tab Beranda — Nutrition Tracker
@Serializable data object HomeRoute

// Tab Hitung — Kalkulator Gizi (Public / Guest Mode)
@Serializable data object CalculatorRoute
@Serializable data object NutritionResultRoute

// Tab Rencana — Meal Planner
@Serializable data object PlannerRoute
@Serializable data object PlannerSetupRoute

// Tab Kulkas — Fridge Inventory
@Serializable data object FridgeRoute
@Serializable data object AddFridgeItemRoute

// Tab Profil — Profile & Settings Hub
@Serializable data object ProfileHubRoute
@Serializable data object BudgetSettingsRoute
@Serializable data object BodyBmrRoute
@Serializable data object ActivityTdeeRoute
@Serializable data object GoalTargetRoute
@Serializable data object EditAccountRoute

fun MainTab.rootRoute(): Any = when (this) {
    MainTab.Beranda -> HomeRoute
    MainTab.Hitung -> CalculatorRoute
    MainTab.Rencana -> PlannerRoute
    MainTab.Kulkas -> FridgeRoute
    MainTab.Profil -> ProfileHubRoute
}

fun NavDestination?.isFullScreenLaunchRoute(): Boolean {
    if (this == null) return false
    return hasRoute<SplashRoute>() || hasRoute<OnboardingRoute>()
}

fun Any.isFullScreenLaunchStartDestination(): Boolean =
    this == SplashRoute || this is OnboardingRoute

fun NavDestination?.isAuthRoute(): Boolean {
    if (this == null) return false
    return hierarchy.any { it.hasRoute<AuthGraph>() } ||
        hasRoute<LoginRoute>() ||
        hasRoute<RegisterRoute>()
}

fun NavDestination?.isProtectedRoute(): Boolean {
    if (this == null) return false
    return !isFullScreenLaunchRoute() &&
        !isAuthRoute() &&
        !hasRoute<CalculatorRoute>() &&
        !hasRoute<NutritionResultRoute>()
}

fun NavDestination?.toMainTab(): MainTab? {
    if (this == null) return null
    return when {
        isAuthRoute() -> null
        hasRoute<HomeRoute>() -> MainTab.Beranda
        hasRoute<CalculatorRoute>() || hasRoute<NutritionResultRoute>() -> MainTab.Hitung
        hasRoute<PlannerRoute>() || hasRoute<PlannerSetupRoute>() -> MainTab.Rencana
        hasRoute<FridgeRoute>() || hasRoute<AddFridgeItemRoute>() -> MainTab.Kulkas
        hasRoute<ProfileHubRoute>() ||
            hasRoute<BudgetSettingsRoute>() ||
            hasRoute<BodyBmrRoute>() ||
            hasRoute<ActivityTdeeRoute>() ||
            hasRoute<GoalTargetRoute>() ||
            hasRoute<EditAccountRoute>() -> MainTab.Profil
        else -> null
    }
}

fun Any.toMainTabStartDestination(): MainTab? = when (this) {
    HomeRoute -> MainTab.Beranda
    CalculatorRoute, NutritionResultRoute -> MainTab.Hitung
    PlannerRoute, PlannerSetupRoute -> MainTab.Rencana
    FridgeRoute, AddFridgeItemRoute -> MainTab.Kulkas
    ProfileHubRoute, BudgetSettingsRoute, BodyBmrRoute,
    ActivityTdeeRoute, GoalTargetRoute, EditAccountRoute -> MainTab.Profil
    else -> null
}

fun NavDestination?.isAtTabRoot(tab: MainTab): Boolean {
    if (this == null) return false
    return when (tab) {
        MainTab.Beranda -> hasRoute<HomeRoute>()
        MainTab.Hitung -> hasRoute<CalculatorRoute>()
        MainTab.Rencana -> hasRoute<PlannerRoute>()
        MainTab.Kulkas -> hasRoute<FridgeRoute>()
        MainTab.Profil -> hasRoute<ProfileHubRoute>()
    }
}

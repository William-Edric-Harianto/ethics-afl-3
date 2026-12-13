package com.edric.sakugizi.navigation

import kotlinx.serialization.Serializable

// Launch & Onboarding Flow
@Serializable data object SplashDestination
@Serializable data object OnboardingDestination

// Authentication
@Serializable data object LoginDestination
@Serializable data object RegisterDestination

// Tab Beranda — Nutrition Tracker
@Serializable data object HomeDestination

// Tab Hitung — Kalkulator Gizi (Public / Guest Mode)
@Serializable data object CalculatorDestination
@Serializable data object NutritionResultDestination

// Tab Rencana — Meal Planner
@Serializable data object PlannerDestination
@Serializable data object PlannerSetupDestination

// Tab Kulkas — Fridge Inventory
@Serializable data object FridgeDestination
@Serializable data object AddFridgeItemDestination

// Tab Profil — Profile & Settings Hub
@Serializable data object ProfileHubDestination
@Serializable data object BudgetSettingsDestination
@Serializable data object BodyBmrDestination
@Serializable data object ActivityTdeeDestination
@Serializable data object GoalTargetDestination
@Serializable data object EditAccountDestination

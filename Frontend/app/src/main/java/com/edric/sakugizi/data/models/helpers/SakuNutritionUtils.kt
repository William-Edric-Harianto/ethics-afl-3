package com.edric.sakugizi.data.models.helpers

import com.edric.sakugizi.data.models.mealplan.MealPlan
import com.edric.sakugizi.data.models.reference.Ingredient
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object SakuNutritionUtils {
    fun calculateBmr(sexLabel: String, age: Int, weightKg: Double, heightCm: Double): Int {
        if (sexLabel.isBlank() || age !in 1..120 || weightKg < 25.0 || weightKg > 350.0 || heightCm < 100.0 || heightCm > 240.0) {
            return 0
        }
        val sexOffset = if (sexLabel == "Perempuan" || sexLabel == "FEMALE") -161.0 else 5.0
        return (10.0 * weightKg + 6.25 * heightCm - 5.0 * age + sexOffset).roundToInt()
    }

    fun calculateTdee(bmr: Int, activityFactor: Double, calibration: Int = 0): Int {
        if (bmr <= 0) return 0
        return max(800, (bmr * activityFactor).roundToInt() + calibration)
    }

    fun computeMealPlanFactor(
        baseCalories: Int,
        basePrice: Double,
        dailyGoalKcal: Int,
        dailyBudget: Double,
        useBudget: Boolean
    ): Double {
        val safeGoal = if (dailyGoalKcal > 0) dailyGoalKcal.toDouble() else 1800.0
        val safeBudget = if (dailyBudget > 0.0) dailyBudget else 50000.0
        val kcalLimit = (safeGoal / 3.0) / max(1, baseCalories)
        val budgetLimit = if (useBudget) (safeBudget / 3.0) / max(1.0, basePrice) else 10.0
        val raw = max(0.15, min(kcalLimit, budgetLimit))
        return (raw * 1000.0).roundToInt() / 1000.0
    }

    fun imagePathToArtKind(imagePath: String?): String {
        val stem = imagePath
            ?.substringAfterLast('/')
            ?.substringBeforeLast('.')
            ?.lowercase()
        return when (stem) {
            "chicken", "egg", "rice", "veg", "meal", "banana" -> stem
            else -> "meal"
        }
    }

    fun unitShortLabel(unitName: String): String = when (unitName.trim().lowercase()) {
        "militer", "ml" -> "ml"
        else -> "g"
    }

    fun isUnitCompatible(ingredient: Ingredient, unitName: String): Boolean {
        return when (unitName.trim().lowercase()) {
            "militer", "ml" -> ingredient.milliliters > 0.0
            "gram", "g" -> ingredient.grams > 0.0
            else -> true
        }
    }

    fun defaultUnitShort(ingredient: Ingredient): String =
        if (ingredient.grams > 0.0) "g" else "ml"

    fun baseAmountForUnit(ingredient: Ingredient, unitName: String): Double {
        return when (unitName.trim().lowercase()) {
            "militer", "ml" -> if (ingredient.milliliters > 0.0) ingredient.milliliters else ingredient.grams.takeIf { it > 0.0 } ?: 100.0
            else -> if (ingredient.grams > 0.0) ingredient.grams else ingredient.milliliters.takeIf { it > 0.0 } ?: 100.0
        }
    }

    fun estimateIngredientPrice(ingredient: Ingredient, unitName: String, quantity: Double): Double {
        val base = baseAmountForUnit(ingredient, unitName)
        return ((ingredient.price.toDouble() * (quantity / base)) * 100.0).roundToInt() / 100.0
    }

    fun inferPlanHorizon(plan: MealPlan): String {
        val dates = plan.plannedMeals.map { it.date }.distinct()
        return when {
            plan.plannedMeals.size <= 1 -> "1 Kali Makan"
            dates.size > 1 -> "Beberapa Hari"
            else -> "1 Hari"
        }
    }

    fun sexApiToLabel(sex: String): String = when (sex.uppercase()) {
        "FEMALE" -> "Perempuan"
        "MALE" -> "Laki-laki"
        else -> ""
    }

    fun sexLabelToApi(label: String): String = when (label) {
        "Perempuan", "FEMALE" -> "FEMALE"
        else -> "MALE"
    }
}

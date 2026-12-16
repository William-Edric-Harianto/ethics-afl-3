package com.edric.sakugizi.models

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object SakuDateUtils {
    val localeId: Locale = Locale.forLanguageTag("id-ID")
    private val dateKeyRegex = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    fun todayDateKey(): String = dateKeyOffset(0)

    fun dateKeyOffset(offsetDays: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, offsetDays)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun formatShortDateFromOffset(offsetDays: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, offsetDays)
        return SimpleDateFormat("d MMM", localeId).format(cal.time)
    }

    fun formatShortDateFromKey(dateKey: String): String {
        return try {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateKey) ?: return dateKey
            SimpleDateFormat("d MMM", localeId).format(date)
        } catch (_: Exception) {
            dateKey
        }
    }

    fun parseDateKeyUtc(dateKey: String): Calendar? {
        val trimmed = dateKey.trim()
        if (!dateKeyRegex.matches(trimmed)) return null
        val parts = trimmed.split("-")
        val year = parts[0].toIntOrNull() ?: return null
        val month = parts[1].toIntOrNull() ?: return null
        val day = parts[2].toIntOrNull() ?: return null
        if (month !in 1..12 || day !in 1..31) return null
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            isLenient = false
            clear()
            set(year, month - 1, day, 0, 0, 0)
        }
        return try {
            cal.timeInMillis
            if (cal.get(Calendar.YEAR) == year &&
                cal.get(Calendar.MONTH) == month - 1 &&
                cal.get(Calendar.DAY_OF_MONTH) == day
            ) {
                cal
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun calculateAge(
        birthdayKey: String,
        reference: Calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    ): Int? {
        val birth = parseDateKeyUtc(birthdayKey) ?: return null
        val todayUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                reference.get(Calendar.YEAR),
                reference.get(Calendar.MONTH),
                reference.get(Calendar.DAY_OF_MONTH),
                0,
                0,
                0
            )
        }
        if (birth.after(todayUtc)) return null
        var age = todayUtc.get(Calendar.YEAR) - birth.get(Calendar.YEAR)
        val monthDiff = todayUtc.get(Calendar.MONTH) - birth.get(Calendar.MONTH)
        if (monthDiff < 0 || (monthDiff == 0 && todayUtc.get(Calendar.DAY_OF_MONTH) < birth.get(Calendar.DAY_OF_MONTH))) {
            age -= 1
        }
        return age
    }

    fun isValidBirthday(birthdayKey: String): Boolean {
        val age = calculateAge(birthdayKey) ?: return false
        return age in 1..120
    }

    fun formatLongDateFromKey(dateKey: String): String {
        val cal = parseDateKeyUtc(dateKey) ?: return dateKey
        return SimpleDateFormat("d MMMM yyyy", localeId).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(cal.time)
    }

    fun dateKeyFromUtcMillis(millis: Long): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date(millis))
    }

    fun utcMillisFromDateKey(dateKey: String): Long? = parseDateKeyUtc(dateKey)?.timeInMillis

    /**
     * Encodes the chosen calendar date [dateKey] (`yyyy-MM-dd`) with the current local wall-clock time
     * as a UTC ISO-8601 timestamp so backend UTC day-range queries always match [dateKey].
     */
    fun buildIsoEatenAt(dateKey: String): String {
        val timePart = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        return "${dateKey}T${timePart}.000Z"
    }

    fun extractTimeHHmm(isoDateTime: String): String {
        val tIndex = isoDateTime.indexOf('T')
        if (tIndex >= 0 && isoDateTime.length >= tIndex + 6) {
            return isoDateTime.substring(tIndex + 1, tIndex + 6).replace(':', '.')
        }
        return SimpleDateFormat("HH.mm", localeId).format(Date())
    }
}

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

    fun isUnitCompatible(ingredient: IngredientDto, unitName: String): Boolean {
        return when (unitName.trim().lowercase()) {
            "militer", "ml" -> ingredient.milliliters > 0.0
            "gram", "g" -> ingredient.grams > 0.0
            else -> true
        }
    }

    fun defaultUnitShort(ingredient: IngredientDto): String =
        if (ingredient.grams > 0.0) "g" else "ml"

    fun baseAmountForUnit(ingredient: IngredientDto, unitName: String): Double {
        return when (unitName.trim().lowercase()) {
            "militer", "ml" -> if (ingredient.milliliters > 0.0) ingredient.milliliters else ingredient.grams.takeIf { it > 0.0 } ?: 100.0
            else -> if (ingredient.grams > 0.0) ingredient.grams else ingredient.milliliters.takeIf { it > 0.0 } ?: 100.0
        }
    }

    fun estimateIngredientPrice(ingredient: IngredientDto, unitName: String, quantity: Double): Double {
        val base = baseAmountForUnit(ingredient, unitName)
        return ((ingredient.price.toDouble() * (quantity / base)) * 100.0).roundToInt() / 100.0
    }

    fun inferPlanHorizon(plan: MealPlanDto): String {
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

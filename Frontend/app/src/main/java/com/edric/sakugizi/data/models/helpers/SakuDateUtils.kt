package com.edric.sakugizi.data.models.helpers

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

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

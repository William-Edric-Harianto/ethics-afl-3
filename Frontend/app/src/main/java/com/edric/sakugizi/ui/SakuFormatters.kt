package com.edric.sakugizi.ui

import androidx.compose.ui.graphics.Color
import com.edric.sakugizi.data.models.mealhistory.MealHistoryInput
import com.edric.sakugizi.data.models.helpers.SakuDateUtils
import com.edric.sakugizi.ui.theme.SakuBrandGreen
import com.edric.sakugizi.ui.theme.SakuCaloriePeachBg
import com.edric.sakugizi.ui.theme.SakuCarbsBadgeBg
import com.edric.sakugizi.ui.theme.SakuCarbsBg
import com.edric.sakugizi.ui.theme.SakuCarbsBorder
import com.edric.sakugizi.ui.theme.SakuCarbsText
import com.edric.sakugizi.ui.theme.SakuFatBg
import com.edric.sakugizi.ui.theme.SakuMintTint
import com.edric.sakugizi.ui.theme.SakuPillNeutralBg
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuSelectedBorder
import java.text.NumberFormat
import kotlin.math.roundToInt
import kotlin.math.roundToLong

enum class MainTab(val label: String) {
    Beranda("Beranda"),
    Hitung("Hitung"),
    Rencana("Rencana"),
    Kulkas("Kulkas"),
    Profil("Profil")
}

enum class AuthMode {
    Masuk,
    Daftar
}

data class UiActivityOption(
    val name: String,
    val factor: Double,
    val desc: String,
    val iconKey: String,
    val bgColor: Color,
    val iconTint: Color
)

data class UiGoalOption(
    val name: String,
    val desc: String,
    val delta: Int,
    val deltaLabel: String,
    val iconKey: String,
    val bgColor: Color,
    val borderColor: Color,
    val badgeBgColor: Color,
    val accentTextColor: Color
)

sealed interface UiPendingAction {
    data class OpenTab(val tab: MainTab) : UiPendingAction
    data class SaveMeal(val request: MealHistoryInput) : UiPendingAction
}

object SakuFormatters {
    val activityOptions: List<UiActivityOption> = listOf(
        UiActivityOption("Sangat Jarang", 1.2, "Banyak duduk, hampir tidak olahraga", "clock", SakuPillNeutralBg, SakuSecondaryText),
        UiActivityOption("Ringan", 1.375, "Olahraga ringan 1–3 hari/minggu", "leaf", SakuMintTint, SakuBrandGreen),
        UiActivityOption("Sedang", 1.55, "Olahraga sedang 3–5 hari/minggu", "heart", SakuCarbsBg, Color(0xFF9C7322)),
        UiActivityOption("Aktif", 1.725, "Olahraga rutin 6–7 hari/minggu", "fire", SakuCaloriePeachBg, Color(0xFFB55B3C)),
        UiActivityOption("Sangat Aktif", 1.9, "Aktivitas fisik berat / latihan 2x sehari", "bolt", SakuFatBg, Color(0xFF78529E))
    )

    val goalOptions: List<UiGoalOption> = listOf(
        UiGoalOption(
            name = "Turun Berat Badan",
            desc = "Defisit kalori sehat secara bertahap",
            delta = -500,
            deltaLabel = "-500 kkal",
            iconKey = "trendDown",
            bgColor = SakuMintTint,
            borderColor = SakuSelectedBorder,
            badgeBgColor = Color(0xFFD8F0E2),
            accentTextColor = Color(0xFF2F6E4B)
        ),
        UiGoalOption(
            name = "Pertahankan Berat Badan",
            desc = "Jaga berat badan dan pola makan seimbang",
            delta = 0,
            deltaLabel = "Sesuai TDEE",
            iconKey = "balance",
            bgColor = SakuCarbsBg,
            borderColor = SakuCarbsBorder,
            badgeBgColor = SakuCarbsBadgeBg,
            accentTextColor = SakuCarbsText
        ),
        UiGoalOption(
            name = "Naik Berat Badan",
            desc = "Surplus kalori bertahap untuk menambah massa",
            delta = 300,
            deltaLabel = "+300 kkal",
            iconKey = "trendUp",
            bgColor = SakuCaloriePeachBg,
            borderColor = Color(0xFFF0A68B),
            badgeBgColor = Color(0xFFFDE0D6),
            accentTextColor = Color(0xFF9C4F33)
        )
    )

    val periodDays: Map<String, Int> = mapOf(
        "Harian" to 1,
        "Mingguan" to 7,
        "Bulanan" to 30
    )

    fun formatNumber(value: Long): String =
        NumberFormat.getNumberInstance(SakuDateUtils.localeId).format(value)

    fun formatNumber(value: Int): String = formatNumber(value.toLong())

    fun formatRupiah(value: Long): String =
        if (value < 0L) "-Rp${formatNumber(-value)}" else "Rp${formatNumber(value)}"
    fun formatRupiah(value: Int): String = formatRupiah(value.toLong())
    fun formatRupiah(value: Double): String = formatRupiah(value.roundToLong())

    fun formatDoubleClean(value: Double): String {
        val rounded = (value * 10.0).roundToInt() / 10.0
        return if (rounded == rounded.toInt().toDouble()) {
            rounded.toInt().toString()
        } else {
            rounded.toString()
        }
    }

    fun formatFloatClean(value: Float): String = formatDoubleClean(value.toDouble())
}

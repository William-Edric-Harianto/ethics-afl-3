package com.edric.sakugizi.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.edric.sakugizi.models.CalculatorResultDto
import com.edric.sakugizi.ui.theme.SakuActivePillText
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCaloriePeachBg
import com.edric.sakugizi.ui.theme.SakuCaloriePeachText
import com.edric.sakugizi.ui.theme.SakuCarbsBar
import com.edric.sakugizi.ui.theme.SakuCarbsBg
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuFatBar
import com.edric.sakugizi.ui.theme.SakuFatBg
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuPillNeutralBg
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuProteinBar
import com.edric.sakugizi.ui.theme.SakuProteinBg
import com.edric.sakugizi.ui.theme.SakuSecondaryBg
import com.edric.sakugizi.ui.theme.SakuSecondaryBorder
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuTealBg
import com.edric.sakugizi.ui.theme.SakuTealText
import com.edric.sakugizi.viewmodels.HomeTrackerViewModel

private data class MacroSlice(
    val name: String,
    val grams: Double,
    val percent: Int,
    val bg: Color,
    val bar: Color
)

/**
 * S09 — Hasil Nilai Gizi (Nutrition Result Screen).
 */
@Composable
fun NutritionResultView(
    result: CalculatorResultDto,
    artKind: String,
    amountLabel: String,
    initialSlot: String,
    availableSlots: List<String>,
    homeViewModel: HomeTrackerViewModel,
    onBack: () -> Unit,
    onSave: (slotName: String) -> Unit,
    onCalculateAgain: () -> Unit
) {
    val homeRequest by homeViewModel.requestState.collectAsStateWithLifecycle()
    val slots = remember(availableSlots) {
        if (availableSlots.isNotEmpty()) availableSlots else listOf("Sarapan", "Makan Siang", "Makan Malam", "Camilan")
    }
    var selectedSlot by remember(initialSlot, slots) {
        mutableStateOf(slots.find { it.equals(initialSlot, ignoreCase = true) } ?: slots.first())
    }

    val nutrition = result.nutrition
    val share = nutrition.macroEnergyShare
    val macros = listOf(
        MacroSlice("Karbohidrat", nutrition.carbs, share.carbsPercent, SakuCarbsBg, SakuCarbsBar),
        MacroSlice("Protein", nutrition.protein, share.proteinPercent, SakuProteinBg, SakuProteinBar),
        MacroSlice("Lemak", nutrition.fat, share.fatPercent, SakuFatBg, SakuFatBar)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 28.dp)
    ) {
        SakuSubHeader(title = "Hasil Nilai Gizi", onBack = onBack)
        Spacer(Modifier.height(12.dp))

        RequestStatus(model = homeViewModel)
        Spacer(Modifier.height(8.dp))

        SakuCard(contentPadding = PaddingValues(18.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FoodArt(kind = artKind, large = true)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = result.name,
                    fontFamily = SakuHeadingFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = SakuPrimaryText,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SakuPillNeutralBg)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = amountLabel.ifBlank { "${result.items.size} bahan" },
                            fontFamily = SakuBodyFontFamily,
                            fontSize = 12.sp,
                            color = SakuSecondaryText
                        )
                    }
                    if (nutrition.estimatedPrice > 0.0) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(SakuTealBg)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "± ${SakuFormatters.formatRupiah(nutrition.estimatedPrice)}",
                                fontFamily = SakuBodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = SakuTealText
                            )
                        }
                    }
                }

                // Peach Energy Box
                Spacer(Modifier.height(18.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SakuCaloriePeachBg)
                        .padding(vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Total energi",
                        fontFamily = SakuBodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = SakuCaloriePeachText
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = SakuFormatters.formatNumber(nutrition.calories),
                            fontFamily = SakuHeadingFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 36.sp,
                            color = SakuCaloriePeachText
                        )
                        Text(
                            text = " kkal",
                            fontFamily = SakuBodyFontFamily,
                            fontSize = 14.sp,
                            color = SakuCaloriePeachText,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                }

                // 3-column macro grid
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    macros.forEach { m ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(m.bg)
                                .padding(vertical = 14.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = m.name,
                                fontFamily = SakuBodyFontFamily,
                                fontSize = 11.sp,
                                color = Color(0xFF58665D)
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = SakuFormatters.formatDoubleClean(m.grams),
                                    fontFamily = SakuHeadingFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    color = SakuPrimaryText
                                )
                                Text(
                                    text = " g",
                                    fontFamily = SakuHeadingFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = SakuPrimaryText,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${m.percent}%",
                                fontFamily = SakuBodyFontFamily,
                                fontSize = 12.sp,
                                color = SakuSecondaryText
                            )
                        }
                    }
                }

                // Stacked 3-segment energy bar
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                ) {
                    macros.forEach { m ->
                        val fraction = (m.percent / 100f).coerceAtLeast(0.01f)
                        Box(
                            modifier = Modifier
                                .weight(fraction)
                                .fillMaxHeight()
                                .background(m.bar)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Persentase berdasarkan energi makronutrien.",
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 12.sp,
                    color = SakuSecondaryText,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Slot Grid
        Spacer(Modifier.height(22.dp))
        SakuSectionHeading(title = "Simpan ke:")
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            slots.chunked(2).forEach { rowSlots ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowSlots.forEach { slot ->
                        val active = slot == selectedSlot
                        Surface(
                            onClick = { selectedSlot = slot },
                            shape = CircleShape,
                            color = if (active) SakuSecondaryBg else SakuCardSurface,
                            border = BorderStroke(1.dp, if (active) Color(0xFF8DBD9A) else SakuSecondaryBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = slot,
                                    fontFamily = SakuBodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = if (active) SakuActivePillText else SakuSecondaryText
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        SakuPrimaryButton(
            text = "Tambahkan ke Catatan Makan",
            enabled = !homeRequest.loading,
            onClick = { onSave(selectedSlot) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(CircleShape)
                .clickable(onClick = onCalculateAgain),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Hitung Lagi",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuActivePillText
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Nilai gizi merupakan perkiraan, bukan saran medis.",
            fontFamily = SakuBodyFontFamily,
            fontSize = 12.sp,
            color = SakuSecondaryText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

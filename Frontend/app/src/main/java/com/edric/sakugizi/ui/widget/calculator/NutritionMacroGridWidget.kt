package com.edric.sakugizi.ui.widget.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.data.models.reference.NutritionSummary
import com.edric.sakugizi.ui.SakuFormatters
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCarbsBar
import com.edric.sakugizi.ui.theme.SakuCarbsBg
import com.edric.sakugizi.ui.theme.SakuFatBar
import com.edric.sakugizi.ui.theme.SakuFatBg
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuProteinBar
import com.edric.sakugizi.ui.theme.SakuProteinBg
import com.edric.sakugizi.ui.theme.SakuSecondaryText

private data class MacroSlice(
    val name: String,
    val grams: Double,
    val percent: Int,
    val bg: Color,
    val bar: Color
)

@Composable
fun NutritionMacroGridWidget(
    nutrition: NutritionSummary,
    modifier: Modifier = Modifier
) {
    val share = nutrition.macroEnergyShare
    val macros = listOf(
        MacroSlice("Karbohidrat", nutrition.carbs, share.carbsPercent, SakuCarbsBg, SakuCarbsBar),
        MacroSlice("Protein", nutrition.protein, share.proteinPercent, SakuProteinBg, SakuProteinBar),
        MacroSlice("Lemak", nutrition.fat, share.fatPercent, SakuFatBg, SakuFatBar)
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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

package com.edric.sakugizi.ui.widget.hometracker

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.data.models.mealhistory.MealHistory
import com.edric.sakugizi.data.models.helpers.SakuDateUtils
import com.edric.sakugizi.data.models.helpers.SakuNutritionUtils
import com.edric.sakugizi.ui.SakuFormatters
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCarbsBg
import com.edric.sakugizi.ui.theme.SakuDestructiveText
import com.edric.sakugizi.ui.theme.SakuFatBg
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuProteinBg
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.widget.general.SakuIcon

@Composable
fun MealHistoryEntryRow(
    entry: MealHistory,
    onDelete: () -> Unit
) {
    val mealName = entry.recipe?.name ?: entry.customMeal?.name ?: "Makanan"
    val timeLabel = SakuDateUtils.extractTimeHHmm(entry.eatenAt)
    val totalAmountLabel = remember(entry) {
        val ingredients = entry.recipe?.ingredients ?: entry.customMeal?.ingredients.orEmpty()
        val grams = ingredients.filter { SakuNutritionUtils.unitShortLabel(it.unit) == "g" }.sumOf { it.quantity }
        val ml = ingredients.filter { SakuNutritionUtils.unitShortLabel(it.unit) == "ml" }.sumOf { it.quantity }
        val parts = listOfNotNull(
            if (grams > 0.0) "${SakuFormatters.formatDoubleClean(grams)} g" else null,
            if (ml > 0.0) "${SakuFormatters.formatDoubleClean(ml)} ml" else null
        ).joinToString(" + ")
        val base = parts.ifEmpty { "1 porsi" }
        "$base · ${entry.nutrition.calories} kkal · $timeLabel"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = mealName,
                fontFamily = SakuHeadingFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = SakuPrimaryText
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = totalAmountLabel,
                fontFamily = SakuBodyFontFamily,
                fontSize = 12.sp,
                color = SakuSecondaryText
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MacroMiniPill("K ${SakuFormatters.formatDoubleClean(entry.nutrition.carbs)} g", SakuCarbsBg)
                MacroMiniPill("P ${SakuFormatters.formatDoubleClean(entry.nutrition.protein)} g", SakuProteinBg)
                MacroMiniPill("L ${SakuFormatters.formatDoubleClean(entry.nutrition.fat)} g", SakuFatBg)
            }
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .clickable(onClick = onDelete),
            contentAlignment = Alignment.Center
        ) {
            SakuIcon(name = "trash", tint = SakuDestructiveText, modifier = Modifier.size(18.dp))
        }
    }
}

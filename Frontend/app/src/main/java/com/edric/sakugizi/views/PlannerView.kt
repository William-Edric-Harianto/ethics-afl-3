package com.edric.sakugizi.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.edric.sakugizi.models.SakuDateUtils
import com.edric.sakugizi.models.SakuNutritionUtils
import com.edric.sakugizi.ui.theme.SakuActivePillText
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCaloriePeachBg
import com.edric.sakugizi.ui.theme.SakuCaloriePeachText
import com.edric.sakugizi.ui.theme.SakuCarbsBg
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuFatBg
import com.edric.sakugizi.ui.theme.SakuFoodTileBg
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuMintTint
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuProteinBg
import com.edric.sakugizi.ui.theme.SakuSageDivider
import com.edric.sakugizi.ui.theme.SakuSagePlannerBg
import com.edric.sakugizi.ui.theme.SakuSageSubText
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuTealText
import com.edric.sakugizi.ui.theme.SakuWarningBg
import com.edric.sakugizi.ui.theme.SakuWarningText
import com.edric.sakugizi.viewmodels.CalculatorViewModel
import com.edric.sakugizi.viewmodels.PlannerViewModel
import com.edric.sakugizi.viewmodels.ProfileViewModel
import kotlin.math.roundToInt

/**
 * S15 (Empty State) & S17 (Generated Plan & Actions) — Tab Rencana.
 */
@Composable
fun PlannerView(
    plannerViewModel: PlannerViewModel,
    profileViewModel: ProfileViewModel,
    calculatorViewModel: CalculatorViewModel,
    token: String,
    sessionVersion: Int,
    onOpenSetup: () -> Unit,
    onMealLogged: (deductedFridge: Boolean) -> Unit
) {
    val state by plannerViewModel.uiState.collectAsStateWithLifecycle()
    val requestState by plannerViewModel.requestState.collectAsStateWithLifecycle()
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
    val catalogState by calculatorViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(token, sessionVersion) {
        plannerViewModel.load(token, sessionVersion)
        profileViewModel.load(token, sessionVersion)
        calculatorViewModel.loadCatalog()
    }

    val activePlan = remember(state.plans, state.activeHorizon) {
        state.activePlanForHorizon(state.activeHorizon)
    }
    val datesForPlan = remember(activePlan) {
        activePlan?.plannedMeals?.map { it.date }?.distinct().orEmpty()
    }
    val effectiveSelectedDate = remember(datesForPlan, state.selectedDate) {
        if (datesForPlan.isEmpty() || state.selectedDate in datesForPlan) {
            state.selectedDate
        } else {
            datesForPlan.first()
        }
    }
    val visibleMeals = remember(activePlan, state.activeHorizon, effectiveSelectedDate) {
        val all = activePlan?.plannedMeals.orEmpty()
        if (state.activeHorizon == "1 Kali Makan") {
            all
        } else {
            all.filter { it.date == effectiveSelectedDate }
        }
    }

    val totalKcal = visibleMeals.sumOf { it.nutrition.calories }
    val totalCost = visibleMeals.sumOf { it.nutrition.estimatedPrice }
    val divisor = if (state.activeHorizon == "1 Kali Makan") 3.0 else 1.0
    val targetKcalBound = (profileState.goalKcal / divisor).roundToInt()
    val targetBudgetBound = ((if (profileState.dailyBudget > 0L) profileState.dailyBudget else 40000L) / divisor)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Rencana Makan",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SakuPrimaryText
                )
                SakuSecondaryButton(
                    text = "+ Buat Rencana",
                    onClick = onOpenSetup
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Menu terencana, hari terasa lebih ringan.",
                style = MaterialTheme.typography.bodyLarge,
                color = SakuSecondaryText
            )
        }

        item {
            RequestStatus(model = plannerViewModel)
        }

        // Horizon Pills
        item {
            SakuFilterChipRow(
                items = listOf("1 Kali Makan", "1 Hari", "Beberapa Hari"),
                selected = state.activeHorizon,
                onSelect = { plannerViewModel.setActiveHorizon(it) }
            )
        }

        // Date selector pills when non-single-meal and dates available
        if (state.activeHorizon != "1 Kali Makan" && datesForPlan.isNotEmpty()) {
            item {
                SakuFilterChipRow(
                    items = datesForPlan,
                    selected = effectiveSelectedDate,
                    onSelect = { plannerViewModel.setSelectedDate(it) },
                    labelMapper = { SakuDateUtils.formatShortDateFromKey(it) }
                )
            }
        }

        state.notice?.takeIf { it.isNotBlank() }?.let { msg ->
            item { SakuNoticeBanner(message = msg) }
        }

        // 2-Column Summary Strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(SakuSagePlannerBg)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Total Kalori Rencana",
                        fontFamily = SakuBodyFontFamily,
                        fontSize = 12.sp,
                        color = SakuSageSubText
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = SakuFormatters.formatNumber(totalKcal),
                            fontFamily = SakuHeadingFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = SakuPrimaryText
                        )
                        Text(
                            text = " / ${SakuFormatters.formatNumber(targetKcalBound)} kkal",
                            fontFamily = SakuBodyFontFamily,
                            fontSize = 11.sp,
                            color = SakuSageSubText,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .width(1.dp)
                        .height(48.dp)
                        .background(SakuSageDivider)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Estimasi Biaya",
                        fontFamily = SakuBodyFontFamily,
                        fontSize = 12.sp,
                        color = SakuSageSubText
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = SakuFormatters.formatRupiah(totalCost),
                        fontFamily = SakuHeadingFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = SakuPrimaryText
                    )
                    Text(
                        text = "/ ${SakuFormatters.formatRupiah(targetBudgetBound)}",
                        fontFamily = SakuBodyFontFamily,
                        fontSize = 11.sp,
                        color = SakuSageSubText
                    )
                }
            }
        }

        if (visibleMeals.isEmpty() && !requestState.loading) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IntroArt(slide = 2)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Mau makan apa nanti?",
                        style = MaterialTheme.typography.titleLarge,
                        color = SakuPrimaryText
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Belum ada rencana untuk pilihan ini.\nYuk, susun menu yang pas buatmu.",
                        fontFamily = SakuBodyFontFamily,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = SakuSecondaryText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(18.dp))
                    SakuPrimaryButton(
                        text = "Buat Rencana Baru",
                        onClick = onOpenSetup
                    )
                }
            }
        } else if (activePlan != null) {
            item {
                SakuSwitchRow(
                    label = "Kurangi stok saat dicatat dimakan",
                    checked = state.deductStock,
                    onCheckedChange = { plannerViewModel.setDeductStock(it) }
                )
            }

            items(visibleMeals, key = { it.id }) { meal ->
                val artKind = SakuNutritionUtils.imagePathToArtKind(meal.recipe.imagePath)
                val missing = meal.missingIngredients
                val ingredientsText = meal.recipe.ingredients.joinToString(" · ") { line ->
                    val shortUnit = SakuNutritionUtils.unitShortLabel(line.unit)
                    "${line.ingredient.name} ${SakuFormatters.formatDoubleClean(line.quantity)} $shortUnit"
                }

                SakuCard(contentPadding = PaddingValues(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(SakuCaloriePeachBg)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = meal.mealSlot.name,
                                fontFamily = SakuBodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = SakuCaloriePeachText
                            )
                        }
                        Text(
                            text = SakuFormatters.formatRupiah(meal.nutrition.estimatedPrice),
                            fontFamily = SakuHeadingFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = SakuTealText
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(SakuFoodTileBg)
                                .padding(2.dp)
                        ) {
                            FoodArt(kind = artKind)
                        }
                        Text(
                            text = meal.recipe.name,
                            fontFamily = SakuHeadingFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = SakuPrimaryText,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PlanBadge("${meal.nutrition.calories} kkal", SakuCaloriePeachBg)
                        PlanBadge("P ${SakuFormatters.formatDoubleClean(meal.nutrition.protein)} g", SakuProteinBg)
                        PlanBadge("K ${SakuFormatters.formatDoubleClean(meal.nutrition.carbs)} g", SakuCarbsBg)
                        PlanBadge("L ${SakuFormatters.formatDoubleClean(meal.nutrition.fat)} g", SakuFatBg)
                    }

                    if (ingredientsText.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = ingredientsText,
                            fontFamily = SakuBodyFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = SakuSecondaryText
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (missing.isEmpty()) SakuMintTint else SakuWarningBg)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (missing.isEmpty()) {
                                "✓ Bahan di Kulkas"
                            } else {
                                "Perlu beli ${missing.size} bahan / tambah stok"
                            },
                            fontFamily = SakuBodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = if (missing.isEmpty()) SakuActivePillText else SakuWarningText
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SakuSecondaryButton(
                            text = "Tukar Menu",
                            enabled = !meal.isEaten && !requestState.loading,
                            containerColor = SakuCardSurface,
                            onClick = {
                                plannerViewModel.swapPlannedMeal(
                                    token = token,
                                    planId = activePlan.id,
                                    meal = meal,
                                    allRecipes = catalogState.recipes,
                                    dailyGoalKcal = profileState.goalKcal,
                                    dailyBudget = profileState.dailyBudget.toDouble()
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                        SakuPrimaryButton(
                            text = if (meal.isEaten) "Sudah Dicatat" else "Catat Dimakan",
                            enabled = !meal.isEaten && !requestState.loading,
                            onClick = {
                                plannerViewModel.eatPlannedMeal(
                                    token = token,
                                    planId = activePlan.id,
                                    meal = meal,
                                    deductFridge = state.deductStock
                                ) {
                                    onMealLogged(state.deductStock)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Estimasi bahan mentah, tanpa bumbu dan minyak tambahan.",
                fontFamily = SakuBodyFontFamily,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = SakuSecondaryText,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun PlanBadge(text: String, bg: Color) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            fontFamily = SakuBodyFontFamily,
            fontSize = 11.sp,
            color = Color(0xFF53665A)
        )
    }
}

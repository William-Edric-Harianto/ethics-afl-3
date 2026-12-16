package com.edric.sakugizi.ui.screen.rencana

import com.edric.sakugizi.ui.SakuFormatters
import com.edric.sakugizi.ui.widget.general.*

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.edric.sakugizi.ui.theme.SakuActivePillText
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCardBorder
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuMintTint
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuSagePlannerBg
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.viewmodels.CalculatorViewModel
import com.edric.sakugizi.viewmodels.FridgeViewModel
import com.edric.sakugizi.viewmodels.PlannerViewModel
import com.edric.sakugizi.viewmodels.ProfileViewModel

/**
 * S16 — Rencana Makan: Plan Setup Wizard (Atur Rencana Makan).
 */
@Composable
fun PlannerSetupScreen(
    plannerViewModel: PlannerViewModel,
    profileViewModel: ProfileViewModel,
    fridgeViewModel: FridgeViewModel,
    calculatorViewModel: CalculatorViewModel,
    token: String,
    sessionVersion: Int,
    onBack: () -> Unit,
    onOpenTarget: () -> Unit,
    onOpenBudget: () -> Unit,
    onGenerated: () -> Unit
) {
    val plannerState by plannerViewModel.uiState.collectAsStateWithLifecycle()
    val requestState by plannerViewModel.requestState.collectAsStateWithLifecycle()
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
    val fridgeState by fridgeViewModel.uiState.collectAsStateWithLifecycle()
    val catalogState by calculatorViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(token, sessionVersion) {
        plannerViewModel.clearError()
        profileViewModel.load(token, sessionVersion)
        fridgeViewModel.load(token, sessionVersion)
        calculatorViewModel.loadCatalog()
    }

    var horizon by remember(plannerState.activeHorizon) { mutableStateOf(plannerState.activeHorizon) }
    var days by remember { mutableIntStateOf(3) }
    var singleSlot by remember { mutableStateOf("Makan Siang") }
    var useBudget by remember { mutableStateOf(true) }
    var prioritizeFridge by remember { mutableStateOf(true) }

    val bmr = profileState.bmr
    val tdee = profileState.tdee

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 28.dp)
    ) {
        SakuBackLink(onClick = onBack)
        Spacer(Modifier.height(6.dp))
        SakuPageTitle(
            title = "Atur Rencana Makan",
            description = "Pilih kebutuhanmu, Saku bantu menyusunnya."
        )
        Spacer(Modifier.height(12.dp))
        RequestStatus(model = plannerViewModel)

        Spacer(Modifier.height(16.dp))
        SakuSectionHeading(title = "1. Mau rencana berapa lama?")
        Spacer(Modifier.height(10.dp))

        val horizonOptions = listOf(
            "1 Kali Makan" to "1 Kali Makan",
            "1 Hari" to "1 Hari Ke Depan",
            "Beberapa Hari" to "Beberapa Hari"
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            horizonOptions.forEach { (key, label) ->
                val selected = horizon == key
                Surface(
                    onClick = { horizon = key },
                    shape = RoundedCornerShape(20.dp),
                    color = if (selected) SakuMintTint else SakuCardSurface,
                    border = BorderStroke(1.dp, if (selected) Color(0xFF8FBD9B) else SakuCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = label,
                            fontFamily = SakuHeadingFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = if (selected) SakuActivePillText else SakuPrimaryText
                        )
                        if (selected) {
                            Text(
                                text = "✓",
                                fontFamily = SakuHeadingFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = SakuActivePillText
                            )
                        }
                    }
                }
            }
        }

        if (horizon == "1 Kali Makan") {
            Spacer(Modifier.height(14.dp))
            SakuFilterChipRow(
                items = listOf("Sarapan", "Makan Siang", "Makan Malam"),
                selected = singleSlot,
                onSelect = { singleSlot = it }
            )
        }

        if (horizon == "Beberapa Hari") {
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SakuSagePlannerBg)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SakuSecondaryButton(
                    text = "−",
                    enabled = days > 2,
                    onClick = { days = (days - 1).coerceAtLeast(2) },
                    modifier = Modifier.widthIn(min = 48.dp)
                )
                Text(
                    text = "$days hari",
                    fontFamily = SakuHeadingFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = SakuPrimaryText
                )
                SakuSecondaryButton(
                    text = "+",
                    enabled = days < 7,
                    onClick = { days = (days + 1).coerceAtMost(7) },
                    modifier = Modifier.widthIn(min = 48.dp)
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        SakuSectionHeading(title = "2. Biar lebih sesuai denganmu")
        Spacer(Modifier.height(10.dp))

        SakuCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
            Column(modifier = Modifier.padding(vertical = 14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Target Kalori",
                        fontFamily = SakuHeadingFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = SakuPrimaryText
                    )
                    Text(
                        text = "Ubah",
                        fontFamily = SakuBodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = SakuActivePillText,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenTarget)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
                val targetSummary = buildString {
                    append("${SakuFormatters.formatNumber(profileState.goalKcal)} kkal/hari")
                    if (!profileState.targetGoal.isNullOrBlank()) {
                        append(" · ${profileState.targetGoal}")
                    }
                }
                Text(
                    text = targetSummary,
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 14.sp,
                    color = SakuSecondaryText
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (tdee > 0) {
                        "Terhubung dengan BMR ${SakuFormatters.formatNumber(bmr)} & TDEE ${SakuFormatters.formatNumber(tdee)} kkal."
                    } else {
                        "Lengkapi BMR & TDEE di Profil agar rekomendasi target lebih akurat."
                    },
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = SakuSecondaryText
                )
            }

            HorizontalDivider(color = SakuCardBorder)

            Column(modifier = Modifier.padding(vertical = 14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Anggaran Makan",
                        fontFamily = SakuHeadingFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = SakuPrimaryText
                    )
                    Text(
                        text = "Ubah",
                        fontFamily = SakuBodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = SakuActivePillText,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenBudget)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
                Text(
                    text = if (profileState.dailyBudget > 0L) {
                        "Maks. ${SakuFormatters.formatRupiah(profileState.dailyBudget)}/hari"
                    } else {
                        "Belum diatur · Acuan Rp50.000/hari"
                    },
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 14.sp,
                    color = SakuSecondaryText
                )
                Spacer(Modifier.height(6.dp))
                SakuSwitchRow(
                    label = "Sesuaikan dengan anggaran",
                    checked = useBudget,
                    onCheckedChange = { useBudget = it }
                )
            }

            HorizontalDivider(color = SakuCardBorder)

            Column(modifier = Modifier.padding(vertical = 14.dp)) {
                Text(
                    text = "Prioritas Isi Kulkas",
                    fontFamily = SakuHeadingFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = SakuPrimaryText
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (fridgeState.totalItems > 0) {
                        "${fridgeState.totalItems} bahan tersedia"
                    } else {
                        "Belum ada bahan · Tetap bisa buat rencana"
                    },
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 14.sp,
                    color = SakuSecondaryText
                )
                Spacer(Modifier.height(6.dp))
                SakuSwitchRow(
                    label = "Utamakan bahan di kulkas",
                    checked = prioritizeFridge,
                    onCheckedChange = { prioritizeFridge = it }
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = "Porsi disesuaikan dari target energi dan batas biaya. Bila anggaran terbatas, energi rencana mungkin belum memenuhi target.",
            fontFamily = SakuBodyFontFamily,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = SakuSecondaryText
        )

        Spacer(Modifier.height(16.dp))
        val singleMealReady = horizon != "1 Kali Makan" || catalogState.mealSlots.isNotEmpty()
        SakuPrimaryButton(
            text = "Susun Rencana Makan ✨",
            enabled = !requestState.loading && singleMealReady,
            onClick = {
                val slotId = if (horizon == "1 Kali Makan") {
                    calculatorViewModel.findMealSlotId(singleSlot)
                } else {
                    null
                }
                plannerViewModel.generatePlan(
                    token = token,
                    horizonLabel = horizon,
                    days = days,
                    mealSlotId = slotId,
                    useBudget = useBudget,
                    prioritizeFridge = prioritizeFridge,
                    dailyGoalKcal = profileState.manualGoalKcal
                ) {
                    onGenerated()
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

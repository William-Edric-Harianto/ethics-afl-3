package com.edric.sakugizi.ui.screen.profil

import com.edric.sakugizi.ui.SakuFormatters
import com.edric.sakugizi.ui.widget.general.*

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuBrandGreen
import com.edric.sakugizi.ui.theme.SakuCardBorder
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuWarningBg
import com.edric.sakugizi.ui.theme.SakuWarningText
import com.edric.sakugizi.viewmodels.ProfileViewModel
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * S26 — Profil: Target Gizi (Calorie & Macro Goal).
 */
@Composable
fun GoalTargetScreen(
    profileViewModel: ProfileViewModel,
    token: String,
    sessionVersion: Int,
    onBack: () -> Unit,
    onOpenBody: () -> Unit
) {
    val state by profileViewModel.uiState.collectAsStateWithLifecycle()
    val requestState by profileViewModel.requestState.collectAsStateWithLifecycle()

    LaunchedEffect(token, sessionVersion) {
        profileViewModel.clearError()
        profileViewModel.clearNotice()
        profileViewModel.load(token, sessionVersion)
    }

    var selectedGoal by remember(state.targetGoal) {
        mutableStateOf(state.targetGoal ?: "Pertahankan Berat Badan")
    }
    var goalKcalText by remember(state.goalKcal) { mutableStateOf(state.goalKcal.toString()) }

    val tdee = state.tdee
    val parsedGoal = goalKcalText.toIntOrNull() ?: 0
    val safePreviewGoal = if (parsedGoal > 0) parsedGoal else 1800
    val carbsG = ((safePreviewGoal * 0.50) / 4.0).roundToInt()
    val proteinG = ((safePreviewGoal * 0.25) / 4.0).roundToInt()
    val fatG = ((safePreviewGoal * 0.25) / 9.0).roundToInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .padding(bottom = 28.dp)
    ) {
        SakuSubHeader(title = "Target Gizi", onBack = onBack)

        Spacer(Modifier.height(10.dp))
        RequestStatus(model = profileViewModel)

        state.notice?.takeIf { it.isNotBlank() }?.let { msg ->
            Spacer(Modifier.height(10.dp))
            SakuNoticeBanner(message = msg)
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = "Pilih tujuan utamamu agar SakuGizi bisa menyesuaikan rekomendasi kalori dan rencana makan.",
            fontFamily = SakuBodyFontFamily,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            color = SakuSecondaryText
        )

        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SakuFormatters.goalOptions.forEach { opt ->
                val isSelected = selectedGoal == opt.name
                val suggested = if (tdee > 0) max(1200, tdee + opt.delta) else 0
                Surface(
                    onClick = {
                        selectedGoal = opt.name
                        if (suggested > 0) goalKcalText = suggested.toString()
                    },
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) opt.bgColor else SakuCardSurface,
                    border = BorderStroke(1.dp, if (isSelected) opt.borderColor else SakuCardBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(opt.badgeBgColor),
                            contentAlignment = Alignment.Center
                        ) {
                            SakuIcon(name = opt.iconKey, tint = opt.accentTextColor, modifier = Modifier.size(22.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = opt.name,
                                    fontFamily = SakuHeadingFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = SakuPrimaryText
                                )
                                if (isSelected) {
                                    SakuIcon(name = "check", tint = SakuBrandGreen, modifier = Modifier.size(18.dp))
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = opt.desc,
                                fontFamily = SakuBodyFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = SakuSecondaryText
                            )
                            Spacer(Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(opt.badgeBgColor)
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = if (suggested > 0) {
                                        "Target: ± ${SakuFormatters.formatNumber(suggested)} kkal/hari (${opt.deltaLabel})"
                                    } else {
                                        "Penyesuaian: ${opt.deltaLabel} dari TDEE"
                                    },
                                    fontFamily = SakuBodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = opt.accentTextColor
                                )
                            }
                        }
                    }
                }
            }
        }

        if (tdee == 0) {
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SakuWarningBg)
                    .clickable(onClick = onOpenBody)
                    .padding(14.dp)
            ) {
                Text(
                    text = buildAnnotatedString {
                        append("TDEE belum diisi. Kamu bisa atur kalori secara manual di bawah, atau ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline)) {
                            append("isi BMR & TDEE dulu")
                        }
                        append(".")
                    },
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 19.sp,
                    color = SakuWarningText
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        SakuCard(contentPadding = PaddingValues(20.dp)) {
            Text(
                text = "Target Kalori Harian (kkal / hari)",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuPrimaryText
            )
            Spacer(Modifier.height(8.dp))
            SakuTextField(
                value = goalKcalText,
                onValueChange = { input -> goalKcalText = input.filter { it.isDigit() } },
                placeholder = "1800",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(Modifier.height(14.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF5F7F2))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Rasio Makro: Seimbang",
                    fontFamily = SakuBodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Color(0xFF355E43)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Karbo 50% ($carbsG g) • Protein 25% ($proteinG g) • Lemak 25% ($fatG g)",
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = Color(0xFF546758)
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        SakuPrimaryButton(
            text = "Simpan Target",
            enabled = parsedGoal in 800..10000 && !requestState.loading,
            onClick = {
                profileViewModel.saveGoalTarget(token, selectedGoal, parsedGoal)
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

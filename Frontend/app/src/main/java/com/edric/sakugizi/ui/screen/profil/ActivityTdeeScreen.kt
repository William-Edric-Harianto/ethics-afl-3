package com.edric.sakugizi.ui.screen.profil

import com.edric.sakugizi.ui.SakuFormatters
import com.edric.sakugizi.ui.widget.general.*

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import com.edric.sakugizi.data.models.helpers.SakuNutritionUtils
import com.edric.sakugizi.ui.theme.SakuActivePillText
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuBrandGreen
import com.edric.sakugizi.ui.theme.SakuCaloriePeachBg
import com.edric.sakugizi.ui.theme.SakuCaloriePeachBorder
import com.edric.sakugizi.ui.theme.SakuCaloriePeachDarkText
import com.edric.sakugizi.ui.theme.SakuCaloriePeachText
import com.edric.sakugizi.ui.theme.SakuCardBorder
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuMintTint
import com.edric.sakugizi.ui.theme.SakuPrimaryGreen
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.viewmodels.ProfileViewModel
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * S25 — Profil: Aktivitas & TDEE.
 */
@Composable
fun ActivityTdeeScreen(
    profileViewModel: ProfileViewModel,
    token: String,
    sessionVersion: Int,
    onBack: () -> Unit,
    onOpenBody: () -> Unit,
    onNextTarget: () -> Unit
) {
    val state by profileViewModel.uiState.collectAsStateWithLifecycle()
    val requestState by profileViewModel.requestState.collectAsStateWithLifecycle()
    val latest = state.user?.latestCalibration

    LaunchedEffect(token, sessionVersion) {
        profileViewModel.clearError()
        profileViewModel.clearNotice()
        profileViewModel.load(token, sessionVersion)
    }

    var activityFactor by remember(latest?.id, latest?.activityLevel) {
        mutableDoubleStateOf(latest?.activityLevel ?: 1.55)
    }
    var calibration by remember(latest?.id, latest?.tdeeActual, latest?.tdeeEstimate) {
        mutableIntStateOf(state.tdeeCalibrationOffset.coerceIn(-300, 300))
    }

    val bmr = state.bmr
    val liveTdee = SakuNutritionUtils.calculateTdee(bmr, activityFactor, calibration)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .padding(bottom = 28.dp)
    ) {
        SakuSubHeader(title = "Aktivitas & TDEE", onBack = onBack)

        Spacer(Modifier.height(10.dp))
        RequestStatus(model = profileViewModel)

        state.notice?.takeIf { it.isNotBlank() }?.let { msg ->
            Spacer(Modifier.height(10.dp))
            SakuNoticeBanner(message = msg)
        }

        // Warm Peach TDEE Card
        Spacer(Modifier.height(14.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(SakuCaloriePeachBg)
                .border(1.dp, SakuCaloriePeachBorder, RoundedCornerShape(22.dp))
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SakuIcon(name = "fire", tint = SakuCaloriePeachText, modifier = Modifier.size(18.dp))
                Text(
                    text = "Total Kebutuhan Energi Harian (TDEE)",
                    fontFamily = SakuBodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = SakuCaloriePeachText
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = if (liveTdee > 0) SakuFormatters.formatNumber(liveTdee) else "—",
                    fontFamily = SakuHeadingFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                    color = SakuCaloriePeachDarkText
                )
                Text(
                    text = " kkal / hari",
                    fontFamily = SakuBodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = SakuCaloriePeachDarkText,
                    modifier = Modifier.padding(bottom = 5.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (bmr > 0) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SakuCardSurface)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "Berdasarkan BMR ${SakuFormatters.formatNumber(bmr)} kkal",
                            fontFamily = SakuBodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = Color(0xFF8C523B)
                        )
                    }
                    if (calibration != 0) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFFFFE2D7))
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "Kalibrasi ${if (calibration > 0) "+$calibration" else calibration} kkal",
                                fontFamily = SakuBodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = Color(0xFF8C4328)
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SakuCardSurface)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "Isi data BMR dulu agar hasil lebih akurat",
                            fontFamily = SakuBodyFontFamily,
                            fontSize = 11.sp,
                            color = Color(0xFF8C523B)
                        )
                    }
                }
            }
        }

        if (bmr == 0) {
            Spacer(Modifier.height(14.dp))
            SakuSecondaryButton(
                text = "Isi Data BMR Sekarang",
                onClick = onOpenBody,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(20.dp))
        SakuSectionHeading(title = "1. Pilih Tingkat Aktivitas")
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SakuFormatters.activityOptions.forEach { opt ->
                val selected = abs(opt.factor - activityFactor) < 0.01
                Surface(
                    onClick = { activityFactor = opt.factor },
                    shape = RoundedCornerShape(20.dp),
                    color = if (selected) SakuMintTint else SakuCardSurface,
                    border = BorderStroke(1.dp, if (selected) SakuPrimaryGreen else SakuCardBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 76.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(opt.bgColor),
                            contentAlignment = Alignment.Center
                        ) {
                            SakuIcon(name = opt.iconKey, tint = opt.iconTint, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = opt.name,
                                fontFamily = SakuHeadingFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = SakuPrimaryText
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = opt.desc,
                                fontFamily = SakuBodyFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = SakuSecondaryText
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(if (selected) SakuPrimaryGreen else SakuCardSurface)
                                .border(2.dp, if (selected) SakuBrandGreen else Color(0xFFD2D7CF), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        SakuCard(contentPadding = PaddingValues(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Kalibrasi Manual (Opsional)",
                    fontFamily = SakuHeadingFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = SakuPrimaryText
                )
                Text(
                    text = "Reset",
                    fontFamily = SakuBodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = if (calibration != 0) SakuActivePillText else Color(0xFFA6AFA8),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(enabled = calibration != 0) { calibration = 0 }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Sesuaikan jika metabolisme atau rutinitasmu terasa berbeda.",
                fontFamily = SakuBodyFontFamily,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = SakuSecondaryText
            )

            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SakuSecondaryButton(
                    text = "−",
                    enabled = calibration > -300,
                    onClick = { calibration = (calibration - 50).coerceAtLeast(-300) },
                    modifier = Modifier.widthIn(min = 48.dp)
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SakuCaloriePeachBg)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "${if (calibration > 0) "+$calibration" else calibration} kkal",
                        fontFamily = SakuHeadingFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = SakuCaloriePeachText
                    )
                }
                SakuSecondaryButton(
                    text = "+",
                    enabled = calibration < 300,
                    onClick = { calibration = (calibration + 50).coerceAtMost(300) },
                    modifier = Modifier.widthIn(min = 48.dp)
                )
            }

            Spacer(Modifier.height(12.dp))
            Slider(
                value = calibration.toFloat(),
                onValueChange = { raw ->
                    calibration = ((raw / 50f).roundToInt() * 50).coerceIn(-300, 300)
                },
                valueRange = -300f..300f,
                steps = 11,
                colors = SliderDefaults.colors(
                    thumbColor = SakuPrimaryGreen,
                    activeTrackColor = SakuPrimaryGreen,
                    inactiveTrackColor = Color(0xFFDCE4D9)
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("-300 kkal", fontFamily = SakuBodyFontFamily, fontSize = 11.sp, color = SakuSecondaryText)
                Text("0", fontFamily = SakuBodyFontFamily, fontSize = 11.sp, color = SakuSecondaryText)
                Text("+300 kkal", fontFamily = SakuBodyFontFamily, fontSize = 11.sp, color = SakuSecondaryText)
            }
        }

        Spacer(Modifier.height(20.dp))
        SakuPrimaryButton(
            text = "Simpan TDEE",
            enabled = bmr > 0 && !requestState.loading,
            onClick = {
                profileViewModel.saveActivityTdee(token, activityFactor, calibration)
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(CircleShape)
                .clickable(onClick = onNextTarget),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Lanjut pilih Target →",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuActivePillText
            )
        }
    }
}

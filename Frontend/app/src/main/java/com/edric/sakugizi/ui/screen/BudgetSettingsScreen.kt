package com.edric.sakugizi.ui.screen

import com.edric.sakugizi.ui.SakuFormatters
import com.edric.sakugizi.ui.widget.general.*

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuBrandGreen
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuDestructiveText
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuPrimaryGreen
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuTealBg
import com.edric.sakugizi.ui.theme.SakuTealSubText
import com.edric.sakugizi.ui.theme.SakuTealText
import com.edric.sakugizi.ui.theme.SakuTealTrack
import com.edric.sakugizi.viewmodels.ProfileViewModel
import kotlin.math.roundToLong

/**
 * S23 — Profil: Anggaran Makan (Budget & Spending Tracker) + Delete Budget Sheet.
 */
@Composable
fun BudgetSettingsScreen(
    profileViewModel: ProfileViewModel,
    token: String,
    sessionVersion: Int,
    onBack: () -> Unit
) {
    val state by profileViewModel.uiState.collectAsStateWithLifecycle()
    val requestState by profileViewModel.requestState.collectAsStateWithLifecycle()

    var period by remember(state.budgetPeriod) { mutableStateOf(state.budgetPeriod) }
    val initialDays = SakuFormatters.periodDays[state.budgetPeriod] ?: 1
    var nominalText by remember(state.user?.budget, state.budgetPeriod) {
        val v = state.dailyBudget * initialDays
        mutableStateOf(if (v > 0L) v.toString() else "")
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(token, sessionVersion) {
        profileViewModel.clearError()
        profileViewModel.clearNotice()
        profileViewModel.load(token, sessionVersion)
        profileViewModel.loadPeriodSpending(token, period)
    }

    val days = SakuFormatters.periodDays[period] ?: 1
    val nominalVal = nominalText.toLongOrNull() ?: 0L
    val dailyBudget = if (days > 0) nominalVal.toDouble() / days else 0.0
    val periodSpent = state.periodSpent
    val spentRatio = if (nominalVal > 0L) {
        (periodSpent.toFloat() / nominalVal.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .padding(bottom = 28.dp)
    ) {
        SakuSubHeader(title = "Anggaran Makan", onBack = onBack)

        Spacer(Modifier.height(10.dp))
        RequestStatus(model = profileViewModel)

        state.notice?.takeIf { it.isNotBlank() }?.let { msg ->
            Spacer(Modifier.height(10.dp))
            SakuNoticeBanner(message = msg)
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = "Beri ruang untuk makan enak, tanpa bikin kantong sesak.",
            fontFamily = SakuBodyFontFamily,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            color = SakuSecondaryText
        )

        Spacer(Modifier.height(16.dp))
        SakuFilterChipRow(
            items = listOf("Harian", "Mingguan", "Bulanan"),
            selected = period,
            onSelect = { nextPeriod ->
                val nextDays = SakuFormatters.periodDays[nextPeriod] ?: 1
                val scaled = (dailyBudget * nextDays).roundToLong()
                nominalText = if (scaled > 0L) scaled.toString() else ""
                period = nextPeriod
                profileViewModel.loadPeriodSpending(token, nextPeriod)
            }
        )

        Spacer(Modifier.height(18.dp))
        SakuCard(contentPadding = PaddingValues(20.dp)) {
            Text(
                text = "Nominal Anggaran (Rupiah)",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuPrimaryText
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFFAFCF7))
                    .border(1.dp, Color(0xFFDCE6D8), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Rp",
                    fontFamily = SakuHeadingFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color(0xFF57735C)
                )
                BasicTextField(
                    value = nominalText,
                    onValueChange = { input -> nominalText = input.filter { it.isDigit() } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = TextStyle(
                        fontFamily = SakuHeadingFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 28.sp,
                        color = SakuPrimaryText
                    ),
                    cursorBrush = SolidColor(SakuBrandGreen),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(25000L, 40000L, 50000L).forEach { base ->
                    val amount = base * days
                    SakuSecondaryButton(
                        text = SakuFormatters.formatRupiah(amount),
                        onClick = { nominalText = amount.toString() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "Setara dengan ± ${SakuFormatters.formatRupiah(dailyBudget)}/hari, " +
                    "${SakuFormatters.formatRupiah(dailyBudget * 7)}/minggu atau " +
                    "${SakuFormatters.formatRupiah(dailyBudget * 30)}/bulan. Acuan 1 bulan = 30 hari.",
                fontFamily = SakuBodyFontFamily,
                fontSize = 12.sp,
                lineHeight = 19.sp,
                color = SakuSecondaryText
            )

            Spacer(Modifier.height(16.dp))
            SakuPrimaryButton(
                text = "Simpan Anggaran",
                enabled = nominalVal in 1L..99_999_999L && !requestState.loading,
                onClick = {
                    val roundedDaily = dailyBudget.roundToLong()
                    profileViewModel.saveBudget(token, roundedDaily, period)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Pemakaian Anggaran Progress Card
        Spacer(Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SakuTealBg)
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Pemakaian anggaran",
                    fontFamily = SakuHeadingFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = SakuTealText
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SakuCardSurface)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (nominalVal > 0L && periodSpent > nominalVal) "Lewat anggaran" else "Aman & Hemat",
                        fontFamily = SakuBodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = SakuTealText
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = buildAnnotatedString {
                    append("Terpakai ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(SakuFormatters.formatRupiah(periodSpent))
                    }
                    append(" dari ${SakuFormatters.formatRupiah(nominalVal)}")
                },
                fontFamily = SakuBodyFontFamily,
                fontSize = 14.sp,
                color = SakuTealSubText
            )
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(SakuTealTrack)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(spentRatio)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(SakuPrimaryGreen)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = (if (period == "Harian") "Hari ini" else "$days hari terakhir, termasuk hari ini") +
                    ". Dihitung otomatis dari estimasi harga catatan makanmu.",
                fontFamily = SakuBodyFontFamily,
                fontSize = 12.sp,
                color = SakuTealSubText
            )
        }

        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(CircleShape)
                .clickable(enabled = !requestState.loading) { showDeleteConfirm = true },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Hapus Anggaran",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuDestructiveText
            )
        }
    }

    if (showDeleteConfirm) {
        SakuConfirmBottomSheet(
            title = "Hapus anggaran?",
            message = "Anggaran harianmu akan direset ke Rp0. Catatan makanmu tetap aman tersimpan.",
            confirmLabel = "Ya, Hapus Data",
            cancelLabel = "Batal",
            onConfirm = {
                showDeleteConfirm = false
                profileViewModel.deleteBudget(token) {
                    nominalText = ""
                    period = "Harian"
                }
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

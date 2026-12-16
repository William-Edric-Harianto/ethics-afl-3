package com.edric.sakugizi.views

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.edric.sakugizi.models.SakuDateUtils
import com.edric.sakugizi.models.SakuNutritionUtils
import com.edric.sakugizi.ui.theme.SakuActivePillText
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCanvasBg
import com.edric.sakugizi.ui.theme.SakuDestructiveText
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuSageCardBg
import com.edric.sakugizi.ui.theme.SakuSageSubText
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuWarningBg
import com.edric.sakugizi.ui.theme.SakuWarningText
import com.edric.sakugizi.viewmodels.ProfileViewModel

/**
 * S24 — Profil: Data Tubuh & BMR + Delete Body Data Sheet.
 */
@Composable
fun BodyBmrView(
    profileViewModel: ProfileViewModel,
    token: String,
    sessionVersion: Int,
    onBack: () -> Unit,
    onNextActivity: () -> Unit
) {
    val state by profileViewModel.uiState.collectAsStateWithLifecycle()
    val requestState by profileViewModel.requestState.collectAsStateWithLifecycle()
    val user = state.user
    val calibration = user?.latestCalibration

    LaunchedEffect(token, sessionVersion) {
        profileViewModel.clearError()
        profileViewModel.clearNotice()
        profileViewModel.load(token, sessionVersion)
    }

    var sex by remember(user?.id, user?.sex) {
        mutableStateOf(user?.sex?.let { SakuNutritionUtils.sexApiToLabel(it) } ?: "")
    }
    var birthday by remember(user?.id, user?.birthday) {
        mutableStateOf(user?.birthday ?: "")
    }
    var weightText by remember(calibration?.id, calibration?.weight) {
        mutableStateOf(calibration?.weight?.takeIf { it > 0.0 }?.let { SakuFormatters.formatDoubleClean(it) } ?: "")
    }
    var heightText by remember(calibration?.id, calibration?.height) {
        mutableStateOf(calibration?.height?.takeIf { it > 0.0 }?.let { SakuFormatters.formatDoubleClean(it) } ?: "")
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val ageVal = SakuDateUtils.calculateAge(birthday) ?: 0
    val weightVal = weightText.toDoubleOrNull() ?: 0.0
    val heightVal = heightText.toDoubleOrNull() ?: 0.0
    val liveBmr = SakuNutritionUtils.calculateBmr(sex, ageVal, weightVal, heightVal)

    val anyFilled = sex.isNotEmpty() || birthday.isNotEmpty() || weightText.isNotEmpty() || heightText.isNotEmpty()
    val warning = when {
        !anyFilled || liveBmr > 0 -> ""
        sex.isBlank() -> "Pilih jenis kelamin terlebih dahulu, ya."
        !SakuDateUtils.isValidBirthday(birthday) -> "Pilih tanggal lahir yang valid (usia 1–120 tahun)."
        weightVal < 25.0 || weightVal > 350.0 -> "Berat badan perlu di antara 25–350 kg."
        heightVal < 100.0 || heightVal > 240.0 -> "Tinggi badan perlu di antara 100–240 cm."
        else -> ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .padding(bottom = 28.dp)
    ) {
        SakuSubHeader(
            title = "Data Tubuh & BMR",
            onBack = onBack,
            trailing = {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(enabled = calibration != null && !requestState.loading) { showDeleteConfirm = true },
                    contentAlignment = Alignment.Center
                ) {
                    SakuIcon(
                        name = "trash",
                        tint = if (calibration != null) SakuDestructiveText else Color(0xFFBCC2BC),
                        contentDescription = "Hapus data tubuh"
                    )
                }
            }
        )

        Spacer(Modifier.height(10.dp))
        RequestStatus(model = profileViewModel)

        state.notice?.takeIf { it.isNotBlank() }?.let { msg ->
            Spacer(Modifier.height(10.dp))
            SakuNoticeBanner(message = msg)
        }

        // Live Sage BMR Card
        Spacer(Modifier.height(14.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(SakuSageCardBg)
                .border(1.dp, Color(0xFFDEEAD6), RoundedCornerShape(22.dp))
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SakuIcon(name = "heart", tint = Color(0xFF426B4A), modifier = Modifier.size(18.dp))
                Text(
                    text = "Kebutuhan Kalori Dasar (BMR)",
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 13.sp,
                    color = Color(0xFF426B4A)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = if (liveBmr > 0) SakuFormatters.formatNumber(liveBmr) else "—",
                    fontFamily = SakuHeadingFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                    color = Color(0xFF355F40)
                )
                Text(
                    text = " kkal / hari",
                    fontFamily = SakuBodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Color(0xFF355F40),
                    modifier = Modifier.padding(bottom = 5.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Energi minimal yang tubuhmu butuhkan saat beristirahat.",
                fontFamily = SakuBodyFontFamily,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = SakuSageSubText
            )
        }

        Spacer(Modifier.height(18.dp))
        SakuCard(contentPadding = PaddingValues(20.dp)) {
            Text(
                text = "Jenis Kelamin",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuPrimaryText
            )
            Spacer(Modifier.height(10.dp))
            SakuSexSelector(
                selected = sex,
                onSelect = { sex = it }
            )

            Spacer(Modifier.height(18.dp))
            SakuBirthdayField(
                value = birthday,
                onValueChange = { birthday = it },
                containerColor = SakuCanvasBg
            )

            Spacer(Modifier.height(16.dp))
            SuffixedNumberField(
                label = "Berat Badan",
                value = weightText,
                onValueChange = { weightText = it },
                placeholder = "25–350",
                suffix = "kg",
                keyboardType = KeyboardType.Decimal
            )

            Spacer(Modifier.height(16.dp))
            SuffixedNumberField(
                label = "Tinggi Badan",
                value = heightText,
                onValueChange = { heightText = it },
                placeholder = "100–240",
                suffix = "cm",
                keyboardType = KeyboardType.Decimal
            )

            if (warning.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SakuWarningBg)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = warning,
                        fontFamily = SakuBodyFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = SakuWarningText
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            SakuPrimaryButton(
                text = "Simpan Data BMR",
                enabled = liveBmr > 0 && !requestState.loading,
                onClick = {
                    profileViewModel.saveBodyBmr(token, sex, birthday, weightVal, heightVal)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(CircleShape)
                .clickable(onClick = onNextActivity),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Lanjut atur Aktivitas (TDEE) →",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuActivePillText
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = "Estimasi Mifflin–St Jeor dihitung otomatis dari tanggal lahir, jenis kelamin, berat, dan tinggi badanmu.",
            fontFamily = SakuBodyFontFamily,
            fontSize = 12.sp,
            lineHeight = 19.sp,
            color = SakuSecondaryText
        )
    }

    if (showDeleteConfirm) {
        SakuConfirmBottomSheet(
            title = "Hapus data tubuh?",
            message = "Data tubuh, BMR, aktivitas, dan kalibrasi TDEE akan dihapus dari akunmu. Catatan makanmu tetap aman.",
            confirmLabel = "Ya, Hapus Data",
            cancelLabel = "Batal",
            onConfirm = {
                showDeleteConfirm = false
                profileViewModel.deleteBodyData(token) {
                    weightText = ""
                    heightText = ""
                }
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

@Composable
private fun SuffixedNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    suffix: String,
    keyboardType: KeyboardType
) {
    Text(
        text = label,
        fontFamily = SakuBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        color = SakuPrimaryText
    )
    Spacer(Modifier.height(8.dp))
    SakuTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        containerColor = SakuCanvasBg,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        trailing = {
            Text(
                text = suffix,
                fontFamily = SakuBodyFontFamily,
                fontSize = 13.sp,
                color = SakuSecondaryText
            )
        }
    )
}

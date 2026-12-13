package com.edric.sakugizi.views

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.edric.sakugizi.models.SakuNutritionUtils
import com.edric.sakugizi.ui.theme.SakuActivePillText
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCanvasBg
import com.edric.sakugizi.ui.theme.SakuDestructiveText
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuMintTint
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuSageCardBg
import com.edric.sakugizi.ui.theme.SakuSageSubText
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuSelectedBorder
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
    val calibration = state.user?.latestCalibration

    LaunchedEffect(token, sessionVersion) {
        profileViewModel.clearError()
        profileViewModel.clearNotice()
        profileViewModel.load(token, sessionVersion)
    }

    var sex by remember(calibration?.id, calibration?.sex) {
        mutableStateOf(calibration?.sex?.let { SakuNutritionUtils.sexApiToLabel(it) } ?: "")
    }
    var ageText by remember(calibration?.id, calibration?.age) {
        mutableStateOf(calibration?.age?.takeIf { it > 0 }?.toString() ?: "")
    }
    var weightText by remember(calibration?.id, calibration?.weight) {
        mutableStateOf(calibration?.weight?.takeIf { it > 0.0 }?.let { SakuFormatters.formatDoubleClean(it) } ?: "")
    }
    var heightText by remember(calibration?.id, calibration?.height) {
        mutableStateOf(calibration?.height?.takeIf { it > 0.0 }?.let { SakuFormatters.formatDoubleClean(it) } ?: "")
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val ageVal = ageText.toIntOrNull() ?: 0
    val weightVal = weightText.toDoubleOrNull() ?: 0.0
    val heightVal = heightText.toDoubleOrNull() ?: 0.0
    val liveBmr = SakuNutritionUtils.calculateBmr(sex, ageVal, weightVal, heightVal)

    val anyFilled = sex.isNotEmpty() || ageText.isNotEmpty() || weightText.isNotEmpty() || heightText.isNotEmpty()
    val warning = when {
        !anyFilled || liveBmr > 0 -> ""
        sex.isBlank() -> "Pilih jenis kelamin terlebih dahulu, ya."
        ageVal < 18 || ageVal > 100 -> "Usia perlu di antara 18–100 tahun untuk rumus BMR ini."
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("Perempuan", "Laki-laki").forEach { option ->
                    val selected = sex == option
                    Surface(
                        onClick = { sex = option },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) SakuMintTint else SakuCanvasBg,
                        border = BorderStroke(1.dp, if (selected) SakuSelectedBorder else Color(0xFFE7E5DD)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 80.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            SakuIcon(
                                name = "Profil",
                                tint = if (selected) SakuActivePillText else SakuSecondaryText,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = option,
                                fontFamily = SakuBodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = if (selected) SakuActivePillText else SakuSecondaryText
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            SuffixedNumberField(
                label = "Usia",
                value = ageText,
                onValueChange = { input -> ageText = input.filter { it.isDigit() } },
                placeholder = "18–100",
                suffix = "tahun",
                keyboardType = KeyboardType.Number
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
                    profileViewModel.saveBodyBmr(token, sex, ageVal, weightVal, heightVal)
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
            text = "Estimasi Mifflin–St Jeor untuk dewasa 18–100 tahun. Simpan perubahan sebelum melanjutkan.",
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
                    sex = ""
                    ageText = ""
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

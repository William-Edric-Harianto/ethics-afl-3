package com.edric.sakugizi.ui.widget.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.data.models.helpers.SakuDateUtils
import com.edric.sakugizi.ui.theme.SakuActivePillText
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCanvasBg
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuDestructiveText
import com.edric.sakugizi.ui.theme.SakuMintTint
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuSelectedBorder
import com.edric.sakugizi.ui.widget.general.SakuIcon
import com.edric.sakugizi.ui.widget.general.SakuTextField
import java.util.Calendar
import java.util.TimeZone

@Composable
fun SakuSexSelector(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        listOf("Perempuan", "Laki-laki").forEach { option ->
            val isSelected = selected == option
            Surface(
                onClick = { onSelect(option) },
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected) SakuMintTint else SakuCanvasBg,
                border = BorderStroke(1.dp, if (isSelected) SakuSelectedBorder else Color(0xFFE7E5DD)),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = if (compact) 52.dp else 80.dp)
            ) {
                if (compact) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                    ) {
                        SakuIcon(
                            name = "Profil",
                            tint = if (isSelected) SakuActivePillText else SakuSecondaryText,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = option,
                            fontFamily = SakuBodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = if (isSelected) SakuActivePillText else SakuSecondaryText
                        )
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        SakuIcon(
                            name = "Profil",
                            tint = if (isSelected) SakuActivePillText else SakuSecondaryText,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = option,
                            fontFamily = SakuBodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = if (isSelected) SakuActivePillText else SakuSecondaryText
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SakuBirthdayField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Tanggal Lahir",
    containerColor: Color = SakuCardSurface
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val trimmed = value.trim()
    val age = remember(trimmed) { SakuDateUtils.calculateAge(trimmed) }
    val isValid = age != null && age in 1..120

    Column(modifier = modifier.fillMaxWidth()) {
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
            onValueChange = { raw ->
                val filtered = raw.filter { it.isDigit() || it == '-' }.take(10)
                onValueChange(filtered)
            },
            placeholder = "YYYY-MM-DD (cth: 2003-05-15)",
            containerColor = containerColor,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Ascii,
                imeAction = ImeAction.Next
            ),
            trailing = {
                Text(
                    text = "Pilih",
                    fontFamily = SakuBodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = SakuActivePillText,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showDatePicker = true }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = when {
                trimmed.isEmpty() -> "Ketuk Pilih untuk kalender atau ketik YYYY-MM-DD."
                isValid -> "${SakuDateUtils.formatLongDateFromKey(trimmed)} · $age tahun"
                else -> "Gunakan format YYYY-MM-DD (usia 1–120 tahun)."
            },
            fontFamily = SakuBodyFontFamily,
            fontSize = 12.sp,
            color = when {
                trimmed.isEmpty() -> SakuSecondaryText
                isValid -> SakuActivePillText
                else -> SakuDestructiveText
            }
        )
    }

    if (showDatePicker) {
        val currentYear = remember { Calendar.getInstance(TimeZone.getTimeZone("UTC")).get(Calendar.YEAR) }
        val yearRange = (currentYear - 120)..(currentYear - 1)
        val initialMillis = remember(trimmed, currentYear) {
            val parsed = SakuDateUtils.parseDateKeyUtc(trimmed)
            val parsedInRange = parsed?.takeIf { it.get(Calendar.YEAR) in yearRange }?.timeInMillis
            val fallbackYear = 2000.coerceIn(yearRange.first, yearRange.last)
            parsedInRange ?: SakuDateUtils.utcMillisFromDateKey("$fallbackYear-01-01")
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            yearRange = yearRange,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return SakuDateUtils.isValidBirthday(SakuDateUtils.dateKeyFromUtcMillis(utcTimeMillis))
                }

                override fun isSelectableYear(year: Int): Boolean {
                    return year in yearRange
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onValueChange(SakuDateUtils.dateKeyFromUtcMillis(millis))
                        }
                        showDatePicker = false
                    },
                    enabled = datePickerState.selectedDateMillis != null
                ) {
                    Text(
                        text = "Pilih",
                        fontFamily = SakuBodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SakuActivePillText
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(
                        text = "Batal",
                        fontFamily = SakuBodyFontFamily,
                        color = SakuSecondaryText
                    )
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

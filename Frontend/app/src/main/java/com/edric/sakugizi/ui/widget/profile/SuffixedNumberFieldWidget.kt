package com.edric.sakugizi.ui.widget.profile

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCanvasBg
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.widget.general.SakuTextField

@Composable
fun SuffixedNumberField(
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

package com.edric.sakugizi.ui.widget.general

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.ui.theme.SakuActivePillText
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuDestructiveCoralBg
import com.edric.sakugizi.ui.theme.SakuDestructiveCoralText
import com.edric.sakugizi.ui.theme.SakuDisabledBg
import com.edric.sakugizi.ui.theme.SakuDisabledText
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuPrimaryGreen
import com.edric.sakugizi.ui.theme.SakuPrimaryTextOnGreen
import com.edric.sakugizi.ui.theme.SakuSecondaryBg
import com.edric.sakugizi.ui.theme.SakuSecondaryBorder
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuSegmentedTrack

@Composable
fun SakuPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    trailingIcon: String? = null,
    leadingIcon: String? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = SakuPrimaryGreen,
            contentColor = SakuPrimaryTextOnGreen,
            disabledContainerColor = SakuDisabledBg,
            disabledContentColor = SakuDisabledText
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        if (leadingIcon != null) {
            SakuIcon(name = leadingIcon, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            fontFamily = SakuHeadingFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp
        )
        if (trailingIcon != null) {
            Spacer(Modifier.width(8.dp))
            SakuIcon(name = trailingIcon, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun SakuSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = SakuSecondaryBg,
    contentColor: Color = SakuActivePillText,
    borderColor: Color = SakuSecondaryBorder
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        border = BorderStroke(1.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = SakuSegmentedTrack,
            disabledContentColor = SakuSecondaryText
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        modifier = modifier.heightIn(min = 44.dp)
    ) {
        Text(
            text = text,
            fontFamily = SakuBodyFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )
    }
}

@Composable
fun SakuDestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = SakuDestructiveCoralBg,
            contentColor = SakuDestructiveCoralText,
            disabledContainerColor = SakuDisabledBg,
            disabledContentColor = SakuDisabledText
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Text(
            text = text,
            fontFamily = SakuHeadingFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp
        )
    }
}

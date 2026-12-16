package com.edric.sakugizi.ui.widget.general

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.ui.theme.SakuActivePillText
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCardBorder
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuMintTint
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuSecondaryText

@Composable
fun SakuCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    containerColor: Color = SakuCardSurface,
    borderColor: Color = SakuCardBorder,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun SakuNoticeBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    if (message.isBlank()) return
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SakuMintTint)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = message,
            fontFamily = SakuBodyFontFamily,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            color = Color(0xFF326E4C)
        )
    }
}

@Composable
fun SakuPageTitle(
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = SakuPrimaryText
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            color = SakuSecondaryText
        )
    }
}

@Composable
fun SakuSectionHeading(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = SakuPrimaryText
        )
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = Color(0xFF347C53),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun SakuSubHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = SakuCardSurface,
            border = BorderStroke(1.dp, SakuCardBorder),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                SakuIcon(name = "back", tint = SakuPrimaryText, contentDescription = "Kembali")
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = SakuPrimaryText,
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) trailing()
    }
}

@Composable
fun SakuBackLink(
    onClick: () -> Unit,
    label: String = "Kembali",
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        SakuIcon(name = "back", tint = SakuActivePillText, modifier = Modifier.size(20.dp))
        Text(
            text = label,
            fontFamily = SakuBodyFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = SakuActivePillText
        )
    }
}

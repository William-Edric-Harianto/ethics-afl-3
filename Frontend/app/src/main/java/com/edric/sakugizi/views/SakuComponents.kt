package com.edric.sakugizi.views

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.ui.theme.SakuActiveNavText
import com.edric.sakugizi.ui.theme.SakuActivePillBorder
import com.edric.sakugizi.ui.theme.SakuActivePillText
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuBrandGreen
import com.edric.sakugizi.ui.theme.SakuCanvasBg
import com.edric.sakugizi.ui.theme.SakuCardBorder
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuDestructiveCoralBg
import com.edric.sakugizi.ui.theme.SakuDestructiveCoralText
import com.edric.sakugizi.ui.theme.SakuDisabledBg
import com.edric.sakugizi.ui.theme.SakuDisabledText
import com.edric.sakugizi.ui.theme.SakuDragHandle
import com.edric.sakugizi.ui.theme.SakuGiziTheme
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuInactiveNavText
import com.edric.sakugizi.ui.theme.SakuInputBorder
import com.edric.sakugizi.ui.theme.SakuMintTint
import com.edric.sakugizi.ui.theme.SakuPrimaryGreen
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuPrimaryTextOnGreen
import com.edric.sakugizi.ui.theme.SakuScrim
import com.edric.sakugizi.ui.theme.SakuSecondaryBg
import com.edric.sakugizi.ui.theme.SakuSecondaryBorder
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuSegmentedTrack
import com.edric.sakugizi.ui.theme.SakuSwitchOff
import com.edric.sakugizi.ui.theme.SakuWordmarkDot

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
fun SakuTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    containerColor: Color = SakuCardSurface,
    textAlign: TextAlign = TextAlign.Start,
    textStyle: TextStyle = TextStyle(
        fontFamily = SakuBodyFontFamily,
        fontSize = 14.sp,
        color = SakuPrimaryText
    ),
    leading: (@Composable RowScope.() -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor)
            .border(1.dp, SakuInputBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (leading != null) leading()
        Box(modifier = Modifier.weight(1f), contentAlignment = if (textAlign == TextAlign.Center) Alignment.Center else Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = textStyle.copy(color = Color(0xFF6D786F), textAlign = textAlign),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                keyboardOptions = keyboardOptions,
                visualTransformation = visualTransformation,
                textStyle = textStyle.copy(textAlign = textAlign),
                cursorBrush = SolidColor(SakuBrandGreen),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun SakuSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    SakuTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        modifier = modifier,
        leading = {
            SakuIcon(name = "search", tint = SakuSecondaryText, modifier = Modifier.size(20.dp))
        }
    )
}

@Composable
fun SakuFilterChipRow(
    items: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    labelMapper: (String) -> String = { it }
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items) { item ->
            val isSelected = item == selected
            Surface(
                onClick = { onSelect(item) },
                shape = CircleShape,
                color = if (isSelected) SakuMintTint else SakuCardSurface,
                border = BorderStroke(1.dp, if (isSelected) SakuActivePillBorder else Color(0xFFE8E5DC)),
                modifier = Modifier.heightIn(min = 44.dp)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelMapper(item),
                        fontFamily = SakuBodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = if (isSelected) SakuActivePillText else SakuSecondaryText
                    )
                }
            }
        }
    }
}

@Composable
fun SakuSegmentedControl(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(SakuSegmentedTrack)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .then(
                        if (isSelected) Modifier.shadow(2.dp, CircleShape) else Modifier
                    )
                    .clip(CircleShape)
                    .background(if (isSelected) SakuCardSurface else Color.Transparent)
                    .clickable { onSelect(option) }
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option,
                    fontFamily = SakuBodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = if (isSelected) SakuActivePillText else SakuSecondaryText,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun SakuSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) SakuPrimaryGreen else SakuSwitchOff,
        label = "switchTrack"
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontFamily = SakuBodyFontFamily,
            fontSize = 14.sp,
            color = Color(0xFF53665A),
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        )
        Box(
            modifier = Modifier
                .size(width = 44.dp, height = 24.dp)
                .clip(CircleShape)
                .background(trackColor)
                .padding(2.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .shadow(1.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

@Composable
fun SakuTopAppBar(
    onBellClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(SakuCanvasBg)
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SakuMintTint),
                contentAlignment = Alignment.Center
            ) {
                SakuIcon(name = "leaf", tint = SakuBrandGreen, modifier = Modifier.size(20.dp))
            }
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = SakuBrandGreen)) { append("SakuGizi") }
                    withStyle(SpanStyle(color = SakuWordmarkDot)) { append(".") }
                },
                fontFamily = SakuHeadingFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 23.sp,
                letterSpacing = (-1).sp
            )
        }
        Surface(
            onClick = onBellClick,
            shape = CircleShape,
            color = SakuCardSurface,
            border = BorderStroke(1.dp, SakuCardBorder),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                SakuIcon(name = "bell", tint = SakuPrimaryText, contentDescription = "Lihat pengingat")
            }
        }
    }
}

@Composable
fun SakuBottomNavBar(
    selectedTab: MainTab?,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = SakuCardSurface,
        border = BorderStroke(1.dp, SakuCardBorder),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                val tint = if (isSelected) SakuActiveNavText else SakuInactiveNavText
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectTab(tab) }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 48.dp, height = 28.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) SakuMintTint else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        SakuIcon(name = tab.label, tint = tint, modifier = Modifier.size(20.dp))
                    }
                    Text(
                        text = tab.label,
                        fontFamily = SakuBodyFontFamily,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 11.sp,
                        color = tint
                    )
                }
            }
        }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SakuModalBottomSheet(
    title: String,
    onDismiss: () -> Unit,
    containerColor: Color = SakuCanvasBg,
    content: @Composable ColumnScope.() -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = containerColor,
        scrimColor = SakuScrim,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 14.dp, bottom = 10.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(SakuDragHandle)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = SakuPrimaryText,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    onClick = onDismiss,
                    shape = CircleShape,
                    color = SakuCardSurface,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Ã—",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Medium,
                            color = SakuPrimaryText
                        )
                    }
                }
            }
            content()
        }
    }
}

@Composable
fun SakuConfirmBottomSheet(
    title: String,
    message: String,
    confirmLabel: String,
    cancelLabel: String = "Batal",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    SakuModalBottomSheet(title = title, onDismiss = onDismiss) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            lineHeight = 22.sp,
            color = SakuSecondaryText
        )
        Spacer(Modifier.height(20.dp))
        SakuDestructiveButton(
            text = confirmLabel,
            onClick = onConfirm,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        SakuSecondaryButton(
            text = cancelLabel,
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF9F5, name = "Top Bar & Bottom Nav Bar")
@Composable
private fun SakuBarsPreview() {
    SakuGiziTheme {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SakuTopAppBar(onBellClick = {})
            SakuBottomNavBar(selectedTab = MainTab.Beranda, onSelectTab = {})
        }
    }
}

package com.edric.sakugizi.ui.widget.general

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.ui.theme.SakuActivePillBorder
import com.edric.sakugizi.ui.theme.SakuActivePillText
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuBrandGreen
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuInputBorder
import com.edric.sakugizi.ui.theme.SakuMintTint
import com.edric.sakugizi.ui.theme.SakuPrimaryGreen
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuSegmentedTrack
import com.edric.sakugizi.ui.theme.SakuSwitchOff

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
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            textStyle = textStyle.copy(textAlign = textAlign),
            cursorBrush = SolidColor(SakuBrandGreen),
            modifier = Modifier.weight(1f),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (textAlign == TextAlign.Center) Alignment.Center else Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = textStyle.copy(color = Color(0xFF6D786F), textAlign = textAlign),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    innerTextField()
                }
            }
        )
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
        items(items, key = { it }) { item ->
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

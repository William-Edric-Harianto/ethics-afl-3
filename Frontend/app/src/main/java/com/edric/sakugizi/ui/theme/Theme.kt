package com.edric.sakugizi.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SakuLightColorScheme = lightColorScheme(
    primary = SakuPrimaryGreen,
    onPrimary = SakuPrimaryTextOnGreen,
    primaryContainer = SakuMintTint,
    onPrimaryContainer = SakuActivePillText,
    secondary = SakuBrandGreen,
    onSecondary = SakuCardSurface,
    secondaryContainer = SakuSecondaryBg,
    onSecondaryContainer = SakuActivePillText,
    tertiary = SakuCalorieRingArc,
    onTertiary = SakuPrimaryText,
    tertiaryContainer = SakuCaloriePeachBg,
    onTertiaryContainer = SakuCaloriePeachText,
    background = SakuCanvasBg,
    onBackground = SakuPrimaryText,
    surface = SakuCardSurface,
    onSurface = SakuPrimaryText,
    surfaceVariant = SakuPillNeutralBg,
    onSurfaceVariant = SakuSecondaryText,
    outline = SakuCardBorder,
    outlineVariant = SakuInputBorder,
    error = SakuDestructiveText,
    onError = SakuCardSurface,
    errorContainer = SakuDestructiveSoftBg,
    onErrorContainer = SakuDestructiveCoralText
)

@Composable
fun SakuGiziTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SakuLightColorScheme,
        typography = SakuTypography,
        content = content
    )
}

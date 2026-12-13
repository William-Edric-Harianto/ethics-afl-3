package com.edric.sakugizi.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Heading font family (Nunito style — drop nunito_*.ttf into res/font/ to bundle custom font)
val SakuHeadingFontFamily = FontFamily.SansSerif

// Body font family (Plus Jakarta Sans style — drop plus_jakarta_sans_*.ttf into res/font/ to bundle custom font)
val SakuBodyFontFamily = FontFamily.SansSerif

val SakuTypography = Typography(
    // Splash / KPI Hero (36-38sp ExtraBold)
    displayLarge = TextStyle(
        fontFamily = SakuHeadingFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.8).sp
    ),
    // Large Numeric Readouts (28-32sp ExtraBold)
    displaySmall = TextStyle(
        fontFamily = SakuHeadingFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    // Screen Titles H1 (22-26sp ExtraBold, tracking -0.7sp)
    headlineLarge = TextStyle(
        fontFamily = SakuHeadingFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.7).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = SakuHeadingFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.7).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = SakuHeadingFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.5).sp
    ),
    // Section Headings H2 (16-18sp ExtraBold)
    titleLarge = TextStyle(
        fontFamily = SakuHeadingFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = SakuHeadingFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = SakuHeadingFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    // Body & Inputs (14sp Regular/Medium, line-height 20-24sp)
    bodyLarge = TextStyle(
        fontFamily = SakuBodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = SakuBodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = SakuBodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp
    ),
    // Badges, Eyebrows & Captions (12sp SemiBold)
    labelLarge = TextStyle(
        fontFamily = SakuHeadingFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = SakuBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = SakuBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 15.sp
    )
)

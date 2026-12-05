package com.khoavo.kvsynology.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

// Clean system sans-serif matching Apple SF Pro optical hierarchy & Dynamic Type scaling
val SynoDisplayFontFamily = FontFamily.SansSerif

val SynoDisplay01 = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Bold,
    fontSize = 34.sp,
    lineHeight = 41.sp,
    letterSpacing = (-0.015).em
)

val SynoDisplay02 = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Bold,
    fontSize = 24.sp,
    lineHeight = 30.sp,
    letterSpacing = (-0.01).em
)

val SynoTitle03 = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.SemiBold,
    fontSize = 20.sp,
    lineHeight = 25.sp,
    letterSpacing = (-0.01).em
)

val SynoTitle02 = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.SemiBold,
    fontSize = 16.sp,
    lineHeight = 21.sp
)

val SynoSubtitle01 = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Normal,
    fontSize = 15.sp,
    lineHeight = 20.sp
)

val SynoCaption02 = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Normal,
    fontSize = 13.sp,
    lineHeight = 18.sp
)

val SynoCaption03 = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Medium,
    fontSize = 11.sp,
    lineHeight = 14.sp
)

val SynoMetricNumber = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Bold,
    fontSize = 24.sp,
    lineHeight = 29.sp,
    fontFeatureSettings = "tnum"
)

fun appleTypography(isDesktop: Boolean = false): Typography = if (isDesktop) {
    Typography(
        displaySmall = SynoDisplay01.copy(fontSize = 26.sp, lineHeight = 32.sp, color = Color.Unspecified),
        headlineLarge = SynoDisplay01.copy(fontSize = 26.sp, lineHeight = 32.sp, color = Color.Unspecified),
        headlineMedium = SynoDisplay02.copy(fontSize = 22.sp, lineHeight = 26.sp, color = Color.Unspecified),
        titleLarge = SynoTitle03.copy(fontSize = 17.sp, lineHeight = 22.sp, color = Color.Unspecified),
        titleMedium = SynoTitle02.copy(fontSize = 15.sp, lineHeight = 20.sp, color = Color.Unspecified),
        titleSmall = SynoTitle02.copy(fontSize = 13.sp, lineHeight = 17.sp, color = Color.Unspecified),
        bodyLarge = SynoSubtitle01.copy(fontSize = 14.sp, lineHeight = 19.sp, color = Color.Unspecified),
        bodyMedium = SynoCaption02.copy(fontSize = 13.sp, lineHeight = 17.sp, color = Color.Unspecified),
        bodySmall = SynoCaption02.copy(fontSize = 12.sp, lineHeight = 16.sp, color = Color.Unspecified),
        labelLarge = SynoTitle02.copy(fontSize = 13.sp, lineHeight = 17.sp, color = Color.Unspecified),
        labelMedium = SynoCaption02.copy(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium, color = Color.Unspecified),
        labelSmall = SynoCaption03.copy(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium, color = Color.Unspecified)
    )
} else {
    Typography(
        displaySmall = SynoDisplay01.copy(color = Color.Unspecified),
        headlineLarge = SynoDisplay01.copy(color = Color.Unspecified),
        headlineMedium = SynoDisplay02.copy(color = Color.Unspecified),
        titleLarge = SynoTitle03.copy(color = Color.Unspecified),
        titleMedium = SynoTitle02.copy(fontSize = 17.sp, lineHeight = 22.sp, color = Color.Unspecified),
        titleSmall = SynoTitle02.copy(fontSize = 15.sp, lineHeight = 20.sp, color = Color.Unspecified),
        bodyLarge = SynoSubtitle01.copy(fontSize = 17.sp, lineHeight = 22.sp, color = Color.Unspecified),
        bodyMedium = SynoSubtitle01.copy(fontSize = 15.sp, lineHeight = 20.sp, color = Color.Unspecified),
        bodySmall = SynoCaption02.copy(fontSize = 13.sp, lineHeight = 18.sp, color = Color.Unspecified),
        labelLarge = SynoTitle02.copy(fontSize = 15.sp, lineHeight = 20.sp, color = Color.Unspecified),
        labelMedium = SynoCaption02.copy(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium, color = Color.Unspecified),
        labelSmall = SynoCaption03.copy(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium, color = Color.Unspecified)
    )
}

// Default Material3 Typography fallback (iOS/iPadOS baseline)
val Typography = appleTypography(isDesktop = false)

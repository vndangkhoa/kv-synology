package com.khoavo.kvsynology.presentation.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.khoavo.kvsynology.presentation.adaptive.LocalWindowState

private val DarkColorScheme = darkColorScheme(
    primary = SynologyBlueLight,
    onPrimary = Color.White,
    primaryContainer = SynologyBlueDark,
    onPrimaryContainer = Color.White,
    secondary = AppleTealDark,
    onSecondary = SynoPureBlack,
    tertiary = AppleGreenDark,
    onTertiary = SynoPureBlack,
    background = SynoPureBlack,
    onBackground = SynoWhite,
    surface = SynoCard,
    onSurface = SynoWhite,
    surfaceVariant = SynoGrey13,
    onSurfaceVariant = SynoWhite67,
    surfaceContainer = SynoSurface,
    surfaceContainerHigh = SynoCard,
    outline = DarkGlassBorder,
    outlineVariant = DarkSeparator
)

private val LightColorScheme = lightColorScheme(
    primary = SynologyBlue,
    onPrimary = Color.White,
    primaryContainer = SynologyBlue.copy(alpha = 0.14f),
    onPrimaryContainer = SynologyBlueDark,
    secondary = AppleGreenLight,
    onSecondary = Color.White,
    tertiary = AppleOrangeLight,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceVariant,
    outline = LightBorderStrong,
    outlineVariant = LightBorder
)

private val OledColorScheme = DarkColorScheme

@Immutable
data class SynoSemanticPalette(
    val isDark: Boolean,
    val canvas: Color,
    val chromeSurface: Color,
    val chromeElevated: Color,
    val card: Color,
    val cardInner: Color,
    val cardHover: Color,
    val hoverOverlay: Color,
    val borderSubtle: Color,
    val borderStrong: Color,
    val separator: Color,
    val glassSurface: Color,
    val glassBorder: Color,
    val glassSpecular: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val chipUnselectedBg: Color,
    val chipSelectedBg: Color,
    val chipSelectedContent: Color,
    val accent: Color,
    val accentBright: Color,
    val accentDim: Color,
    val navSelectedTint: Color,
    val navUnselectedTint: Color,
    val signalGreen: Color,
    val signalOrange: Color,
    val signalRed: Color,
    val signalBlue: Color,
    val signalPurple: Color,
    val signalTeal: Color,
    val badgeRed: Color,
    val terminalBg: Color,
    val terminalToolbarBg: Color,
    val terminalText: Color,
    val terminalPrompt: Color
)

private val DarkSynoPalette = SynoSemanticPalette(
    isDark = true,
    canvas = SynoPureBlack,
    chromeSurface = SynoSurface,
    chromeElevated = SynoCard,
    card = SynoCard,
    cardInner = SynoGrey13,
    cardHover = SynoCardHover,
    hoverOverlay = Color(0x14FFFFFF),
    borderSubtle = DarkSeparator,
    borderStrong = DarkGlassBorder,
    separator = DarkSeparator,
    glassSurface = DarkGlassSurface,
    glassBorder = DarkGlassBorder,
    glassSpecular = DarkGlassSpecular,
    textPrimary = SynoWhite,
    textSecondary = SynoWhite67,
    textTertiary = SynoWhite56,
    chipUnselectedBg = SynoGrey13,
    chipSelectedBg = SynologyBlue,
    chipSelectedContent = SynoPureWhite,
    accent = SynologyBlue,
    accentBright = SynologyBlueLight,
    accentDim = SynoBlueDim,
    navSelectedTint = SynologyBlueLight,
    navUnselectedTint = SynoWhite67,
    signalGreen = AppleGreenDark,
    signalOrange = AppleOrangeDark,
    signalRed = AppleRedDark,
    signalBlue = SynologyBlueLight,
    signalPurple = ApplePurpleDark,
    signalTeal = AppleTealDark,
    badgeRed = AppleRedDark,
    terminalBg = Color(0xFF0D1117),
    terminalToolbarBg = SynoCard,
    terminalText = Color(0xFFE6EDF3),
    terminalPrompt = AppleGreenDark
)

private val LightSynoPalette = SynoSemanticPalette(
    isDark = false,
    canvas = LightBackground,
    chromeSurface = LightSurface,
    chromeElevated = LightSurface,
    card = LightSurface,
    cardInner = LightSurfaceVariant,
    cardHover = LightHover,
    hoverOverlay = Color(0x0A000000),
    borderSubtle = LightBorder,
    borderStrong = LightBorderStrong,
    separator = LightBorder,
    glassSurface = LightGlassSurface,
    glassBorder = LightGlassBorder,
    glassSpecular = LightGlassSpecular,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textTertiary = LightTextTertiary,
    chipUnselectedBg = LightSurfaceVariant,
    chipSelectedBg = SynologyBlue,
    chipSelectedContent = Color.White,
    accent = SynologyBlue,
    accentBright = SynologyBlue,
    accentDim = SynologyBlue.copy(alpha = 0.12f),
    navSelectedTint = SynologyBlue,
    navUnselectedTint = LightTextSecondary,
    signalGreen = AppleGreenLight,
    signalOrange = AppleOrangeLight,
    signalRed = AppleRedLight,
    signalBlue = SynologyBlue,
    signalPurple = ApplePurpleLight,
    signalTeal = AppleTealLight,
    badgeRed = AppleRedLight,
    terminalBg = Color(0xFF161B22),
    terminalToolbarBg = Color(0xFF1F2631),
    terminalText = Color(0xFFF0F6FC),
    terminalPrompt = AppleGreenDark
)

val LocalIsDarkTheme = staticCompositionLocalOf { true }
val LocalSynoColors = staticCompositionLocalOf { DarkSynoPalette }

object SynoTheme {
    val colors: SynoSemanticPalette
        @Composable get() = LocalSynoColors.current
}

@Composable
fun KVSynologyTheme(
    themeMode: String = "dark",
    darkTheme: Boolean = when (themeMode) {
        "light" -> false
        "dark", "oled" -> true
        else -> isSystemInDarkTheme()
    },
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = darkTheme || themeMode == "oled"
    val isDesktop = LocalWindowState.current.isDesktop
    val colorScheme = when {
        themeMode == "oled" -> OledColorScheme
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> DarkColorScheme
        else -> LightColorScheme
    }

    val palette = if (isDark) DarkSynoPalette else LightSynoPalette
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            @Suppress("DEPRECATION")
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            @Suppress("DEPRECATION")
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !isDark
                isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(
        LocalIsDarkTheme provides isDark,
        LocalSynoColors provides palette
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = appleTypography(isDesktop = isDesktop),
            content = content
        )
    }
}

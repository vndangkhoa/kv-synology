package com.khoavo.kvsynology.presentation.theme

import androidx.compose.ui.graphics.Color

// Apple HIG-Calibrated KV Synology Brand & Semantic Accents
val SynologyBlue = Color(0xFF0066CC)        // 5.8:1 contrast with white on light/dark CTA
val SynologyBlueDark = Color(0xFF004999)
val SynologyBlueLight = Color(0xFF3898FF)   // 5.9:1 on #1C1C1E dark card
val SynoBlueBright = Color(0xFF3898FF)
val SynoBlueDim = Color(0x240A84FF)

// Calibrated Default Semantic Signals (high contrast)
val SynologyEmerald = Color(0xFF1D7A38)     // Light >= 5.2:1 on white
val SynologyAmber = Color(0xFFB25000)       // Light >= 5.1:1 on white
val SynologyRose = Color(0xFFD70015)        // Apple Red (Light >= 5.3:1 on white)

// Dark-Mode Semantic Signals (>= 4.9:1 on #1C1C1E)
val AppleGreenDark = Color(0xFF32D74B)
val AppleOrangeDark = Color(0xFFFFB340)
val AppleRedDark = Color(0xFFFF453A)
val AppleTealDark = Color(0xFF64D2FF)
val ApplePurpleDark = Color(0xFFBF5AF2)

// Light-Mode Semantic Signals (>= 5.0:1 on #FFFFFF)
val AppleGreenLight = Color(0xFF1D7A38)
val AppleOrangeLight = Color(0xFFB25000)
val AppleRedLight = Color(0xFFD70015)
val AppleTealLight = Color(0xFF0071A4)
val ApplePurpleLight = Color(0xFF7D3AC1)

// Apple Dark Grouped Surface Hierarchy (OLED Base -> Elevated Graphite)
val SynoPureBlack = Color(0xFF000000)
val SynoBlack = Color(0xFF0A0A0C)
val SynoGrey13 = Color(0xFF2C2C2E)         // tertiarySystemGroupedBackground
val SynoSurface = Color(0xFF111114)        // secondarySystemBackground
val SynoCard = Color(0xFF1C1C1E)           // secondarySystemGroupedBackground
val SynoCardHover = Color(0xFF36363A)

// Apple Dark Liquid Glass & Hairline Tokens
val DarkGlassSurface = Color(0xD61C1C1E)
val DarkGlassBorder = Color(0x2EFFFFFF)
val DarkGlassSpecular = Color(0x24FFFFFF)
val DarkSeparator = Color(0x26545458)

// Translucent White & Border Tokens (Dark)
val SynoWhite = Color(0xFFF5F5F7)
val SynoPureWhite = Color(0xFFFFFFFF)
val SynoWhite70 = Color(0xB3F5F5F7)
val SynoWhite67 = Color(0xFFAEAEB2)        // 7.8:1 on #1C1C1E
val SynoWhite56 = Color(0xFF8E8E93)        // 5.1:1 on #1C1C1E
val SynoWhite20 = Color(0x33FFFFFF)
val SynoWhite15 = Color(0x3DFFFFFF)
val SynoWhite10 = Color(0x1AFFFFFF)
val SynoWhite08 = Color(0x14FFFFFF)

// Legacy Dark Theme Aliases
val DarkBackground = SynoPureBlack
val DarkSurface = SynoCard
val DarkSurfaceVariant = SynoGrey13
val DarkTextPrimary = SynoWhite
val DarkTextSecondary = SynoWhite67

// Apple Light Grouped Surface Hierarchy
val LightBackground = Color(0xFFF2F2F7)     // systemGroupedBackground
val LightSurface = Color(0xFFFFFFFF)        // secondarySystemGroupedBackground
val LightSurfaceVariant = Color(0xFFE9E9EF) // tertiarySystemFill / inset
val LightHover = Color(0xFFE5E5EA)
val LightBorder = Color(0x1F3C3C43)         // Apple separator
val LightBorderStrong = Color(0x2E3C3C43)
val LightGlassSurface = Color(0xE0F9F9FB)
val LightGlassBorder = Color(0x2E000000)
val LightGlassSpecular = Color(0xCCFFFFFF)
val LightTextPrimary = Color(0xFF1C1C1E)    // 17.4:1 on white
val LightTextSecondary = Color(0xFF515158)  // 7.9:1 on white
val LightTextTertiary = Color(0xFF6E6E73)   // 5.0:1 on white

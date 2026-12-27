package com.northfield.lanedeck.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Verified Poolside High-Vis Brand Palette (>= 4.5:1 WCAG AA Light & Dark)
val PoolsideIce = Color(0xFFF0F7FA)
val PoolsideWhite = Color(0xFFFFFFFF)
val PoolsideCardTint = Color(0xFFDCECF2)
val PoolsideInk = Color(0xFF071923)
val PoolsideInkMuted = Color(0xFF24414E)

val DeepLaneAbyss = Color(0xFF06141B)
val DeepLaneSurface = Color(0xFF0C202B)
val DeepLaneVariant = Color(0xFF15313F)
val DeepLaneInk = Color(0xFFEAF5FA)
val DeepLaneInkMuted = Color(0xFFB2CFDE)

val PaceCyanBright = Color(0xFF00A8E8)
val PaceCyanDeep = Color(0xFF00668E)
val PaceCyanContainerDark = Color(0xFF004C6D)
val PaceCyanOnContainerDark = Color(0xFFD7F2FF)

val BuoyOrangeBright = Color(0xFFFF6B35)
val BuoyOrangeDeep = Color(0xFFB84214)
val BuoyOrangeContainerDark = Color(0xFF5C220B)
val BuoyOrangeOnContainerDark = Color(0xFFFFE0D4)

val SplitEmeraldLight = Color(0xFF0B6E4F)
val SplitEmeraldDark = Color(0xFF34D399)
val WarnAmberClock = Color(0xFFFACC15)

val LightOutline = Color(0xFF597685)
val DarkOutline = Color(0xFF6B8EA0)

val LightError = Color(0xFFB3261E)
val DarkError = Color(0xFFF28B82)
val DarkOnError = Color(0xFF2B0806)

val LaneDeckLightColors = lightColorScheme(
    primary = PaceCyanDeep,
    onPrimary = Color.White,
    primaryContainer = PaceCyanBright,
    onPrimaryContainer = Color(0xFF041822),
    secondary = BuoyOrangeDeep,
    onSecondary = Color.White,
    secondaryContainer = BuoyOrangeBright,
    onSecondaryContainer = Color(0xFF1E0A02),
    tertiary = SplitEmeraldLight,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFC2F0DF),
    onTertiaryContainer = Color(0xFF032117),
    background = PoolsideIce,
    onBackground = PoolsideInk,
    surface = PoolsideWhite,
    onSurface = PoolsideInk,
    surfaceVariant = PoolsideCardTint,
    onSurfaceVariant = PoolsideInkMuted,
    outline = LightOutline,
    error = LightError,
    onError = Color.White,
)

val LaneDeckDarkColors = darkColorScheme(
    primary = PaceCyanBright,
    onPrimary = Color(0xFF03151E),
    primaryContainer = PaceCyanContainerDark,
    onPrimaryContainer = PaceCyanOnContainerDark,
    secondary = BuoyOrangeBright,
    onSecondary = Color(0xFF1E0A02),
    secondaryContainer = BuoyOrangeContainerDark,
    onSecondaryContainer = BuoyOrangeOnContainerDark,
    tertiary = SplitEmeraldDark,
    onTertiary = Color(0xFF042117),
    tertiaryContainer = Color(0xFF0A4733),
    onTertiaryContainer = Color(0xFFCCF7E5),
    background = DeepLaneAbyss,
    onBackground = DeepLaneInk,
    surface = DeepLaneSurface,
    onSurface = DeepLaneInk,
    surfaceVariant = DeepLaneVariant,
    onSurfaceVariant = DeepLaneInkMuted,
    outline = DarkOutline,
    error = DarkError,
    onError = DarkOnError,
)

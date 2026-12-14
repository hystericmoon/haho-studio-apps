package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.ThemeMode

@Immutable
data class HahoExtendedColors(
    val isDark: Boolean,
    val background: Color,
    val cardSurface: Color,
    val elevatedSurface: Color,
    val recessedWell: Color,
    val cardBorder: Color,
    val strongBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accent: Color,
    val onAccent: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val success: Color,
    val successContainer: Color,
    val newBadge: Color,
    val newBadgeContainer: Color,
    val betaAmber: Color,
    val betaAmberContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val highContrastButton: Color,
    val onHighContrastButton: Color
)

private val DarkExtendedColors = HahoExtendedColors(
    isDark = true,
    background = GraphiteBackground,
    cardSurface = GraphiteFaceplate,
    elevatedSurface = GraphiteDeck,
    recessedWell = GraphiteRecessed,
    cardBorder = GraphiteSeam,
    strongBorder = GraphiteStrongRim,
    textPrimary = GraphiteInkPrimary,
    textSecondary = GraphiteInkSecondary,
    textMuted = GraphiteInkMuted,
    accent = GraphiteSafetyOrange,
    onAccent = GraphiteOnSafetyOrange,
    accentContainer = GraphiteOrangeWell,
    onAccentContainer = GraphiteOnOrangeWell,
    success = GraphiteSignalGreen,
    successContainer = GraphiteSignalGreenWell,
    newBadge = GraphiteSignalCyan,
    newBadgeContainer = GraphiteSignalCyanWell,
    betaAmber = GraphiteCautionOchre,
    betaAmberContainer = GraphiteCautionOchreWell,
    danger = GraphiteStopRed,
    dangerContainer = GraphiteStopRedWell,
    highContrastButton = GraphiteKeycapHighContrast,
    onHighContrastButton = GraphiteOnKeycapHighContrast
)

private val LightExtendedColors = HahoExtendedColors(
    isDark = false,
    background = BoneBackground,
    cardSurface = BoneFaceplate,
    elevatedSurface = BoneDeck,
    recessedWell = BoneRecessed,
    cardBorder = BoneSeam,
    strongBorder = BoneStrongRim,
    textPrimary = BoneInkPrimary,
    textSecondary = BoneInkSecondary,
    textMuted = BoneInkMuted,
    accent = BoneSafetyOrange,
    onAccent = BoneOnSafetyOrange,
    accentContainer = BoneOrangeWell,
    onAccentContainer = BoneOnOrangeWell,
    success = BoneSignalGreen,
    successContainer = BoneSignalGreenWell,
    newBadge = BoneSignalCyan,
    newBadgeContainer = BoneSignalCyanWell,
    betaAmber = BoneCautionOchre,
    betaAmberContainer = BoneCautionOchreWell,
    danger = BoneStopRed,
    dangerContainer = BoneStopRedWell,
    highContrastButton = BoneKeycapHighContrast,
    onHighContrastButton = BoneOnKeycapHighContrast
)

private val HahoDarkColorScheme = darkColorScheme(
    primary = GraphiteSafetyOrange,
    onPrimary = GraphiteOnSafetyOrange,
    primaryContainer = GraphiteOrangeWell,
    onPrimaryContainer = GraphiteOnOrangeWell,
    secondary = GraphiteSignalGreen,
    onSecondary = GraphiteOnSafetyOrange,
    secondaryContainer = GraphiteDeck,
    onSecondaryContainer = GraphiteInkPrimary,
    tertiary = GraphiteCautionOchre,
    onTertiary = GraphiteOnSafetyOrange,
    background = GraphiteBackground,
    onBackground = GraphiteInkPrimary,
    surface = GraphiteFaceplate,
    onSurface = GraphiteInkPrimary,
    surfaceVariant = GraphiteDeck,
    onSurfaceVariant = GraphiteInkSecondary,
    surfaceContainerLowest = GraphiteRecessed,
    surfaceContainerLow = GraphiteBackground,
    surfaceContainer = GraphiteFaceplate,
    surfaceContainerHigh = GraphiteDeck,
    surfaceContainerHighest = GraphiteDeck,
    outline = GraphiteSeam,
    outlineVariant = GraphiteSeam,
    error = GraphiteStopRed,
    onError = GraphiteOnSafetyOrange,
    errorContainer = GraphiteStopRedWell,
    onErrorContainer = GraphiteStopRed
)

private val HahoLightColorScheme = lightColorScheme(
    primary = BoneSafetyOrange,
    onPrimary = BoneOnSafetyOrange,
    primaryContainer = BoneOrangeWell,
    onPrimaryContainer = BoneOnOrangeWell,
    secondary = BoneSignalGreen,
    onSecondary = BoneOnSafetyOrange,
    secondaryContainer = BoneDeck,
    onSecondaryContainer = BoneInkPrimary,
    tertiary = BoneCautionOchre,
    onTertiary = BoneOnSafetyOrange,
    background = BoneBackground,
    onBackground = BoneInkPrimary,
    surface = BoneFaceplate,
    onSurface = BoneInkPrimary,
    surfaceVariant = BoneDeck,
    onSurfaceVariant = BoneInkSecondary,
    surfaceContainerLowest = BoneFaceplate,
    surfaceContainerLow = BoneBackground,
    surfaceContainer = BoneFaceplate,
    surfaceContainerHigh = BoneDeck,
    surfaceContainerHighest = BoneRecessed,
    outline = BoneSeam,
    outlineVariant = BoneSeam,
    error = BoneStopRed,
    onError = BoneOnSafetyOrange,
    errorContainer = BoneStopRedWell,
    onErrorContainer = BoneStopRed
)

// Tight architectural hardware radii — zero soft glass blobs
private val HahoShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

val LocalHahoColors = staticCompositionLocalOf { DarkExtendedColors }

object HahoTheme {
    val colors: HahoExtendedColors
        @Composable get() = LocalHahoColors.current
}

@Composable
fun HahoStoreTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (useDark) HahoDarkColorScheme else HahoLightColorScheme
    val extendedColors = if (useDark) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalHahoColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HahoTypography,
            shapes = HahoShapes,
            content = content
        )
    }
}

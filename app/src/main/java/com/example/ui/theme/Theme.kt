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

private val LightExtendedColors = HahoExtendedColors(
    isDark = false,
    background = AppleLightBackground,
    cardSurface = AppleLightCardSurface,
    elevatedSurface = AppleLightElevatedSurface,
    recessedWell = AppleLightRecessedSurface,
    cardBorder = AppleLightHairline,
    strongBorder = AppleLightStrongBorder,
    textPrimary = AppleLightTextPrimary,
    textSecondary = AppleLightTextSecondary,
    textMuted = AppleLightTextMuted,
    accent = AppleLightBlue,
    onAccent = AppleLightOnBlue,
    accentContainer = AppleLightBlueTint,
    onAccentContainer = AppleLightOnBlueTint,
    success = AppleLightGreen,
    successContainer = AppleLightGreenTint,
    newBadge = AppleLightNewBlue,
    newBadgeContainer = AppleLightNewBlueTint,
    betaAmber = AppleLightAmber,
    betaAmberContainer = AppleLightAmberTint,
    danger = AppleLightRed,
    dangerContainer = AppleLightRedTint,
    highContrastButton = AppleLightBlue,
    onHighContrastButton = AppleLightOnBlue
)

private val DarkExtendedColors = HahoExtendedColors(
    isDark = true,
    background = AppleDarkBackground,
    cardSurface = AppleDarkCardSurface,
    elevatedSurface = AppleDarkElevatedSurface,
    recessedWell = AppleDarkRecessedSurface,
    cardBorder = AppleDarkHairline,
    strongBorder = AppleDarkStrongBorder,
    textPrimary = AppleDarkTextPrimary,
    textSecondary = AppleDarkTextSecondary,
    textMuted = AppleDarkTextMuted,
    accent = AppleDarkBlue,
    onAccent = AppleDarkOnBlue,
    accentContainer = AppleDarkBlueTint,
    onAccentContainer = AppleDarkOnBlueTint,
    success = AppleDarkGreen,
    successContainer = AppleDarkGreenTint,
    newBadge = AppleDarkNewBlue,
    newBadgeContainer = AppleDarkNewBlueTint,
    betaAmber = AppleDarkAmber,
    betaAmberContainer = AppleDarkAmberTint,
    danger = AppleDarkRed,
    dangerContainer = AppleDarkRedTint,
    highContrastButton = AppleDarkBlue,
    onHighContrastButton = AppleDarkOnBlue
)

private val HahoLightColorScheme = lightColorScheme(
    primary = AppleLightBlue,
    onPrimary = AppleLightOnBlue,
    primaryContainer = AppleLightBlueTint,
    onPrimaryContainer = AppleLightOnBlueTint,
    secondary = AppleLightGreen,
    onSecondary = AppleLightOnBlue,
    secondaryContainer = AppleLightElevatedSurface,
    onSecondaryContainer = AppleLightTextPrimary,
    tertiary = AppleLightAmber,
    onTertiary = AppleLightOnBlue,
    background = AppleLightBackground,
    onBackground = AppleLightTextPrimary,
    surface = AppleLightCardSurface,
    onSurface = AppleLightTextPrimary,
    surfaceVariant = AppleLightElevatedSurface,
    onSurfaceVariant = AppleLightTextSecondary,
    surfaceContainerLowest = AppleLightCardSurface,
    surfaceContainerLow = AppleLightBackground,
    surfaceContainer = AppleLightCardSurface,
    surfaceContainerHigh = AppleLightElevatedSurface,
    surfaceContainerHighest = AppleLightRecessedSurface,
    outline = AppleLightHairline,
    outlineVariant = AppleLightHairline,
    error = AppleLightRed,
    onError = AppleLightOnBlue,
    errorContainer = AppleLightRedTint,
    onErrorContainer = AppleLightRed
)

private val HahoDarkColorScheme = darkColorScheme(
    primary = AppleDarkBlue,
    onPrimary = AppleDarkOnBlue,
    primaryContainer = AppleDarkBlueTint,
    onPrimaryContainer = AppleDarkOnBlueTint,
    secondary = AppleDarkGreen,
    onSecondary = AppleDarkOnBlue,
    secondaryContainer = AppleDarkElevatedSurface,
    onSecondaryContainer = AppleDarkTextPrimary,
    tertiary = AppleDarkAmber,
    onTertiary = AppleDarkOnBlue,
    background = AppleDarkBackground,
    onBackground = AppleDarkTextPrimary,
    surface = AppleDarkCardSurface,
    onSurface = AppleDarkTextPrimary,
    surfaceVariant = AppleDarkElevatedSurface,
    onSurfaceVariant = AppleDarkTextSecondary,
    surfaceContainerLowest = AppleDarkBackground,
    surfaceContainerLow = AppleDarkRecessedSurface,
    surfaceContainer = AppleDarkCardSurface,
    surfaceContainerHigh = AppleDarkElevatedSurface,
    surfaceContainerHighest = AppleDarkElevatedSurface,
    outline = AppleDarkHairline,
    outlineVariant = AppleDarkHairline,
    error = AppleDarkRed,
    onError = AppleDarkOnBlue,
    errorContainer = AppleDarkRedTint,
    onErrorContainer = AppleDarkRed
)

private val HahoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

val LocalHahoColors = staticCompositionLocalOf { LightExtendedColors }

object HahoTheme {
    val colors: HahoExtendedColors
        @Composable get() = LocalHahoColors.current
}

@Composable
fun HahoStoreTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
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

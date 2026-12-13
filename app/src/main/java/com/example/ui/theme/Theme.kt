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
    val glassSurface: Color,
    val elevatedSurface: Color,
    val cardBorder: Color,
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
    background = ObsidianBackground,
    cardSurface = ObsidianGlassSurface,
    glassSurface = ObsidianGlassSurface.copy(alpha = 0.76f),
    elevatedSurface = ObsidianElevatedSurface,
    cardBorder = ObsidianBorder,
    textPrimary = ObsidianTextPrimary,
    textSecondary = ObsidianTextSecondary,
    textMuted = ObsidianTextMuted,
    accent = ObsidianAccent,
    onAccent = ObsidianOnAccent,
    accentContainer = ObsidianAccentContainer,
    onAccentContainer = ObsidianOnAccentContainer,
    success = ObsidianSuccess,
    successContainer = ObsidianSuccessContainer,
    newBadge = ObsidianNewCyan,
    newBadgeContainer = ObsidianNewCyanContainer,
    betaAmber = ObsidianAmber,
    betaAmberContainer = ObsidianAmberContainer,
    danger = ObsidianDanger,
    dangerContainer = ObsidianDangerContainer,
    highContrastButton = ObsidianHighContrastButton,
    onHighContrastButton = ObsidianOnHighContrastButton
)

private val LightExtendedColors = HahoExtendedColors(
    isDark = false,
    background = LightBackground,
    cardSurface = LightGlassSurface,
    glassSurface = LightGlassSurface.copy(alpha = 0.80f),
    elevatedSurface = LightElevatedSurface,
    cardBorder = LightBorder,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textMuted = LightTextMuted,
    accent = LightAccent,
    onAccent = LightOnAccent,
    accentContainer = LightAccentContainer,
    onAccentContainer = LightOnAccentContainer,
    success = LightSuccess,
    successContainer = LightSuccessContainer,
    newBadge = LightNewCyan,
    newBadgeContainer = LightNewCyanContainer,
    betaAmber = LightAmber,
    betaAmberContainer = LightAmberContainer,
    danger = LightDanger,
    dangerContainer = LightDangerContainer,
    highContrastButton = LightHighContrastButton,
    onHighContrastButton = LightOnHighContrastButton
)

private val HahoDarkColorScheme = darkColorScheme(
    primary = ObsidianAccent,
    onPrimary = ObsidianOnAccent,
    primaryContainer = ObsidianAccentContainer,
    onPrimaryContainer = ObsidianOnAccentContainer,
    secondary = ObsidianSuccess,
    onSecondary = ObsidianOnAccent,
    secondaryContainer = ObsidianElevatedSurface,
    onSecondaryContainer = ObsidianTextPrimary,
    tertiary = ObsidianAmber,
    onTertiary = ObsidianOnAccent,
    background = ObsidianBackground,
    onBackground = ObsidianTextPrimary,
    surface = ObsidianGlassSurface,
    onSurface = ObsidianTextPrimary,
    surfaceVariant = ObsidianElevatedSurface,
    onSurfaceVariant = ObsidianTextSecondary,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = ObsidianGlassSurface,
    surfaceContainer = ObsidianGlassSurface,
    surfaceContainerHigh = ObsidianElevatedSurface,
    surfaceContainerHighest = ObsidianElevatedSurface,
    outline = ObsidianBorder,
    outlineVariant = ObsidianBorder,
    error = ObsidianDanger,
    onError = ObsidianOnAccent,
    errorContainer = ObsidianDangerContainer,
    onErrorContainer = ObsidianDanger
)

private val HahoLightColorScheme = lightColorScheme(
    primary = LightAccent,
    onPrimary = LightOnAccent,
    primaryContainer = LightAccentContainer,
    onPrimaryContainer = LightOnAccentContainer,
    secondary = LightSuccess,
    onSecondary = LightOnAccent,
    secondaryContainer = LightElevatedSurface,
    onSecondaryContainer = LightTextPrimary,
    tertiary = LightAmber,
    onTertiary = LightOnAccent,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightGlassSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightElevatedSurface,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = LightBackground,
    surfaceContainerLow = LightGlassSurface,
    surfaceContainer = LightGlassSurface,
    surfaceContainerHigh = LightElevatedSurface,
    surfaceContainerHighest = LightElevatedSurface,
    outline = LightBorder,
    outlineVariant = LightBorder,
    error = LightDanger,
    onError = LightOnAccent,
    errorContainer = LightDangerContainer,
    onErrorContainer = LightDanger
)

private val HahoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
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

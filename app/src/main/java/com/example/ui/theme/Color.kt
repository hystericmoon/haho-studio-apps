package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Apple Minimalist — Light Mode (iOS System Grouped Light, WCAG AA >= 4.5:1)
val AppleLightBackground = Color(0xFFF2F2F7)
val AppleLightCardSurface = Color(0xFFFFFFFF)
val AppleLightElevatedSurface = Color(0xFFEEEEF3)
val AppleLightRecessedSurface = Color(0xFFE5E5EA)
val AppleLightHairline = Color(0xFFE5E5EA)
val AppleLightStrongBorder = Color(0xFFD1D1D6)
val AppleLightTextPrimary = Color(0xFF1C1C1E)
val AppleLightTextSecondary = Color(0xFF5A5A60)
val AppleLightTextMuted = Color(0xFF6E6E73)
val AppleLightBlue = Color(0xFF007AFF)
val AppleLightOnBlue = Color(0xFFFFFFFF)
val AppleLightBlueTint = Color(0xFFEAF3FF)
val AppleLightOnBlueTint = Color(0xFF0062CC)
val AppleLightGreen = Color(0xFF1F7A38)
val AppleLightGreenTint = Color(0xFFE7F6EB)
val AppleLightNewBlue = Color(0xFF0066CC)
val AppleLightNewBlueTint = Color(0xFFEAF3FF)
val AppleLightAmber = Color(0xFFA85500)
val AppleLightAmberTint = Color(0xFFFFF2E2)
val AppleLightRed = Color(0xFFD70015)
val AppleLightRedTint = Color(0xFFFFECEF)

// Apple Minimalist — Dark Mode (iOS System Grouped Dark / OLED Black, WCAG AA >= 4.5:1)
val AppleDarkBackground = Color(0xFF000000)
val AppleDarkCardSurface = Color(0xFF1C1C1E)
val AppleDarkElevatedSurface = Color(0xFF2C2C2E)
val AppleDarkRecessedSurface = Color(0xFF121214)
val AppleDarkHairline = Color(0xFF2C2C2E)
val AppleDarkStrongBorder = Color(0xFF3A3A3C)
val AppleDarkTextPrimary = Color(0xFFF5F5F7)
val AppleDarkTextSecondary = Color(0xFFAEAEB2)
val AppleDarkTextMuted = Color(0xFF8E8E93)
val AppleDarkBlue = Color(0xFF0A84FF)
val AppleDarkOnBlue = Color(0xFFFFFFFF)
val AppleDarkBlueTint = Color(0xFF132842)
val AppleDarkOnBlueTint = Color(0xFF64B0FF)
val AppleDarkGreen = Color(0xFF30D158)
val AppleDarkGreenTint = Color(0xFF122C1B)
val AppleDarkNewBlue = Color(0xFF64D2FF)
val AppleDarkNewBlueTint = Color(0xFF122A36)
val AppleDarkAmber = Color(0xFFFF9F0A)
val AppleDarkAmberTint = Color(0xFF33220A)
val AppleDarkRed = Color(0xFFFF453A)
val AppleDarkRedTint = Color(0xFF361414)

fun parseAccentHex(hex: String, fallback: Color = AppleLightBlue): Color {
    return try {
        val cleaned = hex.trim().removePrefix("#")
        val colorInt = cleaned.toLong(16)
        when (cleaned.length) {
            6 -> Color(colorInt or 0xFF000000L)
            8 -> Color(colorInt)
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}

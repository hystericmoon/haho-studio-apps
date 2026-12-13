package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Dark Slate-Obsidian Palette (Primary Design System)
val ObsidianBackground = Color(0xFF0B0E14)
val ObsidianCardSurface = Color(0xFF131822)
val ObsidianElevatedSurface = Color(0xFF1B2230)
val ObsidianBorder = Color(0xFF263042)
val ObsidianTextPrimary = Color(0xFFF1F5F9)
val ObsidianTextSecondary = Color(0xFF94A3B8)
val ObsidianTextMuted = Color(0xFF64748B)
val ObsidianAccent = Color(0xFF6C9BFF)
val ObsidianOnAccent = Color(0xFF081020)
val ObsidianAccentContainer = Color(0xFF1A2947)
val ObsidianOnAccentContainer = Color(0xFFD6E4FF)
val ObsidianSuccess = Color(0xFF34D399)
val ObsidianSuccessContainer = Color(0xFF102A23)
val ObsidianAmber = Color(0xFFFBBF24)
val ObsidianAmberContainer = Color(0xFF2D2310)
val ObsidianDanger = Color(0xFFF87171)
val ObsidianDangerContainer = Color(0xFF2F1519)
val ObsidianHighContrastButton = Color(0xFFF1F5F9)
val ObsidianOnHighContrastButton = Color(0xFF0B0E14)

// Clean Light Palette
val LightBackground = Color(0xFFF4F6FA)
val LightCardSurface = Color(0xFFFFFFFF)
val LightElevatedSurface = Color(0xFFEAF0F8)
val LightBorder = Color(0xFFD6DFEC)
val LightTextPrimary = Color(0xFF0F172A)
val LightTextSecondary = Color(0xFF475569)
val LightTextMuted = Color(0xFF64748B)
val LightAccent = Color(0xFF356DF3)
val LightOnAccent = Color(0xFFFFFFFF)
val LightAccentContainer = Color(0xFFDFE9FF)
val LightOnAccentContainer = Color(0xFF132E6E)
val LightSuccess = Color(0xFF0D9468)
val LightSuccessContainer = Color(0xFFD8F6EA)
val LightAmber = Color(0xFFB45309)
val LightAmberContainer = Color(0xFFFEF3C7)
val LightDanger = Color(0xFFDC2626)
val LightDangerContainer = Color(0xFFFEE2E2)
val LightHighContrastButton = Color(0xFF0F172A)
val LightOnHighContrastButton = Color(0xFFFFFFFF)

fun parseAccentHex(hex: String, fallback: Color = ObsidianAccent): Color {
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

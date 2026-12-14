package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Dark Obsidian + Liquid Glass Palette (Default)
val ObsidianBackground = Color(0xFF08090D)
val ObsidianGlassSurface = Color(0xFF161922)
val ObsidianElevatedSurface = Color(0xFF1D2230)
val ObsidianBorder = Color(0xFF2A3142)
val ObsidianTextPrimary = Color(0xFFF4F7FC)
val ObsidianTextSecondary = Color(0xFFAAB8CC)
val ObsidianTextMuted = Color(0xFF8B99B0)
val ObsidianAccent = Color(0xFF6C9BFF)
val ObsidianOnAccent = Color(0xFF071022)
val ObsidianAccentContainer = Color(0xFF1A2A4A)
val ObsidianOnAccentContainer = Color(0xFFDCE8FF)
val ObsidianSuccess = Color(0xFF34D399)
val ObsidianSuccessContainer = Color(0xFF0F2D24)
val ObsidianNewCyan = Color(0xFF2DD4BF)
val ObsidianNewCyanContainer = Color(0xFF102E2C)
val ObsidianAmber = Color(0xFFFBBF24)
val ObsidianAmberContainer = Color(0xFF302410)
val ObsidianDanger = Color(0xFFF87171)
val ObsidianDangerContainer = Color(0xFF33161B)
val ObsidianHighContrastButton = Color(0xFFF4F7FC)
val ObsidianOnHighContrastButton = Color(0xFF08090D)

// Crisp Bright + Milky Liquid Glass Light Palette
val LightBackground = Color(0xFFF2F4F8)
val LightGlassSurface = Color(0xFFFFFFFF)
val LightElevatedSurface = Color(0xFFE7ECF5)
val LightBorder = Color(0xFFD3DCEB)
val LightTextPrimary = Color(0xFF0D1321)
val LightTextSecondary = Color(0xFF3E4C63)
val LightTextMuted = Color(0xFF516077)
val LightAccent = Color(0xFF2D64F0)
val LightOnAccent = Color(0xFFFFFFFF)
val LightAccentContainer = Color(0xFFDCE7FF)
val LightOnAccentContainer = Color(0xFF122C6B)
val LightSuccess = Color(0xFF0B8A61)
val LightSuccessContainer = Color(0xFFD6F6EA)
val LightNewCyan = Color(0xFF0F766E)
val LightNewCyanContainer = Color(0xFFCCFBF1)
val LightAmber = Color(0xFFB45309)
val LightAmberContainer = Color(0xFFFEF3C7)
val LightDanger = Color(0xFFDC2626)
val LightDangerContainer = Color(0xFFFEE2E2)
val LightHighContrastButton = Color(0xFF0D1321)
val LightOnHighContrastButton = Color(0xFFFFFFFF)

// Ambient Chromatic Glow Orbs
val DarkOrbPrimary = Color(0xFF5386FF)
val DarkOrbSecondary = Color(0xFF9F7AEA)
val DarkOrbTertiary = Color(0xFF2DD4BF)

val LightOrbPrimary = Color(0xFF93C5FD)
val LightOrbSecondary = Color(0xFFD8B4FE)
val LightOrbTertiary = Color(0xFF99F6E4)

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

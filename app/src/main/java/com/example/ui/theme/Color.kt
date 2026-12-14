package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Pocket Instrument — Dark Mode: Anodized Graphite Chassis
val GraphiteBackground = Color(0xFF111214)
val GraphiteFaceplate = Color(0xFF191B1E)
val GraphiteDeck = Color(0xFF22252A)
val GraphiteRecessed = Color(0xFF0B0C0E)
val GraphiteSeam = Color(0xFF2E323A)
val GraphiteStrongRim = Color(0xFF474C57)
val GraphiteInkPrimary = Color(0xFFF4F1EA)
val GraphiteInkSecondary = Color(0xFFB5B2AA)
val GraphiteInkMuted = Color(0xFF8C8A83)
val GraphiteSafetyOrange = Color(0xFFFF521B)
val GraphiteOnSafetyOrange = Color(0xFF0E0F11)
val GraphiteOrangeWell = Color(0xFF331910)
val GraphiteOnOrangeWell = Color(0xFFFFB59A)
val GraphiteSignalGreen = Color(0xFF2ED47A)
val GraphiteSignalGreenWell = Color(0xFF10281C)
val GraphiteSignalCyan = Color(0xFF38BDF8)
val GraphiteSignalCyanWell = Color(0xFF102634)
val GraphiteCautionOchre = Color(0xFFF5B82E)
val GraphiteCautionOchreWell = Color(0xFF2E240E)
val GraphiteStopRed = Color(0xFFFF4D5A)
val GraphiteStopRedWell = Color(0xFF331418)
val GraphiteKeycapHighContrast = Color(0xFFF4F1EA)
val GraphiteOnKeycapHighContrast = Color(0xFF111214)

// Pocket Instrument — Light Mode: Braun Ceramic / Warm Bone Chassis
val BoneBackground = Color(0xFFE7E4DB)
val BoneFaceplate = Color(0xFFF5F3EC)
val BoneDeck = Color(0xFFDDD9CE)
val BoneRecessed = Color(0xFFD2CEC2)
val BoneSeam = Color(0xFFC2BEB2)
val BoneStrongRim = Color(0xFF16171A)
val BoneInkPrimary = Color(0xFF141517)
val BoneInkSecondary = Color(0xFF46453F)
val BoneInkMuted = Color(0xFF5D5B54)
val BoneSafetyOrange = Color(0xFFE04300)
val BoneOnSafetyOrange = Color(0xFFFFFFFF)
val BoneOrangeWell = Color(0xFFFCE2D6)
val BoneOnOrangeWell = Color(0xFF7B2200)
val BoneSignalGreen = Color(0xFF0B7A4B)
val BoneSignalGreenWell = Color(0xFFD5F1E3)
val BoneSignalCyan = Color(0xFF0A5CA8)
val BoneSignalCyanWell = Color(0xFFD9EAFA)
val BoneCautionOchre = Color(0xFF945700)
val BoneCautionOchreWell = Color(0xFFF8E6BE)
val BoneStopRed = Color(0xFFC41D29)
val BoneStopRedWell = Color(0xFFFBDCE0)
val BoneKeycapHighContrast = Color(0xFF141517)
val BoneOnKeycapHighContrast = Color(0xFFF5F3EC)

fun parseAccentHex(hex: String, fallback: Color = GraphiteSafetyOrange): Color {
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

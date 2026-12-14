package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.FaceRetouchingOff
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.data.model.AppEntry
import com.example.ui.theme.HahoTheme
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.parseAccentHex

/**
 * Clean Apple App Store squircle icon with subtle hairline contour
 * and crisp white glyph over a refined tone-on-tone gradient.
 */
@Composable
fun AppIconBadge(
    app: AppEntry,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    cornerRadius: Dp = 14.dp
) {
    val isDark = HahoTheme.colors.isDark
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val accent = remember(app.accentHex) { parseAccentHex(app.accentHex) }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .border(
                width = 0.5.dp,
                color = if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (app.iconUrl.isNotBlank()) {
            SubcomposeAsyncImage(
                model = app.iconUrl,
                contentDescription = "${app.name} icon",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    CleanGlyphIcon(app = app, accent = accent, size = size)
                },
                error = {
                    CleanGlyphIcon(app = app, accent = accent, size = size)
                }
            )
        } else {
            CleanGlyphIcon(app = app, accent = accent, size = size)
        }
    }
}

@Composable
private fun CleanGlyphIcon(
    app: AppEntry,
    accent: Color,
    size: Dp
) {
    val topTone = lerp(accent, Color.White, 0.12f)
    val bottomTone = lerp(accent, Color.Black, 0.18f)
    val glyph = iconForAppId(app.id)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(topTone, bottomTone))
            ),
        contentAlignment = Alignment.Center
    ) {
        if (glyph != null) {
            Icon(
                imageVector = glyph,
                contentDescription = "${app.name} icon",
                tint = Color.White,
                modifier = Modifier.size(size * 0.50f)
            )
        } else {
            val monogram = app.name
                .split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("") { it.first().uppercase() }
                .ifEmpty { "H" }
            Text(
                text = monogram,
                color = Color.White,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.34f).sp
            )
        }
    }
}

private fun iconForAppId(appId: String): ImageVector? = when (appId) {
    "haho-store" -> Icons.Rounded.Storefront
    "adwam" -> Icons.Rounded.NightsStay
    "haho-learn" -> Icons.Rounded.AutoStories
    "ikhfa" -> Icons.AutoMirrored.Rounded.MenuBook
    "ufuq" -> Icons.Rounded.WbTwilight
    "hyperfragz" -> Icons.Rounded.AutoAwesome
    "samar" -> Icons.Rounded.FaceRetouchingOff
    "drive-folder-sync" -> Icons.Rounded.CloudSync
    "speed-meter" -> Icons.Rounded.Speed
    "slicemark" -> Icons.Rounded.ContentCut
    "cellar" -> Icons.Rounded.Devices
    "haho-video-downloader" -> Icons.Rounded.DownloadForOffline
    "whittle" -> Icons.Rounded.CleaningServices
    "fontainer" -> Icons.Rounded.FontDownload
    "crust" -> Icons.Rounded.GridView
    else -> null
}

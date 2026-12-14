package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import com.example.ui.theme.BricolageGrotesqueFontFamily
import com.example.ui.theme.HahoTheme
import com.example.ui.theme.parseAccentHex

/**
 * Pocket Instrument Cartridge Icon — matte anodized housing with crisp machined border
 * and flat high-contrast geometric glyph + accent registration dot.
 */
@Composable
fun AppIconBadge(
    app: AppEntry,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    cornerRadius: Dp = 10.dp
) {
    val colors = HahoTheme.colors
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val accent = remember(app.accentHex) { parseAccentHex(app.accentHex) }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(if (colors.isDark) Color(0xFF101215) else Color(0xFF1C1E22))
            .border(
                width = 1.25.dp,
                color = if (colors.isDark) colors.strongBorder else Color(0xFF141517),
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
                    HardwareCartridgeFallback(app = app, accent = accent, size = size)
                },
                error = {
                    HardwareCartridgeFallback(app = app, accent = accent, size = size)
                }
            )
        } else {
            HardwareCartridgeFallback(app = app, accent = accent, size = size)
        }
    }
}

@Composable
private fun HardwareCartridgeFallback(
    app: AppEntry,
    accent: Color,
    size: Dp
) {
    val bodyColor = lerp(accent, Color(0xFF14161A), 0.78f)
    val glyphTint = lerp(accent, Color(0xFFF5F3EC), 0.52f)
    val glyph = iconForAppId(app.id)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bodyColor)
    ) {
        // Signature miniature accent LED indicator at top-right corner of the cartridge
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(5.dp)
                .size(5.dp)
                .clip(CircleShape)
                .background(accent)
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (glyph != null) {
                Icon(
                    imageVector = glyph,
                    contentDescription = "${app.name} icon",
                    tint = glyphTint,
                    modifier = Modifier.size(size * 0.48f)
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
                    color = glyphTint,
                    fontFamily = BricolageGrotesqueFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.34f).sp
                )
            }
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

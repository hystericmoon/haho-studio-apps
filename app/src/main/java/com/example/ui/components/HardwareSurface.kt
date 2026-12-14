package com.example.ui.components

import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.HahoTheme

/**
 * Pocket Instrument motion & hardware surface primitives.
 * Zero glass, zero blur — pure matte anodized aluminum, warm ceramic,
 * machined bevels, recessed LCD wells, and mechanical keycap travel.
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val scale = runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        }.getOrDefault(1f)
        scale == 0f
    }
}

fun <T> hardwareSpring(reducedMotion: Boolean = false): AnimationSpec<T> =
    if (reducedMotion) {
        snap()
    } else {
        spring(
            dampingRatio = 0.72f,
            stiffness = 680f
        )
    }

@Immutable
class HahoHaptics(
    private val haptic: HapticFeedback,
    private val view: android.view.View
) {
    fun tap() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun selection() {
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }

    fun success() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
}

@Composable
fun rememberHahoHaptics(): HahoHaptics {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    return remember(haptic, view) { HahoHaptics(haptic, view) }
}

/**
 * Matte Pocket Instrument chassis background with micro-perforated dot-matrix grille
 * (Braun / Teenage Engineering speaker-grid texture) and zero blurry orbs.
 */
@Composable
fun PocketChassisBackground(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = HahoTheme.colors
    val dotColor = if (isDark) {
        Color.White.copy(alpha = 0.045f)
    } else {
        Color.Black.copy(alpha = 0.065f)
    }
    val crossHairColor = if (isDark) {
        Color.White.copy(alpha = 0.025f)
    } else {
        Color.Black.copy(alpha = 0.035f)
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        val pitch = 20.dp.toPx()
        val dotRadius = 0.85.dp.toPx()

        var y = pitch
        while (y < size.height) {
            var x = pitch
            while (x < size.width) {
                drawCircle(
                    color = dotColor,
                    radius = dotRadius,
                    center = Offset(x, y)
                )
                x += pitch
            }
            y += pitch
        }

        // Subtle vertical architectural registration rule on left & right margins
        val margin = 16.dp.toPx()
        drawLine(
            color = crossHairColor,
            start = Offset(margin, 0f),
            end = Offset(margin, size.height),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = crossHairColor,
            start = Offset(size.width - margin, 0f),
            end = Offset(size.width - margin, size.height),
            strokeWidth = 1.dp.toPx()
        )
    }
}

/**
 * Solid machined hardware module card / faceplate:
 * Crisp 12dp corner radius, matte faceplate surface, 1px top milled highlight,
 * 1.25dp outer seam, and hard physical bottom lip (zero soft blur shadow).
 */
fun Modifier.hardwareModule(
    cornerRadius: Dp = 12.dp,
    surfaceColor: Color? = null,
    borderColor: Color? = null,
    lipDepth: Dp = 3.dp
): Modifier = composed {
    val colors = HahoTheme.colors
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val fill = surfaceColor ?: colors.cardSurface
    val border = borderColor ?: colors.cardBorder
    val lipColor = if (colors.isDark) {
        Color(0xFF070809)
    } else {
        lerp(colors.cardBorder, Color.Black, 0.22f)
    }
    val topBevel = if (colors.isDark) {
        Color.White.copy(alpha = 0.07f)
    } else {
        Color.White.copy(alpha = 0.85f)
    }

    this
        .drawBehind {
            if (lipDepth > 0.dp) {
                val r = cornerRadius.toPx()
                val depthPx = lipDepth.toPx()
                drawRoundRect(
                    color = lipColor,
                    topLeft = Offset(0f, depthPx),
                    size = Size(size.width, size.height),
                    cornerRadius = CornerRadius(r, r)
                )
            }
        }
        .clip(shape)
        .background(fill)
        .drawWithContent {
            drawContent()
            // Top milled edge catch-light (1px crisp machined chamfer)
            val inset = cornerRadius.toPx() * 0.4f
            drawLine(
                color = topBevel,
                start = Offset(inset, 1f),
                end = Offset(size.width - inset, 1f),
                strokeWidth = 1.2.dp.toPx()
            )
        }
        .border(width = 1.25.dp, color = border, shape = shape)
}

/**
 * Recessed matte LCD / slot well for search fields, SHA-256 readouts, and selector tracks.
 */
fun Modifier.recessedWell(
    cornerRadius: Dp = 10.dp,
    fillColor: Color? = null,
    borderColor: Color? = null
): Modifier = composed {
    val colors = HahoTheme.colors
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val fill = fillColor ?: colors.recessedWell
    val border = borderColor ?: colors.cardBorder
    val innerShadow = if (colors.isDark) {
        Color.Black.copy(alpha = 0.55f)
    } else {
        Color.Black.copy(alpha = 0.10f)
    }

    this
        .clip(shape)
        .background(fill)
        .drawWithContent {
            drawContent()
            // Subtle top inner recess shade
            drawRect(
                color = innerShadow,
                topLeft = Offset.Zero,
                size = Size(size.width, 2.dp.toPx())
            )
        }
        .border(width = 1.dp, color = border, shape = shape)
}

/**
 * Mechanical keycap press feedback: physically depresses downward along Y axis
 * like a real hardware switch, with snappy spring recovery + optional haptic click.
 */
fun Modifier.tactilePress(
    enabled: Boolean = true,
    travelDp: Dp = 2.5.dp,
    role: Role? = null,
    hapticOnClick: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptics = rememberHahoHaptics()
    val reducedMotion = rememberReducedMotion()
    val offsetY by animateDpAsState(
        targetValue = if (isPressed && enabled) travelDp else 0.dp,
        animationSpec = if (reducedMotion) snap() else spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = 950f
        ),
        label = "keycap_travel"
    )

    this
        .graphicsLayer {
            translationY = offsetY.toPx()
        }
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = ripple(bounded = true),
            role = role,
            onClick = {
                if (hapticOnClick) haptics.tap()
                onClick()
            }
        )
}

/**
 * Tactile hardware keycap container with physical 3D underside lip that compresses on press.
 */
@Composable
fun TactileKeycap(
    onClick: () -> Unit,
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    lipColor: Color = lerp(containerColor, Color.Black, 0.36f),
    cornerRadius: Dp = 8.dp,
    lipDepth: Dp = 3.dp,
    enabled: Boolean = true,
    role: Role = Role.Button,
    hapticOnClick: Boolean = true,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptics = rememberHahoHaptics()
    val reducedMotion = rememberReducedMotion()
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }

    val travelY by animateDpAsState(
        targetValue = if (isPressed && enabled) lipDepth else 0.dp,
        animationSpec = if (reducedMotion) snap() else spring(
            dampingRatio = 0.8f,
            stiffness = 1000f
        ),
        label = "tactile_keycap_press"
    )
    val topBevel = Color.White.copy(alpha = 0.24f)

    Box(
        modifier = modifier
            .padding(bottom = lipDepth)
            .drawBehind {
                val r = cornerRadius.toPx()
                val depthPx = lipDepth.toPx()
                drawRoundRect(
                    color = lipColor,
                    topLeft = Offset(0f, depthPx),
                    size = Size(size.width, size.height),
                    cornerRadius = CornerRadius(r, r)
                )
            }
            .graphicsLayer {
                translationY = travelY.toPx()
            }
            .clip(shape)
            .background(containerColor)
            .drawWithContent {
                drawContent()
                val inset = cornerRadius.toPx() * 0.4f
                drawLine(
                    color = topBevel,
                    start = Offset(inset, 1.dp.toPx()),
                    end = Offset(size.width - inset, 1.dp.toPx()),
                    strokeWidth = 1.dp.toPx()
                )
            }
            .border(width = 1.25.dp, color = borderColor, shape = shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                role = role,
                onClick = {
                    if (hapticOnClick) haptics.tap()
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

/**
 * Recessed hardware LED status pip.
 */
@Composable
fun HardwareLedDot(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 7.dp,
    active: Boolean = true
) {
    val colors = HahoTheme.colors
    val bezel = if (colors.isDark) Color(0xFF060708) else colors.cardBorder
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(if (active) color else colors.textMuted.copy(alpha = 0.3f))
            .border(1.dp, bezel, CircleShape)
    )
}

/**
 * Knurled hardware grip bar for Bottom Sheets (3 precision machined grooves).
 */
@Composable
fun HardwareSheetGrip(
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = HahoTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 0.dp, bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(accentColor)
        )
        Column(
            modifier = Modifier.padding(top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            repeat(2) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(2.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(colors.strongBorder.copy(alpha = if (colors.isDark) 0.7f else 0.45f))
                )
            }
        }
    }
}

/**
 * Mechanical segmented LED progress bar (8 crisp rectangular blocks) for APK downloads.
 */
@Composable
fun SegmentedLedProgressBar(
    progress: Float,
    activeColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
    segments: Int = 8,
    barHeight: Dp = 8.dp
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 500f),
        label = "led_meter"
    )
    val litCount = (animated * segments).toInt().coerceIn(0, segments)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until segments) {
            val isLit = i < litCount || (animated > 0.01f && i == 0)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(barHeight)
                    .clip(RoundedCornerShape(1.5.dp))
                    .background(if (isLit) activeColor else trackColor)
            )
        }
    }
}

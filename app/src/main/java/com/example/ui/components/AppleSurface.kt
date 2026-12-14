package com.example.ui.components

import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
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
 * Clean Apple Minimalist motion, haptic, and surface primitives.
 * Pure calm flat surfaces, whisper-thin hairlines, gentle spring press feedback,
 * and iconic App Store circular download ring.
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

fun <T> appleSpring(reducedMotion: Boolean = false): AnimationSpec<T> =
    if (reducedMotion) {
        snap()
    } else {
        spring(
            dampingRatio = 0.84f,
            stiffness = 520f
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
 * Pure, calm, noise-free Apple grouped canvas background.
 */
@Composable
fun CleanCanvasBackground(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(HahoTheme.colors.background)
    )
}

/**
 * Crisp minimalist Apple card container:
 * Solid white (Light) or elevated graphite (Dark), continuous 20dp corners,
 * whisper-subtle ambient lift in Light mode and 0.5dp hairline in Dark mode.
 */
fun Modifier.appleCard(
    cornerRadius: Dp = 20.dp,
    surfaceColor: Color? = null,
    borderColor: Color? = null,
    elevation: Dp = 1.dp
): Modifier = composed {
    val colors = HahoTheme.colors
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val fill = surfaceColor ?: colors.cardSurface
    val hairline = borderColor ?: colors.cardBorder

    this
        .then(
            if (!colors.isDark && elevation > 0.dp) {
                Modifier.shadow(
                    elevation = elevation,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = 0.06f),
                    spotColor = Color.Black.copy(alpha = 0.06f)
                )
            } else {
                Modifier
            }
        )
        .clip(shape)
        .background(fill)
        .border(
            width = if (colors.isDark) 0.75.dp else 0.5.dp,
            color = hairline.copy(alpha = if (colors.isDark) 0.7f else 0.8f),
            shape = shape
        )
}

/**
 * Silky-smooth iOS subtle scale-on-press modifier with optional haptic tap.
 */
fun Modifier.appleClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.975f,
    role: Role? = null,
    hapticOnClick: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptics = rememberHahoHaptics()
    val reducedMotion = rememberReducedMotion()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = appleSpring(reducedMotion = reducedMotion),
        label = "apple_press_scale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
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
 * Minimalist centered capsule handle for iOS-style bottom sheets.
 */
@Composable
fun AppleSheetHandle(
    modifier: Modifier = Modifier
) {
    val colors = HahoTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(4.5.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(colors.strongBorder)
        )
    }
}

/**
 * Iconic Apple App Store circular progress ring with crisp centered stop square.
 */
@Composable
fun AppleDownloadRing(
    progress: Float,
    ringSize: Dp = 30.dp,
    strokeWidth: Dp = 2.5.dp,
    modifier: Modifier = Modifier
) {
    val colors = HahoTheme.colors
    val trackColor = colors.accent.copy(alpha = 0.18f)
    val progressColor = colors.accent

    Box(
        modifier = modifier
            .size(ringSize)
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(ringSize)) {
            val strokePx = strokeWidth.toPx()
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Icon(
            imageVector = Icons.Rounded.Stop,
            contentDescription = null,
            tint = progressColor,
            modifier = Modifier.size(ringSize * 0.42f)
        )
    }
}

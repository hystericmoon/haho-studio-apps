package com.example.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DarkOrbPrimary
import com.example.ui.theme.DarkOrbSecondary
import com.example.ui.theme.DarkOrbTertiary
import com.example.ui.theme.HahoTheme
import com.example.ui.theme.LightBackground
import com.example.ui.theme.LightGlassSurface
import com.example.ui.theme.LightOrbPrimary
import com.example.ui.theme.LightOrbSecondary
import com.example.ui.theme.LightOrbTertiary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianGlassSurface

/**
 * Reusable Liquid Glass optical modifier inspired by liquidglass.onemorethink.dev.
 * Layers a diffused shadow, smoked/milky translucent glass fill, subtle inner dome sheen,
 * and a directional specular rim border (bright top-left fading into cool/accent bottom-right).
 */
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(28.dp),
    isDark: Boolean? = null,
    tintColor: Color? = null,
    surfaceAlpha: Float? = null,
    accentRim: Color? = null,
    shadowElevation: Dp = 12.dp,
    borderWidth: Dp = 1.dp,
    highlightIntensity: Float = 1f
): Modifier = composed {
    val themeColors = HahoTheme.colors
    val dark = isDark ?: themeColors.isDark

    val baseFill = tintColor ?: if (dark) ObsidianGlassSurface else LightGlassSurface
    val alpha = surfaceAlpha ?: if (dark) 0.76f else 0.80f
    val glassFill = baseFill.copy(alpha = alpha)

    val topLeftSpecular = if (dark) {
        Color.White.copy(alpha = (0.24f * highlightIntensity).coerceIn(0f, 1f))
    } else {
        Color.White.copy(alpha = (0.94f * highlightIntensity).coerceIn(0f, 1f))
    }
    val midRim = if (dark) {
        Color.White.copy(alpha = (0.07f * highlightIntensity).coerceIn(0f, 1f))
    } else {
        Color(0xFFCBD5E1).copy(alpha = (0.48f * highlightIntensity).coerceIn(0f, 1f))
    }
    val bottomRightRim = accentRim?.copy(alpha = if (dark) 0.28f else 0.34f)
        ?: if (dark) {
            themeColors.accent.copy(alpha = 0.20f)
        } else {
            Color(0xFF94A3B8).copy(alpha = 0.34f)
        }

    val domeTopHighlight = if (dark) {
        Color.White.copy(alpha = (0.085f * highlightIntensity).coerceIn(0f, 1f))
    } else {
        Color.White.copy(alpha = (0.42f * highlightIntensity).coerceIn(0f, 1f))
    }
    val domeBottomGlow = (accentRim ?: themeColors.accent).copy(
        alpha = if (dark) 0.045f * highlightIntensity else 0.03f * highlightIntensity
    )

    val ambientShadow = if (dark) Color.Black.copy(alpha = 0.55f) else Color(0xFF1E293B).copy(alpha = 0.14f)
    val spotShadow = if (dark) {
        (accentRim ?: Color.Black).copy(alpha = 0.35f)
    } else {
        Color(0xFF1E293B).copy(alpha = 0.12f)
    }

    this
        .shadow(
            elevation = shadowElevation,
            shape = shape,
            clip = false,
            ambientColor = ambientShadow,
            spotColor = spotShadow
        )
        .clip(shape)
        .background(glassFill)
        .drawWithContent {
            // Subtle inner optical dome highlight sheen before foreground content
            drawRect(
                brush = Brush.verticalGradient(
                    0f to domeTopHighlight,
                    0.42f to Color.Transparent,
                    1f to domeBottomGlow
                )
            )
            drawContent()
        }
        .border(
            width = borderWidth,
            brush = Brush.linearGradient(
                0.0f to topLeftSpecular,
                0.45f to midRim,
                1.0f to bottomRightRim
            ),
            shape = shape
        )
}

/**
 * Frosted glass background canvas with architectural grid and 3 chromatic ambient glow orbs.
 * On Android 12+ (API 31+), RenderEffect blur is applied exclusively to the background orbs layer
 * so foreground text, icons, and glass rims stay razor sharp.
 */
@Composable
fun LiquidGlassCanvasBackground(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val baseColor = if (isDark) ObsidianBackground else LightBackground
    val orb1 = if (isDark) DarkOrbPrimary else LightOrbPrimary
    val orb2 = if (isDark) DarkOrbSecondary else LightOrbSecondary
    val orb3 = if (isDark) DarkOrbTertiary else LightOrbTertiary
    val gridColor = if (isDark) {
        Color.White.copy(alpha = 0.036f)
    } else {
        Color(0xFF1E293B).copy(alpha = 0.045f)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseColor)
    ) {
        // Layer 1: Dedicated soft chromatic glow orbs (blurred with RenderEffect on API 31+)
        val orbBlurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Modifier.blur(radius = 52.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
        } else {
            Modifier
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(orbBlurModifier)
        ) {
            val w = size.width
            val h = size.height

            // Orb 1: Top-left cobalt/indigo glow
            val c1 = Offset(w * 0.14f, h * 0.10f)
            val r1 = w * 0.68f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        orb1.copy(alpha = if (isDark) 0.28f else 0.42f),
                        orb1.copy(alpha = if (isDark) 0.10f else 0.16f),
                        Color.Transparent
                    ),
                    center = c1,
                    radius = r1
                ),
                radius = r1,
                center = c1
            )

            // Orb 2: Mid-right orchid/violet glow
            val c2 = Offset(w * 0.90f, h * 0.34f)
            val r2 = w * 0.62f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        orb2.copy(alpha = if (isDark) 0.22f else 0.36f),
                        orb2.copy(alpha = if (isDark) 0.07f else 0.12f),
                        Color.Transparent
                    ),
                    center = c2,
                    radius = r2
                ),
                radius = r2,
                center = c2
            )

            // Orb 3: Bottom-center/left emerald/teal glow behind floating nav pill
            val c3 = Offset(w * 0.32f, h * 0.90f)
            val r3 = w * 0.72f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        orb3.copy(alpha = if (isDark) 0.22f else 0.38f),
                        orb3.copy(alpha = if (isDark) 0.07f else 0.14f),
                        Color.Transparent
                    ),
                    center = c3,
                    radius = r3
                ),
                radius = r3,
                center = c3
            )
        }

        // Layer 2: Crisp subtle architectural grid (never blurred)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stepPx = 28.dp.toPx()
            val strokePx = 0.75.dp.toPx()

            var x = 0f
            while (x <= size.width) {
                drawLine(
                    color = gridColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = strokePx
                )
                x += stepPx
            }
            var y = 0f
            while (y <= size.height) {
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = strokePx
                )
                y += stepPx
            }
        }
    }
}

/**
 * Checks Android's system "Remove animations" accessibility preference (ANIMATOR_DURATION_SCALE == 0).
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = androidx.compose.ui.platform.LocalContext.current
    return remember(context) {
        try {
            android.provider.Settings.Global.getFloat(
                context.contentResolver,
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        } catch (_: Exception) {
            false
        }
    }
}

/**
 * Spring press-swell clickable modifier (dampingRatio = 0.65f, stiffness = 420f)
 * with Material ripple feedback, optional tactile haptic click, and reduced-motion support.
 */
fun Modifier.springClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.96f,
    role: Role? = Role.Button,
    hapticOnClick: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val reducedMotion = rememberReducedMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !reducedMotion) pressedScale else 1f,
        animationSpec = if (reducedMotion) {
            androidx.compose.animation.core.snap()
        } else {
            spring(
                dampingRatio = 0.65f,
                stiffness = 420f
            )
        },
        label = "spring_press_scale"
    )
    val haptics = rememberHahoHaptics()

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = ripple(),
            enabled = enabled,
            role = role,
            onClick = {
                if (hapticOnClick) haptics.tap()
                onClick()
            }
        )
}

class HahoHaptics(
    private val haptic: androidx.compose.ui.hapticfeedback.HapticFeedback,
    private val view: android.view.View
) {
    fun tap() {
        val performed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            view.performHapticFeedback(HapticFeedbackConstants.TEXT_HANDLE_MOVE)
        } else {
            false
        }
        if (!performed) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    fun selection() {
        val performed = view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        if (!performed) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    fun success() {
        val performed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
        } else {
            false
        }
        if (!performed) {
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
 * Reusable spring spec for Material 3 Expressive sliding optical lens and pill transitions.
 */
fun <T> expressiveSpring(reducedMotion: Boolean = false): androidx.compose.animation.core.FiniteAnimationSpec<T> =
    if (reducedMotion) {
        androidx.compose.animation.core.snap()
    } else {
        spring(
            dampingRatio = 0.65f,
            stiffness = 420f
        )
    }

fun <T> gentleExpressiveSpring(reducedMotion: Boolean = false): androidx.compose.animation.core.FiniteAnimationSpec<T> =
    if (reducedMotion) {
        androidx.compose.animation.core.snap()
    } else {
        spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = 380f
        )
    }

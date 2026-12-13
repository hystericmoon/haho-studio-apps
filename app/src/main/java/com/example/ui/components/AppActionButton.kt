package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppInstallState
import com.example.data.model.StoreAppItem
import com.example.ui.theme.HahoTheme
import com.example.ui.theme.tabular
import kotlin.math.roundToInt

@Composable
fun AppActionButton(
    item: StoreAppItem,
    onInstallOrUpdate: () -> Unit,
    onOpen: () -> Unit,
    onCancel: () -> Unit,
    onOpenLinks: () -> Unit,
    modifier: Modifier = Modifier,
    fullWidth: Boolean = false
) {
    val colors = HahoTheme.colors
    val state = item.installState
    val pillHeight = if (fullWidth) 48.dp else 36.dp
    val pillShape = RoundedCornerShape(percent = 50)
    val baseSizeModifier = if (fullWidth) {
        modifier.fillMaxWidth().height(pillHeight)
    } else {
        modifier
            .defaultMinSize(minWidth = 88.dp, minHeight = 48.dp)
            .widthIn(min = 88.dp)
    }

    Box(
        modifier = baseSizeModifier,
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = state,
            transitionSpec = {
                fadeIn(animationSpec = tween(160)) togetherWith fadeOut(animationSpec = tween(120))
            },
            label = "cta_state_${item.entry.id}"
        ) { installState ->
            when (installState) {
                is AppInstallState.Downloading -> {
                    val animatedProgress by animateFloatAsState(
                        targetValue = installState.progress.coerceIn(0f, 1f),
                        animationSpec = tween(durationMillis = 120),
                        label = "download_progress"
                    )
                    val percent = (animatedProgress * 100f).roundToInt()
                    val cancelCd = stringResource(R.string.cd_cancel_download)

                    Surface(
                        shape = pillShape,
                        color = colors.accentContainer,
                        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier.widthIn(min = 88.dp))
                            .height(pillHeight)
                            .clip(pillShape)
                            .semantics { contentDescription = "$cancelCd $percent%" }
                            .clickable(role = Role.Button, onClick = onCancel)
                            .testTag("cta_cancel_${item.entry.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            DownloadRingWithStop(
                                progress = animatedProgress,
                                trackColor = colors.accent.copy(alpha = 0.22f),
                                progressColor = colors.accent,
                                stopColor = colors.onAccentContainer,
                                ringSize = if (fullWidth) 26.dp else 22.dp
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = if (fullWidth) "Downloading $percent%" else "$percent%",
                                style = MaterialTheme.typography.labelLarge.tabular(),
                                color = colors.onAccentContainer,
                                maxLines = 1
                            )
                        }
                    }
                }

                AppInstallState.Queued -> {
                    Surface(
                        shape = pillShape,
                        color = colors.elevatedSurface,
                        border = BorderStroke(1.dp, colors.cardBorder),
                        modifier = Modifier
                            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier.widthIn(min = 88.dp))
                            .height(pillHeight)
                            .clip(pillShape)
                            .clickable(role = Role.Button, onClick = onCancel)
                            .testTag("cta_queued_${item.entry.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = stringResource(R.string.cta_queued),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }

                AppInstallState.Verifying,
                AppInstallState.Installing -> {
                    val label = if (installState == AppInstallState.Verifying) {
                        stringResource(R.string.cta_verifying)
                    } else {
                        stringResource(R.string.cta_installing)
                    }
                    Surface(
                        shape = pillShape,
                        color = colors.elevatedSurface,
                        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier.widthIn(min = 88.dp))
                            .height(pillHeight)
                            .testTag("cta_busy_${item.entry.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = colors.accent
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = if (fullWidth) 14.sp else 12.sp
                                ),
                                color = colors.textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }

                is AppInstallState.Error -> {
                    PillActionSurface(
                        text = stringResource(R.string.cta_retry),
                        containerColor = colors.dangerContainer,
                        contentColor = colors.danger,
                        borderColor = colors.danger.copy(alpha = 0.45f),
                        height = pillHeight,
                        fullWidth = fullWidth,
                        testTag = "cta_retry_${item.entry.id}",
                        onClick = onInstallOrUpdate
                    )
                }

                AppInstallState.Idle,
                is AppInstallState.Installed -> {
                    when {
                        item.entry.isDesktopOnly -> {
                            Surface(
                                shape = pillShape,
                                color = colors.elevatedSurface,
                                border = BorderStroke(1.dp, colors.cardBorder),
                                modifier = Modifier
                                    .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier.widthIn(min = 88.dp))
                                    .height(pillHeight)
                                    .clip(pillShape)
                                    .clickable(role = Role.Button, onClick = onOpenLinks)
                                    .testTag("cta_links_${item.entry.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Link,
                                        contentDescription = null,
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = stringResource(R.string.cta_links),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.textPrimary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        item.hasUpdate -> {
                            PillActionSurface(
                                text = stringResource(R.string.cta_update),
                                containerColor = colors.highContrastButton,
                                contentColor = colors.onHighContrastButton,
                                borderColor = null,
                                height = pillHeight,
                                fullWidth = fullWidth,
                                testTag = "cta_update_${item.entry.id}",
                                onClick = onInstallOrUpdate
                            )
                        }

                        item.isInstalled -> {
                            PillActionSurface(
                                text = stringResource(R.string.cta_open),
                                containerColor = colors.elevatedSurface,
                                contentColor = colors.textPrimary,
                                borderColor = colors.cardBorder,
                                height = pillHeight,
                                fullWidth = fullWidth,
                                testTag = "cta_open_${item.entry.id}",
                                onClick = onOpen
                            )
                        }

                        else -> {
                            PillActionSurface(
                                text = stringResource(R.string.cta_install),
                                containerColor = colors.accent,
                                contentColor = colors.onAccent,
                                borderColor = null,
                                height = pillHeight,
                                fullWidth = fullWidth,
                                testTag = "cta_install_${item.entry.id}",
                                onClick = onInstallOrUpdate
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PillActionSurface(
    text: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color?,
    height: androidx.compose.ui.unit.Dp,
    fullWidth: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(percent = 50)
    Surface(
        shape = shape,
        color = containerColor,
        border = borderColor?.let { BorderStroke(1.dp, it) },
        modifier = Modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier.widthIn(min = 88.dp))
            .height(height)
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (fullWidth) 14.sp else 13.sp
                ),
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DownloadRingWithStop(
    progress: Float,
    trackColor: Color,
    progressColor: Color,
    stopColor: Color,
    ringSize: androidx.compose.ui.unit.Dp
) {
    Box(
        modifier = Modifier
            .size(ringSize)
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(ringSize)) {
            val stroke = 2.5.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Icon(
            imageVector = Icons.Rounded.Stop,
            contentDescription = null,
            tint = stopColor,
            modifier = Modifier.size(ringSize * 0.46f)
        )
    }
}

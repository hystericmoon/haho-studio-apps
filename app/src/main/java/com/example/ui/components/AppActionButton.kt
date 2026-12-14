package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppInstallState
import com.example.data.model.StoreAppItem
import com.example.ui.theme.HahoTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.tabular
import kotlin.math.roundToInt

/**
 * Pocket Instrument Tactile Keycap Action Button.
 * Physical beveled push-switches for Install / Update / Open / Links,
 * and a recessed segmented LED progress meter + square Stop switch during downloads.
 */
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
    val keycapHeight = if (fullWidth) 48.dp else 38.dp
    val baseSizeModifier = if (fullWidth) {
        modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
    } else {
        modifier
            .defaultMinSize(minWidth = 92.dp, minHeight = 48.dp)
            .widthIn(min = 92.dp)
    }

    Box(
        modifier = baseSizeModifier,
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = state,
            transitionSpec = {
                fadeIn(animationSpec = tween(140)) togetherWith fadeOut(animationSpec = tween(100))
            },
            label = "keycap_state_${item.entry.id}"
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

                    Box(
                        modifier = Modifier
                            .then(
                                if (fullWidth) Modifier.fillMaxWidth()
                                else Modifier.widthIn(min = 96.dp, max = 114.dp)
                            )
                            .height(keycapHeight)
                            .recessedWell(
                                cornerRadius = 8.dp,
                                fillColor = colors.recessedWell,
                                borderColor = colors.accent
                            )
                            .semantics { contentDescription = "$cancelCd $percent%" }
                            .tactilePress(travelDp = 1.5.dp, role = Role.Button, onClick = onCancel)
                            .padding(horizontal = if (fullWidth) 14.dp else 8.dp)
                            .testTag("cta_cancel_${item.entry.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (fullWidth) {
                                        Text(
                                            text = "LOADING APK",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            color = colors.textMuted
                                        )
                                    }
                                    Text(
                                        text = "${percent}%",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (fullWidth) 11.5.sp else 10.5.sp,
                                        color = colors.accent,
                                        maxLines = 1
                                    )
                                }
                                SegmentedLedProgressBar(
                                    progress = animatedProgress,
                                    activeColor = colors.accent,
                                    trackColor = colors.cardBorder.copy(alpha = 0.6f),
                                    segments = if (fullWidth) 16 else 6,
                                    barHeight = if (fullWidth) 7.dp else 5.dp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            // Tactile Stop square cap
                            Box(
                                modifier = Modifier
                                    .size(if (fullWidth) 26.dp else 22.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(colors.dangerContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Stop,
                                    contentDescription = null,
                                    tint = colors.danger,
                                    modifier = Modifier.size(if (fullWidth) 15.dp else 13.dp)
                                )
                            }
                        }
                    }
                }

                AppInstallState.Queued -> {
                    Box(
                        modifier = Modifier
                            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier.widthIn(min = 92.dp))
                            .height(keycapHeight)
                            .recessedWell(
                                cornerRadius = 8.dp,
                                fillColor = colors.recessedWell,
                                borderColor = colors.cardBorder
                            )
                            .tactilePress(travelDp = 1.5.dp, role = Role.Button, onClick = onCancel)
                            .padding(horizontal = 10.dp)
                            .testTag("cta_queued_${item.entry.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = colors.betaAmber,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(R.string.cta_queued).uppercase(),
                                style = MaterialTheme.typography.labelSmall.tabular().copy(
                                    fontWeight = FontWeight.Bold
                                ),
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
                    Box(
                        modifier = Modifier
                            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier.widthIn(min = 92.dp))
                            .height(keycapHeight)
                            .recessedWell(
                                cornerRadius = 8.dp,
                                fillColor = colors.recessedWell,
                                borderColor = colors.accent.copy(alpha = 0.7f)
                            )
                            .padding(horizontal = 10.dp)
                            .testTag("cta_busy_${item.entry.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(13.dp),
                                strokeWidth = 2.dp,
                                color = colors.accent
                            )
                            Text(
                                text = label.uppercase(),
                                style = MaterialTheme.typography.labelSmall.tabular().copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (fullWidth) 12.sp else 10.5.sp
                                ),
                                color = colors.textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }

                is AppInstallState.Error -> {
                    HardwareActionKeycap(
                        text = stringResource(R.string.cta_retry).uppercase(),
                        containerColor = colors.dangerContainer,
                        contentColor = colors.danger,
                        borderColor = colors.danger,
                        height = keycapHeight,
                        fullWidth = fullWidth,
                        testTag = "cta_retry_${item.entry.id}",
                        onClick = onInstallOrUpdate
                    )
                }

                AppInstallState.Idle,
                is AppInstallState.Installed -> {
                    when {
                        item.entry.isDesktopOnly -> {
                            TactileKeycap(
                                onClick = onOpenLinks,
                                containerColor = colors.elevatedSurface,
                                borderColor = colors.strongBorder.copy(alpha = if (colors.isDark) 0.8f else 0.45f),
                                lipColor = if (colors.isDark) Color(0xFF0A0B0D) else colors.cardBorder,
                                modifier = Modifier
                                    .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier.widthIn(min = 92.dp))
                                    .height(keycapHeight)
                                    .testTag("cta_links_${item.entry.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Link,
                                        contentDescription = null,
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = stringResource(R.string.cta_links).uppercase(),
                                        style = MaterialTheme.typography.labelSmall.tabular().copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = if (fullWidth) 12.5.sp else 11.sp
                                        ),
                                        color = colors.textPrimary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        item.hasUpdate -> {
                            HardwareActionKeycap(
                                text = stringResource(R.string.cta_update).uppercase(),
                                containerColor = colors.highContrastButton,
                                contentColor = colors.onHighContrastButton,
                                borderColor = colors.highContrastButton,
                                height = keycapHeight,
                                fullWidth = fullWidth,
                                testTag = "cta_update_${item.entry.id}",
                                onClick = onInstallOrUpdate
                            )
                        }

                        item.isInstalled -> {
                            HardwareActionKeycap(
                                text = stringResource(R.string.cta_open).uppercase(),
                                containerColor = colors.elevatedSurface,
                                contentColor = colors.textPrimary,
                                borderColor = colors.strongBorder.copy(alpha = if (colors.isDark) 0.85f else 0.55f),
                                height = keycapHeight,
                                fullWidth = fullWidth,
                                testTag = "cta_open_${item.entry.id}",
                                onClick = onOpen
                            )
                        }

                        else -> {
                            HardwareActionKeycap(
                                text = stringResource(R.string.cta_install).uppercase(),
                                containerColor = colors.accent,
                                contentColor = colors.onAccent,
                                borderColor = lerp(colors.accent, Color.Black, 0.25f),
                                height = keycapHeight,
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
private fun HardwareActionKeycap(
    text: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    height: Dp,
    fullWidth: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val isDark = HahoTheme.colors.isDark
    val lip = lerp(containerColor, Color.Black, if (isDark) 0.48f else 0.35f)
    TactileKeycap(
        onClick = onClick,
        containerColor = containerColor,
        borderColor = borderColor,
        lipColor = lip,
        cornerRadius = 8.dp,
        lipDepth = 3.dp,
        modifier = Modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier.widthIn(min = 92.dp))
            .height(height)
            .testTag(testTag)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.tabular().copy(
                fontWeight = FontWeight.Bold,
                fontSize = if (fullWidth) 13.sp else 11.5.sp,
                letterSpacing = 0.6.sp
            ),
            color = contentColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 14.dp)
        )
    }
}

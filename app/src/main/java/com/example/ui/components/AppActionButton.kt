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
import com.example.ui.theme.tabular
import kotlin.math.roundToInt

/**
 * Apple App Store-inspired minimalist capsule CTA & circular download ring.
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
    val pillHeight = if (fullWidth) 48.dp else 34.dp
    val pillShape = RoundedCornerShape(percent = 50)
    val baseSizeModifier = if (fullWidth) {
        modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
    } else {
        modifier
            .defaultMinSize(minWidth = 80.dp, minHeight = 48.dp)
            .widthIn(min = 80.dp)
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

                    if (fullWidth) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(pillHeight)
                                .clip(pillShape)
                                .background(colors.accentContainer)
                                .semantics { contentDescription = "$cancelCd $percent%" }
                                .appleClickable(role = Role.Button, onClick = onCancel)
                                .testTag("cta_cancel_${item.entry.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AppleDownloadRing(
                                    progress = animatedProgress,
                                    ringSize = 24.dp,
                                    strokeWidth = 2.5.dp
                                )
                                Text(
                                    text = "Downloading $percent%",
                                    style = MaterialTheme.typography.labelLarge.tabular().copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.5.sp
                                    ),
                                    color = colors.onAccentContainer,
                                    maxLines = 1
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .height(pillHeight)
                                .clip(pillShape)
                                .background(colors.accentContainer)
                                .semantics { contentDescription = "$cancelCd $percent%" }
                                .appleClickable(role = Role.Button, onClick = onCancel)
                                .padding(horizontal = 10.dp)
                                .testTag("cta_cancel_${item.entry.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AppleDownloadRing(
                                    progress = animatedProgress,
                                    ringSize = 20.dp,
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = "$percent%",
                                    style = MaterialTheme.typography.labelMedium.tabular().copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = colors.onAccentContainer,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                AppInstallState.Queued -> {
                    Box(
                        modifier = Modifier
                            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier.widthIn(min = 80.dp))
                            .height(pillHeight)
                            .clip(pillShape)
                            .background(colors.elevatedSurface)
                            .appleClickable(role = Role.Button, onClick = onCancel)
                            .padding(horizontal = 12.dp)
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
                                tint = colors.textSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(R.string.cta_queued),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = if (fullWidth) 14.5.sp else 13.sp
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
                            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier.widthIn(min = 80.dp))
                            .height(pillHeight)
                            .clip(pillShape)
                            .background(colors.elevatedSurface)
                            .padding(horizontal = 12.dp)
                            .testTag("cta_busy_${item.entry.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = colors.accent
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = if (fullWidth) 14.5.sp else 12.5.sp
                                ),
                                color = colors.textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }

                is AppInstallState.Error -> {
                    AppleCapsuleButton(
                        text = stringResource(R.string.cta_retry),
                        containerColor = colors.dangerContainer,
                        contentColor = colors.danger,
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
                            Box(
                                modifier = Modifier
                                    .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier.widthIn(min = 80.dp))
                                    .height(pillHeight)
                                    .clip(pillShape)
                                    .background(colors.elevatedSurface)
                                    .appleClickable(role = Role.Button, onClick = onOpenLinks)
                                    .padding(horizontal = 14.dp)
                                    .testTag("cta_links_${item.entry.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Link,
                                        contentDescription = null,
                                        tint = colors.accent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = stringResource(R.string.cta_links),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontSize = if (fullWidth) 15.sp else 13.5.sp
                                        ),
                                        color = colors.accent,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        item.hasUpdate -> {
                            AppleCapsuleButton(
                                text = stringResource(R.string.cta_update),
                                containerColor = colors.accent,
                                contentColor = colors.onAccent,
                                height = pillHeight,
                                fullWidth = fullWidth,
                                testTag = "cta_update_${item.entry.id}",
                                onClick = onInstallOrUpdate
                            )
                        }

                        item.isInstalled -> {
                            AppleCapsuleButton(
                                text = stringResource(R.string.cta_open),
                                containerColor = colors.elevatedSurface,
                                contentColor = colors.accent,
                                height = pillHeight,
                                fullWidth = fullWidth,
                                testTag = "cta_open_${item.entry.id}",
                                onClick = onOpen
                            )
                        }

                        else -> {
                            AppleCapsuleButton(
                                text = stringResource(R.string.cta_install),
                                containerColor = if (fullWidth) colors.accent else colors.accentContainer,
                                contentColor = if (fullWidth) colors.onAccent else colors.onAccentContainer,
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
private fun AppleCapsuleButton(
    text: String,
    containerColor: Color,
    contentColor: Color,
    height: Dp,
    fullWidth: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(percent = 50)
    Box(
        modifier = Modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier.widthIn(min = 80.dp))
            .height(height)
            .clip(shape)
            .background(containerColor)
            .appleClickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.tabular().copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = if (fullWidth) 15.sp else 13.5.sp
            ),
            color = contentColor,
            maxLines = 1
        )
    }
}

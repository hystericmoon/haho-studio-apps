package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppInstallState
import com.example.data.model.CatalogFormatters
import com.example.data.model.StoreAppItem
import com.example.ui.theme.HahoTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.parseAccentHex
import com.example.ui.theme.tabular

/**
 * Pocket Instrument Modular App Card.
 * Matte machined faceplate with numbered index rail (01..15), cartridge icon,
 * monospace version/status stamps, physical tactile keycap CTA, and technical footer.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppStoreCard(
    item: StoreAppItem,
    onCardClick: () -> Unit,
    onInstallOrUpdate: () -> Unit,
    onOpen: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    indexNumber: Int? = null,
    showExpandableChangelog: Boolean = false
) {
    val colors = HahoTheme.colors
    val app = item.entry
    val accent = remember(app.accentHex) { parseAccentHex(app.accentHex) }
    var changelogExpanded by rememberSaveable(app.id) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 3.dp)
            .hardwareModule(
                cornerRadius = 12.dp,
                surfaceColor = colors.cardSurface,
                borderColor = if (item.hasUpdate) colors.strongBorder else colors.cardBorder,
                lipDepth = 3.dp
            )
            .tactilePress(
                travelDp = 1.5.dp,
                role = Role.Button,
                hapticOnClick = false,
                onClick = onCardClick
            )
            .testTag("app_card_${app.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            // MICRO-INDEX HARDWARE HEADER RAIL: 01 · CATEGORY · LED PIP
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (indexNumber != null) {
                        Text(
                            text = indexNumber.toString().padStart(2, '0'),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            color = colors.accent
                        )
                    }
                    Text(
                        text = app.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            letterSpacing = 0.8.sp
                        ),
                        color = colors.textMuted,
                        maxLines = 1
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (item.hasUpdate) {
                        Text(
                            text = "UPD",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            color = colors.accent
                        )
                    } else if (item.isInstalled) {
                        Text(
                            text = "INST",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            color = colors.success
                        )
                    }
                    HardwareLedDot(
                        color = when {
                            item.hasUpdate -> colors.accent
                            item.isInstalled -> colors.success
                            else -> accent
                        },
                        size = 6.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // TOP ZONE: 52dp cartridge icon | App Name + Version/New/Beta stamps | Tactile Keycap CTA
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIconBadge(
                    app = app,
                    size = 50.dp,
                    cornerRadius = 10.dp
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = app.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.5.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val versionLabel = if (showExpandableChangelog && item.installed != null && app.android != null) {
                            "v${item.installed.versionName}→v${app.android.versionName}"
                        } else {
                            app.displayVersion
                        }
                        if (versionLabel.isNotBlank()) {
                            VersionPill(
                                text = versionLabel,
                                highlight = item.hasUpdate
                            )
                        }
                        if (app.isPrerelease) {
                            BetaPill()
                        } else if (app.isNewRelease && !showExpandableChangelog) {
                            NewReleasePill()
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                AppActionButton(
                    item = item,
                    onInstallOrUpdate = onInstallOrUpdate,
                    onOpen = onOpen,
                    onCancel = onCancel,
                    onOpenLinks = onCardClick
                )
            }

            // Inline persistent error feedback so users know why an install failed before tapping Retry
            val errorState = item.installState as? AppInstallState.Error
            AnimatedVisibility(
                visible = errorState != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                if (errorState != null) {
                    InlineInstallErrorBanner(
                        message = errorState.message,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // BOTTOM ZONE: Full-width uncut 1–2 line tagline + machined divider + spec footer
            Text(
                text = app.tagline,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            HorizontalDivider(
                color = colors.cardBorder,
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(9.dp))

            val distinctPlatforms = remember(app.id, app.platforms) {
                app.platforms
                    .map { CatalogFormatters.formatPlatformLabel(it) }
                    .distinct()
            }
            val sizeText = remember(app.android?.sizeBytes) {
                app.android?.let { CatalogFormatters.formatBytes(it.sizeBytes) }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    distinctPlatforms.forEach { platformLabel ->
                        PlatformBadge(label = platformLabel)
                    }
                }

                if (sizeText != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = sizeText.uppercase(),
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = colors.textMuted,
                        maxLines = 1
                    )
                }
            }

            // Optional expandable "What's new" section for Pending Updates cards
            val changelog = app.android?.changelog.orEmpty()
            if (showExpandableChangelog && changelog.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(
                    color = colors.cardBorder,
                    thickness = 1.dp
                )
                val haptics = rememberHahoHaptics()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .clickable {
                            haptics.selection()
                            changelogExpanded = !changelogExpanded
                        }
                        .padding(top = 9.dp, bottom = 2.dp)
                        .testTag("changelog_toggle_${app.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.section_whats_new).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        ),
                        color = colors.accent
                    )
                    Icon(
                        imageVector = if (changelogExpanded) {
                            Icons.Rounded.ExpandLess
                        } else {
                            Icons.Rounded.ExpandMore
                        },
                        contentDescription = stringResource(R.string.cd_expand_changelog),
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp)
                    )
                }

                AnimatedVisibility(
                    visible = changelogExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Text(
                        text = changelog,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun InlineInstallErrorBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    val colors = HahoTheme.colors
    val shape = RoundedCornerShape(8.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.dangerContainer)
            .border(1.25.dp, colors.danger, shape)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = colors.danger,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = colors.danger,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun AppStoreCardSkeleton(modifier: Modifier = Modifier) {
    val colors = HahoTheme.colors
    val blockColor = colors.elevatedSurface
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 3.dp)
            .hardwareModule(
                cornerRadius = 12.dp,
                surfaceColor = colors.cardSurface,
                borderColor = colors.cardBorder,
                lipDepth = 2.dp
            )
            .padding(14.dp)
            .testTag("store_skeleton_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .width(72.dp)
                        .height(10.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(blockColor)
                )
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(blockColor)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(blockColor)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.58f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(blockColor)
                    )
                    Box(
                        modifier = Modifier
                            .width(64.dp)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(blockColor)
                    )
                }
                Box(
                    modifier = Modifier
                        .width(92.dp)
                        .height(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(blockColor)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.90f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(blockColor)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(blockColor)
            )
        }
    }
}

@Composable
fun VersionPill(
    text: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    val colors = HahoTheme.colors
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (highlight) colors.accentContainer else colors.recessedWell)
            .border(
                width = 1.dp,
                color = if (highlight) colors.accent else colors.cardBorder,
                shape = shape
            )
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall.tabular().copy(
                fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
                fontSize = 10.sp
            ),
            color = if (highlight) colors.onAccentContainer else colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun NewReleasePill(modifier: Modifier = Modifier) {
    val colors = HahoTheme.colors
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(colors.newBadgeContainer)
            .border(width = 1.dp, color = colors.newBadge, shape = shape)
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .testTag("badge_new")
    ) {
        Text(
            text = stringResource(R.string.badge_new).uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            ),
            color = colors.newBadge,
            maxLines = 1
        )
    }
}

@Composable
fun BetaPill(modifier: Modifier = Modifier) {
    val colors = HahoTheme.colors
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(colors.betaAmberContainer)
            .border(width = 1.dp, color = colors.betaAmber, shape = shape)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = stringResource(R.string.badge_beta).uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            ),
            color = colors.betaAmber,
            maxLines = 1
        )
    }
}

@Composable
fun PlatformBadge(
    label: String,
    modifier: Modifier = Modifier
) {
    val colors = HahoTheme.colors
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(colors.elevatedSurface)
            .border(width = 1.dp, color = colors.cardBorder, shape = shape)
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.5.sp,
                letterSpacing = 0.4.sp
            ),
            color = colors.textSecondary,
            maxLines = 1
        )
    }
}

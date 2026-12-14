package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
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
import com.example.ui.theme.tabular

/**
 * Clean minimalist Apple App Store card:
 * Generous negative space, 56dp squircle icon, crisp hierarchy, quiet metadata,
 * and iconic capsule CTA without any visual clutter.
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
    showExpandableChangelog: Boolean = false
) {
    val colors = HahoTheme.colors
    val app = item.entry
    var changelogExpanded by rememberSaveable(app.id) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .appleCard(cornerRadius = 20.dp, elevation = 1.dp)
            .appleClickable(
                pressedScale = 0.985f,
                role = Role.Button,
                hapticOnClick = false,
                onClick = onCardClick
            )
            .testTag("app_card_${app.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // TOP ZONE: 56dp squircle icon | Title + Version/New/Beta | Apple capsule CTA
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIconBadge(
                    app = app,
                    size = 56.dp,
                    cornerRadius = 14.dp
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = app.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.5.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colors.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val versionLabel = if (showExpandableChangelog && item.installed != null && app.android != null) {
                            "v${item.installed.versionName} → v${app.android.versionName}"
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

            // Persistent inline error message if install/checksum fails
            val errorState = item.installState as? AppInstallState.Error
            AnimatedVisibility(
                visible = errorState != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                if (errorState != null) {
                    InlineInstallErrorBanner(
                        message = errorState.message,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // BOTTOM ZONE: Clean uncut 1–2 line tagline + quiet platform & size caption
            Text(
                text = app.tagline,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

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
                Text(
                    text = distinctPlatforms.joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (sizeText != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = sizeText,
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = colors.textMuted,
                        maxLines = 1
                    )
                }
            }

            // Optional expandable "What's new" section for Pending Updates cards
            val changelog = app.android?.changelog.orEmpty()
            if (showExpandableChangelog && changelog.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(
                    color = colors.cardBorder,
                    thickness = 0.5.dp
                )
                val haptics = rememberHahoHaptics()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.selection()
                            changelogExpanded = !changelogExpanded
                        }
                        .padding(top = 10.dp, bottom = 2.dp)
                        .testTag("changelog_toggle_${app.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.section_whats_new),
                        style = MaterialTheme.typography.labelLarge,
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
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.dangerContainer)
            .padding(horizontal = 12.dp, vertical = 9.dp),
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
            .appleCard(cornerRadius = 20.dp, elevation = 0.dp)
            .padding(16.dp)
            .testTag("store_skeleton_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(blockColor)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(blockColor)
                    )
                    Box(
                        modifier = Modifier
                            .width(56.dp)
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(blockColor)
                    )
                }
                Box(
                    modifier = Modifier
                        .width(80.dp)
                        .height(34.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(blockColor)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(blockColor)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.45f)
                    .height(11.dp)
                    .clip(RoundedCornerShape(5.dp))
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
    if (highlight) {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(colors.accentContainer)
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.tabular().copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = colors.onAccentContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    } else {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = colors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = modifier.padding(vertical = 2.dp)
        )
    }
}

@Composable
fun NewReleasePill(modifier: Modifier = Modifier) {
    val colors = HahoTheme.colors
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(colors.newBadgeContainer)
            .padding(horizontal = 7.dp, vertical = 2.dp)
            .testTag("badge_new")
    ) {
        Text(
            text = stringResource(R.string.badge_new),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = colors.newBadge,
            maxLines = 1
        )
    }
}

@Composable
fun BetaPill(modifier: Modifier = Modifier) {
    val colors = HahoTheme.colors
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(colors.betaAmberContainer)
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = stringResource(R.string.badge_beta),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = colors.betaAmber,
            maxLines = 1
        )
    }
}

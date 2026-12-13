package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CatalogFormatters
import com.example.data.model.StoreAppItem
import com.example.ui.theme.HahoTheme
import com.example.ui.theme.tabular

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
    val cardShape = RoundedCornerShape(18.dp)
    val app = item.entry
    var changelogExpanded by rememberSaveable(app.id) { mutableStateOf(false) }

    Surface(
        shape = cardShape,
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable(onClick = onCardClick)
            .testTag("app_card_${app.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // TOP ZONE: Icon | Name + Version/Beta pills | Stateful CTA pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIconBadge(
                    app = app,
                    size = 52.dp,
                    cornerRadius = 14.dp
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = app.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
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

            // BOTTOM ZONE: Full-width tagline + platform badges & file size
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = app.tagline,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp
                ),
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
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    distinctPlatforms.forEach { platformLabel ->
                        PlatformBadge(label = platformLabel)
                    }
                }

                if (sizeText != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = sizeText,
                        style = MaterialTheme.typography.labelMedium.tabular(),
                        color = colors.textMuted,
                        maxLines = 1
                    )
                }
            }

            // Optional expandable "What's new" section for Pending Updates cards
            val changelog = app.android?.changelog.orEmpty()
            if (showExpandableChangelog && changelog.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = colors.cardBorder, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { changelogExpanded = !changelogExpanded }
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
fun VersionPill(
    text: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    val colors = HahoTheme.colors
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (highlight) colors.accentContainer else colors.elevatedSurface)
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = if (highlight) colors.onAccentContainer else colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun BetaPill(modifier: Modifier = Modifier) {
    val colors = HahoTheme.colors
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(colors.betaAmberContainer)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = stringResource(R.string.badge_beta),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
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
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(colors.elevatedSurface.copy(alpha = 0.85f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textMuted,
            maxLines = 1
        )
    }
}

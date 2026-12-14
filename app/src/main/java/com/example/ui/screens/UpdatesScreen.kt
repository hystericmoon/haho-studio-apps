package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.StoreAppItem
import com.example.ui.StoreUiState
import com.example.ui.components.AppActionButton
import com.example.ui.components.AppIconBadge
import com.example.ui.components.AppStoreCard
import com.example.ui.components.appleCard
import com.example.ui.components.appleClickable
import com.example.ui.theme.HahoTheme
import com.example.ui.theme.tabular

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdatesScreen(
    uiState: StoreUiState,
    onAppClick: (StoreAppItem) -> Unit,
    onInstallOrUpdate: (StoreAppItem) -> Unit,
    onUpdateAll: () -> Unit,
    onOpenApp: (StoreAppItem) -> Unit,
    onCancelInstall: (String) -> Unit,
    onCheckNow: () -> Unit,
    bottomNavClearance: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    val colors = HahoTheme.colors
    val hasSelfUpdate = uiState.selfUpdateItem != null
    val hasPendingUpdates = uiState.pendingUpdateItems.isNotEmpty()

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val columns = if (maxWidth >= 600.dp) 2 else 1

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onCheckNow,
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1040.dp)
                    .testTag("updates_list"),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = bottomNavClearance
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Self-Update Card
                uiState.selfUpdateItem?.let { selfItem ->
                    item(
                        key = "self_update_banner",
                        span = { GridItemSpan(maxLineSpan) }
                    ) {
                        SelfUpdateBannerCard(
                            item = selfItem,
                            onCardClick = { onAppClick(selfItem) },
                            onUpdate = { onInstallOrUpdate(selfItem) },
                            onOpen = { onOpenApp(selfItem) },
                            onCancel = { onCancelInstall(selfItem.entry.id) }
                        )
                    }
                }

                if (hasPendingUpdates) {
                    item(
                        key = "pending_updates_header",
                        span = { GridItemSpan(maxLineSpan) }
                    ) {
                        PendingUpdatesHeader(
                            count = uiState.pendingUpdateItems.size,
                            isRunning = uiState.isUpdateAllRunning,
                            onUpdateAll = onUpdateAll
                        )
                    }

                    items(
                        items = uiState.pendingUpdateItems,
                        key = { "pending_${it.entry.id}" }
                    ) { item ->
                        AppStoreCard(
                            item = item,
                            onCardClick = { onAppClick(item) },
                            onInstallOrUpdate = { onInstallOrUpdate(item) },
                            onOpen = { onOpenApp(item) },
                            onCancel = { onCancelInstall(item.entry.id) },
                            showExpandableChangelog = true
                        )
                    }
                } else if (!hasSelfUpdate) {
                    item(
                        key = "all_caught_up",
                        span = { GridItemSpan(maxLineSpan) }
                    ) {
                        AllCaughtUpCard(
                            isChecking = uiState.isRefreshing,
                            onCheckNow = onCheckNow
                        )
                    }
                }

                // Up to date section
                if (uiState.upToDateItems.isNotEmpty()) {
                    item(
                        key = "up_to_date_header",
                        span = { GridItemSpan(maxLineSpan) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp, top = 8.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.section_up_to_date),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "${uiState.upToDateItems.size}",
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = colors.textMuted
                            )
                        }
                    }

                    items(
                        items = uiState.upToDateItems,
                        key = { "uptodate_${it.entry.id}" }
                    ) { item ->
                        AppStoreCard(
                            item = item,
                            onCardClick = { onAppClick(item) },
                            onInstallOrUpdate = { onInstallOrUpdate(item) },
                            onOpen = { onOpenApp(item) },
                            onCancel = { onCancelInstall(item.entry.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelfUpdateBannerCard(
    item: StoreAppItem,
    onCardClick: () -> Unit,
    onUpdate: () -> Unit,
    onOpen: () -> Unit,
    onCancel: () -> Unit
) {
    val colors = HahoTheme.colors
    val targetVersion = item.entry.android?.versionName.orEmpty()
    val changelog = item.entry.android?.changelog.orEmpty()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .appleCard(
                cornerRadius = 20.dp,
                surfaceColor = colors.cardSurface,
                borderColor = colors.accent.copy(alpha = 0.35f),
                elevation = 1.dp
            )
            .appleClickable(
                pressedScale = 0.985f,
                role = Role.Button,
                hapticOnClick = false,
                onClick = onCardClick
            )
            .padding(16.dp)
            .testTag("self_update_banner_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIconBadge(
                    app = item.entry,
                    size = 52.dp,
                    cornerRadius = 13.dp
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Store Update · v$targetVersion",
                        style = MaterialTheme.typography.labelMedium.tabular().copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colors.accent
                    )
                    Text(
                        text = stringResource(R.string.self_update_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                AppActionButton(
                    item = item,
                    onInstallOrUpdate = onUpdate,
                    onOpen = onOpen,
                    onCancel = onCancel,
                    onOpenLinks = onCardClick
                )
            }

            if (changelog.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = changelog,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PendingUpdatesHeader(
    count: Int,
    isRunning: Boolean,
    onUpdateAll: () -> Unit
) {
    val colors = HahoTheme.colors
    val titleText = pluralStringResource(R.plurals.updates_available, count, count)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, top = 4.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = titleText,
            style = MaterialTheme.typography.titleMedium.tabular(),
            color = colors.textPrimary
        )

        Box(
            modifier = Modifier
                .height(34.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(if (isRunning) colors.elevatedSurface else colors.accentContainer)
                .appleClickable(
                    enabled = !isRunning,
                    role = Role.Button,
                    onClick = onUpdateAll
                )
                .padding(horizontal = 14.dp)
                .testTag("update_all_button"),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isRunning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(13.dp),
                        strokeWidth = 2.dp,
                        color = colors.accent
                    )
                }
                Text(
                    text = if (isRunning) "Updating…" else stringResource(R.string.cta_update_all),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isRunning) colors.textSecondary else colors.onAccentContainer
                )
            }
        }
    }
}

@Composable
private fun AllCaughtUpCard(
    isChecking: Boolean,
    onCheckNow: () -> Unit
) {
    val colors = HahoTheme.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .appleCard(cornerRadius = 22.dp, elevation = 1.dp)
            .testTag("all_caught_up_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(colors.successContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = colors.success,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.all_caught_up_title),
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.all_caught_up_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(colors.accentContainer)
                    .appleClickable(
                        enabled = !isChecking,
                        role = Role.Button,
                        onClick = onCheckNow
                    )
                    .padding(horizontal = 20.dp)
                    .testTag("updates_check_now_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    if (isChecking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(15.dp),
                            strokeWidth = 2.dp,
                            color = colors.onAccentContainer
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = colors.onAccentContainer,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Text(
                        text = if (isChecking) {
                            stringResource(R.string.cta_checking)
                        } else {
                            stringResource(R.string.cta_check_now)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onAccentContainer
                    )
                }
            }
        }
    }
}

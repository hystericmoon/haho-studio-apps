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
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.StoreAppItem
import com.example.ui.StoreUiState
import com.example.ui.components.AppActionButton
import com.example.ui.components.AppIconBadge
import com.example.ui.components.AppStoreCard
import com.example.ui.components.HardwareLedDot
import com.example.ui.components.TactileKeycap
import com.example.ui.components.hardwareModule
import com.example.ui.components.recessedWell
import com.example.ui.components.tactilePress
import com.example.ui.theme.HahoTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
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
                    top = 12.dp,
                    bottom = bottomNavClearance
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Self-Update Firmware Banner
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

                    itemsIndexed(
                        items = uiState.pendingUpdateItems,
                        key = { _, item -> "pending_${item.entry.id}" }
                    ) { index, item ->
                        AppStoreCard(
                            item = item,
                            indexNumber = index + 1,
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
                                .padding(top = 8.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HardwareLedDot(color = colors.success, size = 7.dp)
                            Text(
                                text = stringResource(R.string.section_up_to_date).uppercase(),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                letterSpacing = 0.7.sp,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "[${uiState.upToDateItems.size.toString().padStart(2, '0')}]",
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = colors.textMuted
                            )
                        }
                    }

                    itemsIndexed(
                        items = uiState.upToDateItems,
                        key = { _, item -> "uptodate_${item.entry.id}" }
                    ) { index, item ->
                        AppStoreCard(
                            item = item,
                            indexNumber = index + 1,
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
            .padding(bottom = 3.dp)
            .hardwareModule(
                cornerRadius = 12.dp,
                surfaceColor = colors.cardSurface,
                borderColor = colors.accent,
                lipDepth = 3.dp
            )
            .tactilePress(
                travelDp = 1.5.dp,
                role = Role.Button,
                hapticOnClick = false,
                onClick = onCardClick
            )
            .testTag("self_update_banner_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Industrial Safety-Orange top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.accent)
                    .padding(horizontal = 14.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = colors.onAccent,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "STORE FIRMWARE UPDATE",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        color = colors.onAccent
                    )
                }
                Text(
                    text = "V$targetVersion",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = colors.onAccent
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppIconBadge(
                        app = item.entry,
                        size = 46.dp,
                        cornerRadius = 9.dp
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.self_update_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (changelog.isNotBlank()) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = changelog,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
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
            .padding(top = 4.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HardwareLedDot(color = colors.accent, size = 7.dp)
            Text(
                text = titleText.uppercase(),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                letterSpacing = 0.6.sp,
                color = colors.textPrimary
            )
        }

        TactileKeycap(
            onClick = onUpdateAll,
            enabled = !isRunning,
            containerColor = if (isRunning) colors.elevatedSurface else colors.accent,
            borderColor = if (isRunning) colors.cardBorder else lerp(colors.accent, Color.Black, 0.25f),
            lipColor = if (isRunning) colors.cardBorder else lerp(colors.accent, Color.Black, 0.45f),
            cornerRadius = 8.dp,
            lipDepth = 2.5.dp,
            modifier = Modifier
                .height(38.dp)
                .testTag("update_all_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp),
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
                    text = if (isRunning) "UPDATING…" else stringResource(R.string.cta_update_all).uppercase(),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp,
                    color = if (isRunning) colors.textSecondary else colors.onAccent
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
            .padding(bottom = 3.dp)
            .hardwareModule(
                cornerRadius = 12.dp,
                surfaceColor = colors.cardSurface,
                borderColor = colors.cardBorder,
                lipDepth = 3.dp
            )
            .testTag("all_caught_up_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .recessedWell(
                        cornerRadius = 10.dp,
                        fillColor = colors.successContainer,
                        borderColor = colors.success
                    ),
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
                text = "STATUS · NOMINAL",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                color = colors.success
            )

            Spacer(modifier = Modifier.height(4.dp))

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

            Spacer(modifier = Modifier.height(18.dp))

            TactileKeycap(
                onClick = onCheckNow,
                enabled = !isChecking,
                containerColor = colors.elevatedSurface,
                borderColor = colors.strongBorder.copy(alpha = if (colors.isDark) 0.8f else 0.5f),
                lipColor = if (colors.isDark) Color(0xFF0A0B0D) else colors.cardBorder,
                modifier = Modifier
                    .height(44.dp)
                    .testTag("updates_check_now_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isChecking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(15.dp),
                            strokeWidth = 2.dp,
                            color = colors.accent
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Text(
                        text = if (isChecking) {
                            stringResource(R.string.cta_checking).uppercase()
                        } else {
                            stringResource(R.string.cta_check_now).uppercase()
                        },
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        letterSpacing = 0.6.sp,
                        color = colors.textPrimary
                    )
                }
            }
        }
    }
}

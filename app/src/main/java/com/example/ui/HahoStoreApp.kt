package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.StoreFilter
import com.example.data.model.StoreTab
import com.example.ui.components.CleanCanvasBackground
import com.example.ui.components.UnknownAppsPermissionDialog
import com.example.ui.components.appleClickable
import com.example.ui.components.rememberHahoHaptics
import com.example.ui.components.rememberReducedMotion
import com.example.ui.screens.StoreScreen
import com.example.ui.screens.UpdatesScreen
import com.example.ui.sheets.AppDetailBottomSheet
import com.example.ui.sheets.SettingsBottomSheet
import com.example.ui.theme.HahoTheme
import com.example.ui.theme.tabular

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HahoStoreApp(
    viewModel: StoreViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val colors = HahoTheme.colors
    val haptics = rememberHahoHaptics()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshSystemStatus()
    }

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.installCompletedEvents.collect {
            haptics.success()
        }
    }

    BackHandler(enabled = uiState.selectedTab == StoreTab.UPDATES) {
        viewModel.onSelectTab(StoreTab.STORE)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        CleanCanvasBackground()

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail) {
                HahoNavigationRail(
                    selectedTab = uiState.selectedTab,
                    updatesCount = uiState.totalUpdatesCount,
                    onSelectTab = { tab ->
                        if (tab != uiState.selectedTab) {
                            haptics.selection()
                            viewModel.onSelectTab(tab)
                        }
                    }
                )
                VerticalDivider(
                    color = colors.cardBorder,
                    thickness = 0.5.dp,
                    modifier = Modifier.fillMaxHeight()
                )
            }

            Scaffold(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    AppleMinimalTopBar(
                        title = if (uiState.selectedTab == StoreTab.STORE) {
                            stringResource(R.string.app_name)
                        } else {
                            stringResource(R.string.tab_updates)
                        },
                        demoModeActive = uiState.effectiveDemoMode,
                        onOpenSettings = viewModel::onOpenSettings
                    )
                },
                bottomBar = {
                    if (!useNavRail) {
                        AppleTabBar(
                            selectedTab = uiState.selectedTab,
                            updatesCount = uiState.totalUpdatesCount,
                            onSelectTab = { tab ->
                                if (tab != uiState.selectedTab) {
                                    haptics.selection()
                                    viewModel.onSelectTab(tab)
                                }
                            }
                        )
                    }
                },
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    ) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = if (colors.isDark) colors.elevatedSurface else colors.textPrimary,
                            contentColor = if (colors.isDark) colors.textPrimary else Color.White,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }
            ) { innerPadding ->
                val reducedMotion = rememberReducedMotion()
                Crossfade(
                    targetState = uiState.selectedTab,
                    animationSpec = tween(durationMillis = if (reducedMotion) 0 else 180),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    label = "tab_crossfade"
                ) { tab ->
                    when (tab) {
                        StoreTab.STORE -> StoreScreen(
                            uiState = uiState,
                            onSearchQueryChange = viewModel::onSearchQueryChange,
                            onSelectFilter = viewModel::onSelectFilter,
                            onResetFilters = {
                                viewModel.onSearchQueryChange("")
                                viewModel.onSelectFilter(StoreFilter.ALL)
                            },
                            onAppClick = { viewModel.onOpenDetail(it.entry.id) },
                            onInstallOrUpdate = viewModel::onInstallOrUpdate,
                            onOpenApp = viewModel::onOpenApp,
                            onCancelInstall = viewModel::onCancelInstall,
                            onRefresh = viewModel::onCheckForUpdatesNow,
                            bottomNavClearance = 24.dp
                        )

                        StoreTab.UPDATES -> UpdatesScreen(
                            uiState = uiState,
                            onAppClick = { viewModel.onOpenDetail(it.entry.id) },
                            onInstallOrUpdate = viewModel::onInstallOrUpdate,
                            onUpdateAll = viewModel::onUpdateAll,
                            onOpenApp = viewModel::onOpenApp,
                            onCancelInstall = viewModel::onCancelInstall,
                            onCheckNow = viewModel::onCheckForUpdatesNow,
                            bottomNavClearance = 24.dp
                        )
                    }
                }
            }
        }
    }

    // Modal Sheet 1: App Detail Bottom Sheet
    uiState.selectedDetailItem?.let { detailItem ->
        AppDetailBottomSheet(
            item = detailItem,
            onDismiss = viewModel::onDismissDetail,
            onInstallOrUpdate = { viewModel.onInstallOrUpdate(detailItem) },
            onOpenApp = { viewModel.onOpenApp(detailItem) },
            onCancelInstall = { viewModel.onCancelInstall(detailItem.entry.id) },
            onUninstall = {
                viewModel.onUninstallApp(detailItem)
                viewModel.onDismissDetail()
            }
        )
    }

    // Modal Sheet 2: Settings Bottom Sheet
    if (uiState.showSettingsSheet) {
        SettingsBottomSheet(
            uiState = uiState,
            onDismiss = viewModel::onDismissSettings,
            onCheckNow = viewModel::onCheckForUpdatesNow,
            onFrequencyChange = viewModel::onCheckFrequencyChange,
            onWifiOnlyChange = viewModel::onWifiOnlyChange,
            onThemeModeChange = viewModel::onThemeModeChange,
            onDemoModeChange = viewModel::onToggleDemoMode
        )
    }

    // Dialog: Unknown Apps Permission Onboarding
    if (uiState.showUnknownAppsDialog) {
        UnknownAppsPermissionDialog(
            onDismiss = viewModel::onDismissUnknownAppsDialog
        )
    }
}

/**
 * Clean Apple-style large title header with generous breathing room
 * and a minimalist circular settings action button.
 */
@Composable
private fun AppleMinimalTopBar(
    title: String,
    demoModeActive: Boolean,
    onOpenSettings: () -> Unit
) {
    val colors = HahoTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
            .statusBarsPadding()
            .padding(start = 20.dp, end = 14.dp, top = 12.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.displaySmall,
                color = colors.textPrimary
            )
            if (demoModeActive) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(colors.betaAmberContainer)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "Demo",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colors.betaAmber
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .appleClickable(
                    pressedScale = 0.92f,
                    role = Role.Button,
                    onClick = onOpenSettings
                )
                .testTag("settings_button"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(colors.cardSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = colors.accent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Classic clean Apple Tab Bar with 0.5dp top hairline, crisp icon + label,
 * and System Blue active highlight.
 */
@Composable
private fun AppleTabBar(
    selectedTab: StoreTab,
    updatesCount: Int,
    onSelectTab: (StoreTab) -> Unit
) {
    val colors = HahoTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.cardSurface)
            .navigationBarsPadding()
            .testTag("floating_nav_pill")
    ) {
        HorizontalDivider(
            color = colors.cardBorder,
            thickness = 0.5.dp
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppleTabItem(
                label = stringResource(R.string.tab_store),
                icon = if (selectedTab == StoreTab.STORE) {
                    Icons.Rounded.Storefront
                } else {
                    Icons.Outlined.Storefront
                },
                selected = selectedTab == StoreTab.STORE,
                badgeCount = 0,
                onClick = { onSelectTab(StoreTab.STORE) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_tab_store")
            )

            AppleTabItem(
                label = stringResource(R.string.tab_updates),
                icon = if (selectedTab == StoreTab.UPDATES) {
                    Icons.Rounded.SystemUpdate
                } else {
                    Icons.Outlined.SystemUpdate
                },
                selected = selectedTab == StoreTab.UPDATES,
                badgeCount = updatesCount,
                onClick = { onSelectTab(StoreTab.UPDATES) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_tab_updates")
            )
        }
    }
}

@Composable
private fun AppleTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HahoTheme.colors
    val tint = if (selected) colors.accent else colors.textMuted

    Box(
        modifier = modifier
            .fillMaxHeight()
            .semantics { this.selected = selected }
            .appleClickable(
                pressedScale = 0.94f,
                role = Role.Tab,
                hapticOnClick = false,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(23.dp)
                )
                if (badgeCount > 0) {
                    Box(
                        modifier = Modifier
                            .offset(x = 9.dp, y = (-4).dp)
                            .clip(CircleShape)
                            .background(colors.danger)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                            .testTag("updates_badge"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = badgeCount.toString(),
                            style = MaterialTheme.typography.labelSmall.tabular().copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }

            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = 11.sp
                ),
                color = tint,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HahoNavigationRail(
    selectedTab: StoreTab,
    updatesCount: Int,
    onSelectTab: (StoreTab) -> Unit
) {
    val colors = HahoTheme.colors
    NavigationRail(
        containerColor = colors.cardSurface,
        contentColor = colors.textPrimary,
        modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        NavigationRailItem(
            selected = selectedTab == StoreTab.STORE,
            onClick = { onSelectTab(StoreTab.STORE) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == StoreTab.STORE) {
                        Icons.Rounded.Storefront
                    } else {
                        Icons.Outlined.Storefront
                    },
                    contentDescription = stringResource(R.string.tab_store)
                )
            },
            label = { Text(stringResource(R.string.tab_store)) },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = colors.accent,
                selectedTextColor = colors.accent,
                indicatorColor = colors.accentContainer,
                unselectedIconColor = colors.textMuted,
                unselectedTextColor = colors.textMuted
            ),
            modifier = Modifier.testTag("rail_tab_store")
        )

        NavigationRailItem(
            selected = selectedTab == StoreTab.UPDATES,
            onClick = { onSelectTab(StoreTab.UPDATES) },
            icon = {
                BadgedBox(
                    badge = {
                        if (updatesCount > 0) {
                            Badge(
                                containerColor = colors.danger,
                                contentColor = Color.White
                            ) {
                                Text(
                                    text = updatesCount.toString(),
                                    style = MaterialTheme.typography.labelSmall.tabular().copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (selectedTab == StoreTab.UPDATES) {
                            Icons.Rounded.SystemUpdate
                        } else {
                            Icons.Outlined.SystemUpdate
                        },
                        contentDescription = stringResource(R.string.tab_updates)
                    )
                }
            },
            label = { Text(stringResource(R.string.tab_updates)) },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = colors.accent,
                selectedTextColor = colors.accent,
                indicatorColor = colors.accentContainer,
                unselectedIconColor = colors.textMuted,
                unselectedTextColor = colors.textMuted
            ),
            modifier = Modifier.testTag("rail_tab_updates")
        )
    }
}

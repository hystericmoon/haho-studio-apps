package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.StoreTab
import com.example.ui.screens.StoreScreen
import com.example.ui.screens.UpdatesScreen
import com.example.ui.sheets.AppDetailBottomSheet
import com.example.ui.sheets.SettingsBottomSheet
import com.example.ui.theme.HahoTheme
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.tabular

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HahoStoreApp(
    viewModel: StoreViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val colors = HahoTheme.colors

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

    // Return to Store tab on system Back when viewing Updates tab
    BackHandler(enabled = uiState.selectedTab == StoreTab.UPDATES) {
        viewModel.onSelectTab(StoreTab.STORE)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        val useNavRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail) {
                HahoNavigationRail(
                    selectedTab = uiState.selectedTab,
                    updatesCount = uiState.totalUpdatesCount,
                    onSelectTab = viewModel::onSelectTab
                )
                VerticalDivider(
                    color = colors.cardBorder,
                    thickness = 1.dp,
                    modifier = Modifier.fillMaxHeight()
                )
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = colors.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    HahoTopBar(
                        demoModeActive = uiState.effectiveDemoMode,
                        onOpenSettings = viewModel::onOpenSettings
                    )
                },
                bottomBar = {
                    if (!useNavRail) {
                        HahoBottomBar(
                            selectedTab = uiState.selectedTab,
                            updatesCount = uiState.totalUpdatesCount,
                            onSelectTab = viewModel::onSelectTab
                        )
                    }
                },
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = colors.elevatedSurface,
                            contentColor = colors.textPrimary,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }
            ) { innerPadding ->
                Crossfade(
                    targetState = uiState.selectedTab,
                    animationSpec = tween(durationMillis = 180),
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
                            onAppClick = { viewModel.onOpenDetail(it.entry.id) },
                            onInstallOrUpdate = viewModel::onInstallOrUpdate,
                            onOpenApp = viewModel::onOpenApp,
                            onCancelInstall = viewModel::onCancelInstall,
                            onRefresh = viewModel::onCheckForUpdatesNow
                        )

                        StoreTab.UPDATES -> UpdatesScreen(
                            uiState = uiState,
                            onAppClick = { viewModel.onOpenDetail(it.entry.id) },
                            onInstallOrUpdate = viewModel::onInstallOrUpdate,
                            onUpdateAll = viewModel::onUpdateAll,
                            onOpenApp = viewModel::onOpenApp,
                            onCancelInstall = viewModel::onCancelInstall,
                            onCheckNow = viewModel::onCheckForUpdatesNow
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HahoTopBar(
    demoModeActive: Boolean,
    onOpenSettings: () -> Unit
) {
    val colors = HahoTheme.colors
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colors.background,
            titleContentColor = colors.textPrimary,
            actionIconContentColor = colors.textSecondary
        ),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = colors.accentContainer,
                    border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.4f)),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "H",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = colors.accent
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                if (demoModeActive) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(colors.betaAmberContainer)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "DEMO",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = colors.betaAmber
                        )
                    }
                }
            }
        },
        actions = {
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .padding(end = 4.dp)
                    .size(48.dp)
                    .testTag("settings_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = colors.textSecondary,
                    modifier = Modifier.size(23.dp)
                )
            }
        }
    )
}

@Composable
private fun HahoBottomBar(
    selectedTab: StoreTab,
    updatesCount: Int,
    onSelectTab: (StoreTab) -> Unit
) {
    val colors = HahoTheme.colors
    Surface(color = colors.cardSurface) {
        Box {
            HorizontalDivider(
                color = colors.cardBorder,
                thickness = 1.dp,
                modifier = Modifier.align(Alignment.TopCenter)
            )
            NavigationBar(
                containerColor = colors.cardSurface,
                contentColor = colors.textPrimary,
                tonalElevation = 0.dp
            ) {
                NavigationBarItem(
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
                    label = {
                        Text(
                            text = stringResource(R.string.tab_store),
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colors.accent,
                        selectedTextColor = colors.accent,
                        indicatorColor = colors.accentContainer,
                        unselectedIconColor = colors.textMuted,
                        unselectedTextColor = colors.textMuted
                    ),
                    modifier = Modifier.testTag("nav_tab_store")
                )

                NavigationBarItem(
                    selected = selectedTab == StoreTab.UPDATES,
                    onClick = { onSelectTab(StoreTab.UPDATES) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (updatesCount > 0) {
                                    Badge(
                                        containerColor = colors.accent,
                                        contentColor = colors.onAccent,
                                        modifier = Modifier.testTag("updates_badge")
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
                    label = {
                        Text(
                            text = stringResource(R.string.tab_updates),
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colors.accent,
                        selectedTextColor = colors.accent,
                        indicatorColor = colors.accentContainer,
                        unselectedIconColor = colors.textMuted,
                        unselectedTextColor = colors.textMuted
                    ),
                    modifier = Modifier.testTag("nav_tab_updates")
                )
            }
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
        Spacer(modifier = Modifier.width(4.dp))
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
                                containerColor = colors.accent,
                                contentColor = colors.onAccent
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

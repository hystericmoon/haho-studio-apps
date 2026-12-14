package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.ui.components.LiquidGlassCanvasBackground
import com.example.ui.components.UnknownAppsPermissionDialog
import com.example.ui.components.expressiveSpring
import com.example.ui.components.liquidGlass
import com.example.ui.components.rememberHahoHaptics
import com.example.ui.components.rememberReducedMotion
import com.example.ui.components.springClickable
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

    // Return to Store tab on system Back when viewing Updates tab
    BackHandler(enabled = uiState.selectedTab == StoreTab.UPDATES) {
        viewModel.onSelectTab(StoreTab.STORE)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        // Full-bleed Liquid Glass ambient background with architectural grid + 3 chromatic orbs
        LiquidGlassCanvasBackground(isDark = colors.isDark)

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
                    color = if (colors.isDark) Color.White.copy(alpha = 0.08f) else colors.cardBorder,
                    thickness = 1.dp,
                    modifier = Modifier.fillMaxHeight()
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    topBar = {
                        HahoTopBar(
                            demoModeActive = uiState.effectiveDemoMode,
                            onOpenSettings = viewModel::onOpenSettings
                        )
                    },
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .navigationBarsPadding()
                                .padding(bottom = if (useNavRail) 16.dp else 94.dp)
                        ) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = colors.elevatedSurface.copy(alpha = 0.94f),
                                contentColor = colors.textPrimary,
                                shape = RoundedCornerShape(18.dp)
                            )
                        }
                    }
                ) { innerPadding ->
                    val bottomClearance = if (useNavRail) 28.dp else 116.dp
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
                                bottomNavClearance = bottomClearance
                            )

                            StoreTab.UPDATES -> UpdatesScreen(
                                uiState = uiState,
                                onAppClick = { viewModel.onOpenDetail(it.entry.id) },
                                onInstallOrUpdate = viewModel::onInstallOrUpdate,
                                onUpdateAll = viewModel::onUpdateAll,
                                onOpenApp = viewModel::onOpenApp,
                                onCancelInstall = viewModel::onCancelInstall,
                                onCheckNow = viewModel::onCheckForUpdatesNow,
                                bottomNavClearance = bottomClearance
                            )
                        }
                    }
                }

                // Centered Floating Liquid Glass Bottom Nav Pill above navigation bar insets
                if (!useNavRail) {
                    FloatingLiquidGlassNavPill(
                        selectedTab = uiState.selectedTab,
                        updatesCount = uiState.totalUpdatesCount,
                        onSelectTab = { tab ->
                            if (tab != uiState.selectedTab) {
                                haptics.selection()
                                viewModel.onSelectTab(tab)
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 14.dp)
                    )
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HahoTopBar(
    demoModeActive: Boolean,
    onOpenSettings: () -> Unit
) {
    val colors = HahoTheme.colors
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent,
            titleContentColor = colors.textPrimary,
            actionIconContentColor = colors.textSecondary
        ),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .liquidGlass(
                            shape = RoundedCornerShape(11.dp),
                            tintColor = colors.accentContainer,
                            surfaceAlpha = if (colors.isDark) 0.88f else 0.94f,
                            accentRim = colors.accent,
                            shadowElevation = 6.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "H",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = colors.accent
                    )
                }
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.textPrimary
                )
                if (demoModeActive) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(colors.betaAmberContainer.copy(alpha = 0.90f))
                            .border(
                                width = 0.75.dp,
                                color = colors.betaAmber.copy(alpha = 0.42f),
                                shape = RoundedCornerShape(percent = 50)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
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
            Box(
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(48.dp)
                    .liquidGlass(
                        shape = CircleShape,
                        surfaceAlpha = if (colors.isDark) 0.72f else 0.82f,
                        shadowElevation = 6.dp
                    )
                    .springClickable(role = Role.Button, onClick = onOpenSettings)
                    .testTag("settings_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = colors.textPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    )
}

/**
 * Centered Floating Liquid Glass Bottom Nav Pill hovering above navigation bar insets
 * with a spring-sliding inner optical lens highlight behind the active tab and a live numeric badge.
 */
@Composable
private fun FloatingLiquidGlassNavPill(
    selectedTab: StoreTab,
    updatesCount: Int,
    onSelectTab: (StoreTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HahoTheme.colors
    val reducedMotion = rememberReducedMotion()
    val capsuleShape = RoundedCornerShape(percent = 50)
    val pillWidth = 284.dp
    val innerPadding = 6.dp
    val segmentWidth = (pillWidth - innerPadding * 2) / 2
    val targetOffset = if (selectedTab == StoreTab.STORE) 0.dp else segmentWidth
    val animatedOffset by animateDpAsState(
        targetValue = targetOffset,
        animationSpec = expressiveSpring(reducedMotion = reducedMotion),
        label = "optical_lens_slide"
    )

    Box(
        modifier = modifier
            .width(pillWidth)
            .height(64.dp)
            .liquidGlass(
                shape = capsuleShape,
                surfaceAlpha = if (colors.isDark) 0.78f else 0.86f,
                accentRim = colors.accent,
                shadowElevation = if (colors.isDark) 20.dp else 14.dp,
                highlightIntensity = 1.15f
            )
            .padding(innerPadding)
            .testTag("floating_nav_pill")
    ) {
        // Spring-sliding inner optical lens behind the active tab
        Box(
            modifier = Modifier
                .offset(x = animatedOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .clip(capsuleShape)
                .background(
                    Brush.verticalGradient(
                        colors = if (colors.isDark) {
                            listOf(
                                colors.accent.copy(alpha = 0.28f),
                                colors.accentContainer.copy(alpha = 0.82f)
                            )
                        } else {
                            listOf(
                                colors.accent.copy(alpha = 0.16f),
                                colors.accentContainer.copy(alpha = 0.92f)
                            )
                        }
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = if (colors.isDark) 0.34f else 0.85f),
                            colors.accent.copy(alpha = 0.42f)
                        )
                    ),
                    shape = capsuleShape
                )
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Store Tab
            val storeSelected = selectedTab == StoreTab.STORE
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(capsuleShape)
                    .semantics { selected = storeSelected }
                    .springClickable(
                        pressedScale = 0.94f,
                        role = Role.Tab,
                        hapticOnClick = false,
                        onClick = { onSelectTab(StoreTab.STORE) }
                    )
                    .testTag("nav_tab_store"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = if (storeSelected) {
                            Icons.Rounded.Storefront
                        } else {
                            Icons.Outlined.Storefront
                        },
                        contentDescription = stringResource(R.string.tab_store),
                        tint = if (storeSelected) colors.accent else colors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.tab_store),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (storeSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (storeSelected) colors.textPrimary else colors.textSecondary
                    )
                }
            }

            // Updates Tab
            val updatesSelected = selectedTab == StoreTab.UPDATES
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(capsuleShape)
                    .semantics { selected = updatesSelected }
                    .springClickable(
                        pressedScale = 0.94f,
                        role = Role.Tab,
                        hapticOnClick = false,
                        onClick = { onSelectTab(StoreTab.UPDATES) }
                    )
                    .testTag("nav_tab_updates"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = if (updatesSelected) {
                            Icons.Rounded.SystemUpdate
                        } else {
                            Icons.Outlined.SystemUpdate
                        },
                        contentDescription = stringResource(R.string.tab_updates),
                        tint = if (updatesSelected) colors.accent else colors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.tab_updates),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (updatesSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (updatesSelected) colors.textPrimary else colors.textSecondary
                    )
                    if (updatesCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(colors.accent)
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                                .testTag("updates_badge"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = updatesCount.toString(),
                                style = MaterialTheme.typography.labelSmall.tabular().copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp
                                ),
                                color = colors.onAccent
                            )
                        }
                    }
                }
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
        containerColor = colors.cardSurface.copy(alpha = if (colors.isDark) 0.72f else 0.80f),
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

package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.lerp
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
import com.example.ui.components.HardwareLedDot
import com.example.ui.components.PocketChassisBackground
import com.example.ui.components.TactileKeycap
import com.example.ui.components.UnknownAppsPermissionDialog
import com.example.ui.components.recessedWell
import com.example.ui.components.rememberHahoHaptics
import com.example.ui.components.rememberReducedMotion
import com.example.ui.components.tactilePress
import com.example.ui.screens.StoreScreen
import com.example.ui.screens.UpdatesScreen
import com.example.ui.sheets.AppDetailBottomSheet
import com.example.ui.sheets.SettingsBottomSheet
import com.example.ui.theme.BricolageGrotesqueFontFamily
import com.example.ui.theme.HahoTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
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

        // Full-bleed matte Pocket Instrument chassis with micro-perforated dot grille
        PocketChassisBackground(isDark = colors.isDark)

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
                    thickness = 1.25.dp,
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
                    PocketInstrumentTopDeck(
                        demoModeActive = uiState.effectiveDemoMode,
                        totalModules = uiState.allItems.count { !it.entry.isSelf },
                        onOpenSettings = viewModel::onOpenSettings
                    )
                },
                bottomBar = {
                    if (!useNavRail) {
                        PocketConsoleBottomDock(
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
                            containerColor = colors.highContrastButton,
                            contentColor = colors.onHighContrastButton,
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
            ) { innerPadding ->
                val bottomClearance = 24.dp
                val reducedMotion = rememberReducedMotion()
                Crossfade(
                    targetState = uiState.selectedTab,
                    animationSpec = tween(durationMillis = if (reducedMotion) 0 else 150),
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
 * Machined Pocket Instrument Top Deck:
 * Safety-Orange H emblem keycap + tight Bricolage Grotesque title + telemetry / DEMO badge
 * + beveled physical Settings keycap, framed by a razor 1.25dp bottom hardware seam.
 */
@Composable
private fun PocketInstrumentTopDeck(
    demoModeActive: Boolean,
    totalModules: Int,
    onOpenSettings: () -> Unit
) {
    val colors = HahoTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.cardSurface)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Signature Safety-Orange Hardware Emblem Block
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.accent)
                        .border(
                            width = 1.25.dp,
                            color = lerp(colors.accent, Color.Black, 0.28f),
                            shape = RoundedCornerShape(8.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "H",
                        fontFamily = BricolageGrotesqueFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = colors.onAccent
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineLarge,
                            color = colors.textPrimary
                        )
                        if (demoModeActive) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(colors.betaAmberContainer)
                                    .border(1.dp, colors.betaAmber, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                HardwareLedDot(color = colors.betaAmber, size = 5.dp)
                                Text(
                                    text = "DEMO",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp,
                                    color = colors.betaAmber
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HardwareLedDot(
                            color = if (demoModeActive) colors.betaAmber else colors.success,
                            size = 5.5.dp
                        )
                        Text(
                            text = if (totalModules > 0) {
                                "HAHO STUDIO · ${totalModules.toString().padStart(2, '0')} APPS"
                            } else {
                                "HAHO STUDIO · DIRECT APK"
                            },
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.sp,
                            letterSpacing = 0.6.sp,
                            color = colors.textMuted
                        )
                    }
                }
            }

            // Physical Beveled Settings Keycap
            TactileKeycap(
                onClick = onOpenSettings,
                containerColor = colors.elevatedSurface,
                borderColor = colors.strongBorder.copy(alpha = if (colors.isDark) 0.85f else 0.45f),
                lipColor = if (colors.isDark) Color(0xFF0A0B0D) else colors.cardBorder,
                cornerRadius = 9.dp,
                lipDepth = 2.5.dp,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("settings_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = colors.textPrimary,
                    modifier = Modifier.size(21.dp)
                )
            }
        }

        HorizontalDivider(
            color = colors.cardBorder,
            thickness = 1.25.dp
        )
    }
}

/**
 * Grounded Hardware Console Bottom Dock (zero floating glass):
 * Full-width matte deck with a recessed rocker-switch bay housing two numbered tactile keys:
 * [01 · STORE] and [02 · UPDATES] with Safety-Orange active LED bar and live counter.
 */
@Composable
private fun PocketConsoleBottomDock(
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
            thickness = 1.25.dp
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .recessedWell(
                    cornerRadius = 11.dp,
                    fillColor = colors.recessedWell,
                    borderColor = colors.cardBorder
                )
                .padding(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ConsoleDeckKey(
                    indexCode = "01",
                    label = stringResource(R.string.tab_store).uppercase(),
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

                ConsoleDeckKey(
                    indexCode = "02",
                    label = stringResource(R.string.tab_updates).uppercase(),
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
}

@Composable
private fun ConsoleDeckKey(
    indexCode: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HahoTheme.colors
    val shape = RoundedCornerShape(8.dp)
    val bg = if (selected) colors.cardSurface else Color.Transparent
    val border = if (selected) colors.strongBorder else Color.Transparent

    Box(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(bg)
            .border(width = if (selected) 1.25.dp else 0.dp, color = border, shape = shape)
            .semantics { this.selected = selected }
            .tactilePress(
                travelDp = 1.5.dp,
                role = Role.Tab,
                hapticOnClick = false,
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = indexCode,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = if (selected) colors.accent else colors.textMuted
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) colors.textPrimary else colors.textSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.5.sp,
                letterSpacing = 0.5.sp,
                color = if (selected) colors.textPrimary else colors.textSecondary,
                maxLines = 1
            )
            if (badgeCount > 0) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(colors.accent)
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
                        color = colors.onAccent
                    )
                }
            }
        }

        // Signature bottom Safety-Orange LED indicator strip on active deck key
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 2.dp)
                    .width(28.dp)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.accent)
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
            label = {
                Text(
                    text = stringResource(R.string.tab_store).uppercase(),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = colors.onAccent,
                selectedTextColor = colors.accent,
                indicatorColor = colors.accent,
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
            label = {
                Text(
                    text = stringResource(R.string.tab_updates).uppercase(),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = colors.onAccent,
                selectedTextColor = colors.accent,
                indicatorColor = colors.accent,
                unselectedIconColor = colors.textMuted,
                unselectedTextColor = colors.textMuted
            ),
            modifier = Modifier.testTag("rail_tab_updates")
        )
    }
}

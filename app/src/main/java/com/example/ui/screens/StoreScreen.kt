package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.StoreAppItem
import com.example.data.model.StoreFilter
import com.example.ui.StoreUiState
import com.example.ui.components.AppStoreCard
import com.example.ui.components.AppStoreCardSkeleton
import com.example.ui.components.HardwareLedDot
import com.example.ui.components.TactileKeycap
import com.example.ui.components.hardwareModule
import com.example.ui.components.recessedWell
import com.example.ui.components.rememberHahoHaptics
import com.example.ui.components.tactilePress
import com.example.ui.theme.HahoTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.tabular

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreScreen(
    uiState: StoreUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (StoreFilter) -> Unit,
    onResetFilters: () -> Unit,
    onAppClick: (StoreAppItem) -> Unit,
    onInstallOrUpdate: (StoreAppItem) -> Unit,
    onOpenApp: (StoreAppItem) -> Unit,
    onCancelInstall: (String) -> Unit,
    onRefresh: () -> Unit,
    bottomNavClearance: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val colors = HahoTheme.colors

    val filterCounts = remember(uiState.allItems) {
        val browse = uiState.allItems.filterNot { it.entry.isSelf }
        mapOf(
            StoreFilter.ALL to browse.count { it.entry.isAndroidInstallable },
            StoreFilter.INSTALLED to browse.count { it.entry.isAndroidInstallable && it.isInstalled },
            StoreFilter.NOT_INSTALLED to browse.count { it.entry.isAndroidInstallable && !it.isInstalled },
            StoreFilter.DESKTOP to browse.count { it.entry.hasDesktopOrWeb }
        )
    }

    val hasActiveRefinement = uiState.searchQuery.isNotBlank() || uiState.selectedFilter != StoreFilter.ALL

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val columns = if (maxWidth >= 600.dp) 2 else 1

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1040.dp)
        ) {
            // Recessed Hardware LCD Search Slot
            RecessedSearchSlot(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                onDone = { focusManager.clearFocus() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )

            // Tactile Bank Selector Switches with monospace counts
            HardwareFilterBankRow(
                selectedFilter = uiState.selectedFilter,
                counts = filterCounts,
                onSelectFilter = onSelectFilter,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
            )

            // Wayfinding telemetry strip with 1-tap RESET keycap
            if (hasActiveRefinement && !uiState.isLoading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = pluralStringResource(
                            R.plurals.store_results_count,
                            uiState.filteredStoreItems.size,
                            uiState.filteredStoreItems.size
                        ).uppercase(),
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = colors.textMuted
                    )
                    Box(
                        modifier = Modifier
                            .height(30.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(colors.elevatedSurface)
                            .border(1.dp, colors.cardBorder, RoundedCornerShape(6.dp))
                            .tactilePress(travelDp = 1.dp, role = Role.Button, onClick = onResetFilters)
                            .padding(horizontal = 10.dp)
                            .testTag("store_clear_filters_pill"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.cta_clear_filters).uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = colors.accent
                        )
                    }
                }
            }

            PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when {
                    uiState.isLoading -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(columns),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 6.dp,
                                bottom = bottomNavClearance
                            ),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(4) {
                                AppStoreCardSkeleton()
                            }
                        }
                    }

                    uiState.filteredStoreItems.isEmpty() -> {
                        StoreEmptyState(
                            isSearchActive = uiState.searchQuery.isNotBlank(),
                            isInstalledFilter = uiState.selectedFilter == StoreFilter.INSTALLED,
                            onResetFilters = onResetFilters,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp, vertical = 24.dp)
                        )
                    }

                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(columns),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("store_app_list"),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 6.dp,
                                bottom = bottomNavClearance
                            ),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            itemsIndexed(
                                items = uiState.filteredStoreItems,
                                key = { _, item -> item.entry.id }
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
    }
}

@Composable
private fun RecessedSearchSlot(
    query: String,
    onQueryChange: (String) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HahoTheme.colors

    Box(
        modifier = modifier
            .height(48.dp)
            .recessedWell(
                cornerRadius = 10.dp,
                fillColor = colors.recessedWell,
                borderColor = if (query.isNotEmpty()) colors.accent else colors.cardBorder
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 14.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = stringResource(R.string.cd_search),
                tint = if (query.isNotEmpty()) colors.accent else colors.textMuted,
                modifier = Modifier.size(19.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.search_placeholder),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp
                        ),
                        color = colors.textMuted,
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = colors.textPrimary,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.5.sp
                    ),
                    cursorBrush = SolidColor(colors.accent),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onDone() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("store_search_input")
                )
            }

            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("store_search_clear")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_clear_search),
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HardwareFilterBankRow(
    selectedFilter: StoreFilter,
    counts: Map<StoreFilter, Int>,
    onSelectFilter: (StoreFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HahoTheme.colors
    val haptics = rememberHahoHaptics()
    val filters = listOf(
        StoreFilter.ALL to stringResource(R.string.filter_all),
        StoreFilter.INSTALLED to stringResource(R.string.filter_installed),
        StoreFilter.NOT_INSTALLED to stringResource(R.string.filter_not_installed),
        StoreFilter.DESKTOP to stringResource(R.string.filter_desktop)
    )

    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(filters, key = { it.first.name }) { (filter, label) ->
            val isSelected = filter == selectedFilter
            val count = counts[filter] ?: 0
            val shape = RoundedCornerShape(8.dp)

            Box(
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(shape)
                        .background(
                            if (isSelected) colors.highContrastButton else colors.cardSurface
                        )
                        .border(
                            width = 1.25.dp,
                            color = if (isSelected) colors.highContrastButton else colors.cardBorder,
                            shape = shape
                        )
                        .semantics { selected = isSelected }
                        .tactilePress(
                            travelDp = 1.5.dp,
                            role = Role.RadioButton,
                            hapticOnClick = false
                        ) {
                            if (!isSelected) {
                                haptics.selection()
                                onSelectFilter(filter)
                            }
                        }
                        .testTag("filter_chip_${filter.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isSelected) {
                            HardwareLedDot(color = colors.accent, size = 5.5.dp)
                        }
                        Text(
                            text = label.uppercase(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 0.4.sp,
                            color = if (isSelected) colors.onHighContrastButton else colors.textSecondary,
                            maxLines = 1
                        )
                        if (count > 0) {
                            Text(
                                text = count.toString().padStart(2, '0'),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                color = if (isSelected) {
                                    colors.accent
                                } else {
                                    colors.textMuted
                                },
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreEmptyState(
    isSearchActive: Boolean,
    isInstalledFilter: Boolean,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HahoTheme.colors
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .hardwareModule(
                    cornerRadius = 12.dp,
                    surfaceColor = colors.cardSurface,
                    borderColor = colors.cardBorder,
                    lipDepth = 3.dp
                )
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .recessedWell(cornerRadius = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isSearchActive) Icons.Rounded.SearchOff else Icons.Rounded.Inventory2,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = when {
                    isSearchActive -> stringResource(R.string.empty_search_title)
                    isInstalledFilter -> stringResource(R.string.empty_installed_title)
                    else -> stringResource(R.string.empty_search_title)
                },
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = when {
                    isSearchActive -> stringResource(R.string.empty_search_subtitle)
                    isInstalledFilter -> stringResource(R.string.empty_installed_subtitle)
                    else -> stringResource(R.string.empty_search_subtitle)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            TactileKeycap(
                onClick = onResetFilters,
                containerColor = colors.accent,
                borderColor = lerp(colors.accent, Color.Black, 0.25f),
                lipColor = lerp(colors.accent, Color.Black, 0.45f),
                modifier = Modifier
                    .height(44.dp)
                    .testTag("empty_state_reset_button")
            ) {
                Text(
                    text = if (isSearchActive) {
                        stringResource(R.string.cta_clear_filters).uppercase()
                    } else {
                        stringResource(R.string.cta_browse_all).uppercase()
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    ),
                    color = colors.onAccent,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }
}

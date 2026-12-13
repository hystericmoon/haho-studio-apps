package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.StoreAppItem
import com.example.data.model.StoreFilter
import com.example.ui.StoreUiState
import com.example.ui.components.AppStoreCard
import com.example.ui.components.liquidGlass
import com.example.ui.components.rememberHahoHaptics
import com.example.ui.components.springClickable
import com.example.ui.theme.HahoTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreScreen(
    uiState: StoreUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (StoreFilter) -> Unit,
    onAppClick: (StoreAppItem) -> Unit,
    onInstallOrUpdate: (StoreAppItem) -> Unit,
    onOpenApp: (StoreAppItem) -> Unit,
    onCancelInstall: (String) -> Unit,
    onRefresh: () -> Unit,
    bottomNavClearance: Dp = 104.dp,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // Full-capsule Liquid Glass Search Bar
            SearchPillBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                onDone = { focusManager.clearFocus() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )

            // Full-capsule Liquid Glass Filter Chips with spring & haptics
            FilterChipsRow(
                selectedFilter = uiState.selectedFilter,
                onSelectFilter = onSelectFilter,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 6.dp)
            )

            PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (uiState.filteredStoreItems.isEmpty() && !uiState.isLoading) {
                    StoreEmptyState(
                        isSearchActive = uiState.searchQuery.isNotBlank(),
                        isInstalledFilter = uiState.selectedFilter == StoreFilter.INSTALLED,
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 24.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("store_app_list"),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = bottomNavClearance
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(
                            items = uiState.filteredStoreItems,
                            key = { it.entry.id }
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
}

@Composable
private fun SearchPillBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HahoTheme.colors
    val shape = RoundedCornerShape(percent = 50)

    Box(
        modifier = modifier
            .height(50.dp)
            .liquidGlass(
                shape = shape,
                surfaceAlpha = if (colors.isDark) 0.74f else 0.84f,
                shadowElevation = if (colors.isDark) 10.dp else 6.dp
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = stringResource(R.string.cd_search),
                tint = colors.textMuted,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.search_placeholder),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textMuted,
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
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
                        .size(44.dp)
                        .testTag("store_search_clear")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_clear_search),
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterChipsRow(
    selectedFilter: StoreFilter,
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
            val selected = filter == selectedFilter
            val chipShape = RoundedCornerShape(percent = 50)
            Box(
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .liquidGlass(
                            shape = chipShape,
                            tintColor = if (selected) colors.accentContainer else null,
                            surfaceAlpha = if (selected) {
                                if (colors.isDark) 0.88f else 0.94f
                            } else {
                                if (colors.isDark) 0.68f else 0.78f
                            },
                            accentRim = if (selected) colors.accent else null,
                            shadowElevation = if (selected) 8.dp else 3.dp
                        )
                        .springClickable(
                            role = Role.RadioButton,
                            hapticOnClick = false
                        ) {
                            if (!selected) {
                                haptics.selection()
                                onSelectFilter(filter)
                            }
                        }
                        .testTag("filter_chip_${filter.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (selected) colors.onAccentContainer else colors.textSecondary,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StoreEmptyState(
    isSearchActive: Boolean,
    isInstalledFilter: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = HahoTheme.colors
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .liquidGlass(
                    shape = CircleShape,
                    surfaceAlpha = 0.78f,
                    shadowElevation = 10.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isSearchActive) Icons.Rounded.SearchOff else Icons.Rounded.Inventory2,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(28.dp)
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
    }
}

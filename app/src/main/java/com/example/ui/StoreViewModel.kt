package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.CatalogRepository
import com.example.data.InstalledAppsReader
import com.example.data.SettingsRepository
import com.example.data.UserSettings
import com.example.data.model.AppEntry
import com.example.data.model.AppInstallState
import com.example.data.model.CheckFrequency
import com.example.data.model.InstalledAppInfo
import com.example.data.model.StoreAppItem
import com.example.data.model.StoreFilter
import com.example.data.model.StoreTab
import com.example.data.model.ThemeMode
import com.example.installer.AppInstallerController
import com.example.installer.SimulatedInstallerController
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StoreUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val selectedTab: StoreTab = StoreTab.STORE,
    val searchQuery: String = "",
    val selectedFilter: StoreFilter = StoreFilter.ALL,
    val allItems: List<StoreAppItem> = emptyList(),
    val filteredStoreItems: List<StoreAppItem> = emptyList(),
    val selfUpdateItem: StoreAppItem? = null,
    val pendingUpdateItems: List<StoreAppItem> = emptyList(),
    val upToDateItems: List<StoreAppItem> = emptyList(),
    val totalUpdatesCount: Int = 0,
    val selectedDetailItem: StoreAppItem? = null,
    val showSettingsSheet: Boolean = false,
    val settings: UserSettings = UserSettings(),
    val effectiveDemoMode: Boolean = false,
    val realInstalledCount: Int = 0,
    val canInstallUnknownApps: Boolean = false,
    val supportsSilentUpdates: Boolean = false,
    val isUpdateAllRunning: Boolean = false
)

class StoreViewModel(application: Application) : AndroidViewModel(application) {

    private val catalogRepository = CatalogRepository(application)
    private val installedAppsReader = InstalledAppsReader(application)
    private val settingsRepository = SettingsRepository(application)

    private val catalogFlow = MutableStateFlow<List<AppEntry>>(emptyList())
    private val installedMapFlow = MutableStateFlow<Map<String, InstalledAppInfo>>(emptyMap())
    private val realInstalledCountFlow = MutableStateFlow(0)
    private val isLoadingFlow = MutableStateFlow(true)
    private val isRefreshingFlow = MutableStateFlow(false)
    private val selectedTabFlow = MutableStateFlow(StoreTab.STORE)
    private val searchQueryFlow = MutableStateFlow("")
    private val selectedFilterFlow = MutableStateFlow(StoreFilter.ALL)
    private val selectedAppIdFlow = MutableStateFlow<String?>(null)
    private val showSettingsFlow = MutableStateFlow(false)
    private val canInstallUnknownAppsFlow = MutableStateFlow(installedAppsReader.canRequestPackageInstalls())
    private val latestSettingsFlow = MutableStateFlow(UserSettings())

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val installerController: AppInstallerController = SimulatedInstallerController(
        scope = viewModelScope,
        onInstallSuccess = { app, isUpdate ->
            installedAppsReader.markSimulatedInstall(app)
            recomputeInstalledApps()
            val ctx = getApplication<Application>()
            val msg = if (isUpdate) {
                ctx.getString(R.string.snackbar_updated, app.name, app.android?.versionName.orEmpty())
            } else {
                ctx.getString(R.string.snackbar_installed, app.name)
            }
            _snackbarEvents.tryEmit(msg)
        },
        onInstallCancelled = {
            val ctx = getApplication<Application>()
            _snackbarEvents.tryEmit(ctx.getString(R.string.snackbar_cancelled))
        }
    )

    private data class NavigationAndFilterState(
        val selectedTab: StoreTab,
        val searchQuery: String,
        val selectedFilter: StoreFilter,
        val selectedAppId: String?,
        val showSettings: Boolean
    )

    private data class SystemStatusState(
        val isLoading: Boolean,
        val isRefreshing: Boolean,
        val realInstalledCount: Int,
        val canInstallUnknownApps: Boolean,
        val settings: UserSettings
    )

    private val navFilterFlow = combine(
        selectedTabFlow,
        searchQueryFlow,
        selectedFilterFlow,
        selectedAppIdFlow,
        showSettingsFlow
    ) { tab, query, filter, detailId, showSettings ->
        NavigationAndFilterState(tab, query, filter, detailId, showSettings)
    }

    private val systemStatusFlow = combine(
        isLoadingFlow,
        isRefreshingFlow,
        realInstalledCountFlow,
        canInstallUnknownAppsFlow,
        settingsRepository.settingsFlow
    ) { loading, refreshing, realCount, canInstall, settings ->
        latestSettingsFlow.value = settings
        SystemStatusState(loading, refreshing, realCount, canInstall, settings)
    }

    val uiState: StateFlow<StoreUiState> = combine(
        catalogFlow,
        installedMapFlow,
        installerController.states,
        navFilterFlow,
        systemStatusFlow
    ) { catalog, installedMap, installStates, nav, sys ->
        val effectiveDemo = sys.settings.demoModeOverride ?: (sys.realInstalledCount == 0)

        val allItems = catalog.map { entry ->
            StoreAppItem(
                entry = entry,
                installed = installedMap[entry.id],
                installState = installStates[entry.id] ?: AppInstallState.Idle
            )
        }

        // Store tab excludes the self entry from the browse list (self update lives on Updates banner)
        val browseCatalog = allItems.filterNot { it.entry.isSelf }

        val query = nav.searchQuery.trim()
        val filtered = browseCatalog.filter { item ->
            val matchesFilter = when (nav.selectedFilter) {
                StoreFilter.ALL -> item.entry.isAndroidInstallable
                StoreFilter.INSTALLED -> item.entry.isAndroidInstallable && item.isInstalled
                StoreFilter.NOT_INSTALLED -> item.entry.isAndroidInstallable && !item.isInstalled
                StoreFilter.DESKTOP -> item.entry.hasDesktopOrWeb
            }
            val matchesQuery = if (query.isEmpty()) {
                true
            } else {
                item.entry.name.contains(query, ignoreCase = true) ||
                    item.entry.tagline.contains(query, ignoreCase = true) ||
                    item.entry.category.contains(query, ignoreCase = true)
            }
            matchesFilter && matchesQuery
        }

        val selfItem = allItems.firstOrNull { it.entry.isSelf }
        val selfUpdate = selfItem?.takeIf { it.hasUpdate || it.installState.isBusy }

        val pendingUpdates = browseCatalog.filter {
            it.entry.isAndroidInstallable && it.hasUpdate
        }
        val upToDate = browseCatalog.filter {
            it.entry.isAndroidInstallable && it.isUpToDate
        }

        val totalUpdatesCount = pendingUpdates.size + if (selfItem?.hasUpdate == true) 1 else 0
        val isUpdateAllRunning = pendingUpdates.any { it.installState.isBusy }

        val detailItem = nav.selectedAppId?.let { id -> allItems.firstOrNull { it.entry.id == id } }

        StoreUiState(
            isLoading = sys.isLoading,
            isRefreshing = sys.isRefreshing,
            selectedTab = nav.selectedTab,
            searchQuery = nav.searchQuery,
            selectedFilter = nav.selectedFilter,
            allItems = allItems,
            filteredStoreItems = filtered,
            selfUpdateItem = selfUpdate,
            pendingUpdateItems = pendingUpdates,
            upToDateItems = upToDate,
            totalUpdatesCount = totalUpdatesCount,
            selectedDetailItem = detailItem,
            showSettingsSheet = nav.showSettings,
            settings = sys.settings,
            effectiveDemoMode = effectiveDemo,
            realInstalledCount = sys.realInstalledCount,
            canInstallUnknownApps = sys.canInstallUnknownApps,
            supportsSilentUpdates = installedAppsReader.supportsSilentUpdates(),
            isUpdateAllRunning = isUpdateAllRunning
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = StoreUiState()
    )

    init {
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { settings ->
                latestSettingsFlow.value = settings
                if (catalogFlow.value.isNotEmpty()) {
                    recomputeInstalledApps()
                }
            }
        }
        loadInitialCatalog()
    }

    private fun loadInitialCatalog() {
        viewModelScope.launch {
            isLoadingFlow.value = true
            runCatching { catalogRepository.loadBundledCatalog() }
                .onSuccess { response ->
                    catalogFlow.value = response.apps
                    realInstalledCountFlow.value = installedAppsReader.countRealNonSelfInstalled(response.apps)
                    recomputeInstalledApps()
                }
            isLoadingFlow.value = false
        }
    }

    fun refreshSystemStatus() {
        canInstallUnknownAppsFlow.value = installedAppsReader.canRequestPackageInstalls()
        val catalog = catalogFlow.value
        if (catalog.isNotEmpty()) {
            realInstalledCountFlow.value = installedAppsReader.countRealNonSelfInstalled(catalog)
            recomputeInstalledApps()
        }
    }

    private fun recomputeInstalledApps() {
        val catalog = catalogFlow.value
        val settings = latestSettingsFlow.value
        val demoEnabled = settings.demoModeOverride ?: (realInstalledCountFlow.value == 0)
        installedMapFlow.value = installedAppsReader.readInstalledApps(catalog, demoEnabled)
    }

    fun onSelectTab(tab: StoreTab) {
        selectedTabFlow.value = tab
    }

    fun onSearchQueryChange(query: String) {
        searchQueryFlow.value = query
    }

    fun onSelectFilter(filter: StoreFilter) {
        selectedFilterFlow.value = filter
    }

    fun onOpenDetail(appId: String) {
        selectedAppIdFlow.value = appId
    }

    fun onDismissDetail() {
        selectedAppIdFlow.value = null
    }

    fun onOpenSettings() {
        refreshSystemStatus()
        showSettingsFlow.value = true
    }

    fun onDismissSettings() {
        showSettingsFlow.value = false
    }

    fun onInstallOrUpdate(item: StoreAppItem) {
        installerController.enqueueInstall(item.entry, isUpdate = item.hasUpdate)
    }

    fun onUpdateAll() {
        val pending = uiState.value.pendingUpdateItems
        if (pending.isEmpty()) return
        installerController.enqueueAll(pending.map { it.entry to true })
    }

    fun onCancelInstall(appId: String) {
        installerController.cancel(appId)
    }

    fun onOpenApp(item: StoreAppItem) {
        val ctx = getApplication<Application>()
        val packageId = item.entry.android?.packageId ?: return
        val launchIntent = ctx.packageManager.getLaunchIntentForPackage(packageId)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(launchIntent)
        } else if (item.installed?.isSimulated == true) {
            _snackbarEvents.tryEmit(ctx.getString(R.string.snackbar_opened_demo, item.entry.name))
        } else {
            _snackbarEvents.tryEmit(ctx.getString(R.string.snackbar_cannot_open, item.entry.name))
        }
    }

    fun onUninstallApp(item: StoreAppItem) {
        val ctx = getApplication<Application>()
        val installed = item.installed ?: return
        if (installed.isSimulated) {
            installedAppsReader.markSimulatedUninstall(item.entry.id)
            recomputeInstalledApps()
            _snackbarEvents.tryEmit(ctx.getString(R.string.snackbar_uninstalled, item.entry.name))
        } else {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.parse("package:${installed.packageId}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { ctx.startActivity(intent) }
                .onFailure {
                    _snackbarEvents.tryEmit(ctx.getString(R.string.snackbar_cannot_open, item.entry.name))
                }
        }
    }

    fun onCheckForUpdatesNow() {
        if (isRefreshingFlow.value) return
        viewModelScope.launch {
            isRefreshingFlow.value = true
            val result = catalogRepository.fetchRemoteCatalog()
            val now = System.currentTimeMillis()
            settingsRepository.setLastChecked(now)
            val ctx = getApplication<Application>()
            result.onSuccess { remote ->
                if (remote.apps.isNotEmpty()) {
                    catalogFlow.value = remote.apps
                    realInstalledCountFlow.value =
                        installedAppsReader.countRealNonSelfInstalled(remote.apps)
                    recomputeInstalledApps()
                }
                _snackbarEvents.tryEmit(ctx.getString(R.string.snackbar_catalog_updated))
            }.onFailure {
                recomputeInstalledApps()
                _snackbarEvents.tryEmit(ctx.getString(R.string.snackbar_catalog_offline))
            }
            isRefreshingFlow.value = false
        }
    }

    fun onThemeModeChange(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun onCheckFrequencyChange(frequency: CheckFrequency) {
        viewModelScope.launch {
            settingsRepository.setCheckFrequency(frequency)
        }
    }

    fun onWifiOnlyChange(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setWifiOnly(enabled)
        }
    }

    fun onToggleDemoMode(enabled: Boolean) {
        viewModelScope.launch {
            installerController.resetAll()
            if (enabled) {
                installedAppsReader.resetDemoState(catalogFlow.value)
            }
            settingsRepository.setDemoMode(enabled)
            latestSettingsFlow.value = latestSettingsFlow.value.copy(demoModeOverride = enabled)
            recomputeInstalledApps()
        }
    }

    fun emitSnackbar(message: String) {
        _snackbarEvents.tryEmit(message)
    }
}

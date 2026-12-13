package com.example.ui

import android.app.Application
import android.content.Intent
import androidx.compose.runtime.Immutable
import androidx.core.net.toUri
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
import com.example.installer.ApkDownloader
import com.example.installer.AppInstallerController
import com.example.installer.RealPackageInstallerController
import com.example.installer.SimulatedInstallerController
import com.example.worker.UpdateNotificationHelper
import com.example.worker.UpdateWorkScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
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
    val showUnknownAppsDialog: Boolean = false,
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
    private val showUnknownAppsDialogFlow = MutableStateFlow(false)
    private val canInstallUnknownAppsFlow =
        MutableStateFlow(installedAppsReader.canRequestPackageInstalls())

    private val settingsState: StateFlow<UserSettings> = settingsRepository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserSettings()
    )

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _installCompletedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 8)
    val installCompletedEvents: SharedFlow<Unit> = _installCompletedEvents.asSharedFlow()

    private val simulatedInstaller: AppInstallerController = SimulatedInstallerController(
        scope = viewModelScope,
        onInstallSuccess = { app, isUpdate ->
            installedAppsReader.markSimulatedInstall(app, demoModeEnabled = isEffectiveDemoMode())
            recomputeInstalledApps()
            _installCompletedEvents.tryEmit(Unit)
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

    private val realInstaller: AppInstallerController = RealPackageInstallerController(
        context = application,
        scope = viewModelScope,
        onInstallSuccess = { app, isUpdate ->
            refreshSystemStatus()
            _installCompletedEvents.tryEmit(Unit)
            val ctx = getApplication<Application>()
            val msg = if (isUpdate) {
                ctx.getString(R.string.snackbar_updated, app.name, app.android?.versionName.orEmpty())
            } else {
                ctx.getString(R.string.snackbar_installed, app.name)
            }
            _snackbarEvents.tryEmit(msg)
        },
        onInstallCancelled = { _, message ->
            _snackbarEvents.tryEmit(message)
        },
        onInstallError = { app, message ->
            _snackbarEvents.tryEmit("${app.name}: $message")
        }
    )

    private fun activeInstaller(): AppInstallerController =
        if (isEffectiveDemoMode()) simulatedInstaller else realInstaller

    private data class NavigationAndFilterState(
        val selectedTab: StoreTab,
        val searchQuery: String,
        val selectedFilter: StoreFilter,
        val selectedAppId: String?,
        val showSettings: Boolean,
        val showUnknownAppsDialog: Boolean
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
        combine(showSettingsFlow, showUnknownAppsDialogFlow) { settings, dialog -> settings to dialog }
    ) { tab, query, filter, detailId, dialogs ->
        NavigationAndFilterState(
            selectedTab = tab,
            searchQuery = query,
            selectedFilter = filter,
            selectedAppId = detailId,
            showSettings = dialogs.first,
            showUnknownAppsDialog = dialogs.second
        )
    }

    private val systemStatusFlow = combine(
        isLoadingFlow,
        isRefreshingFlow,
        realInstalledCountFlow,
        canInstallUnknownAppsFlow,
        settingsState
    ) { loading, refreshing, realCount, canInstall, settings ->
        SystemStatusState(loading, refreshing, realCount, canInstall, settings)
    }

    private val mergedInstallStatesFlow = combine(
        simulatedInstaller.states,
        realInstaller.states,
        settingsState,
        realInstalledCountFlow
    ) { simStates, realStates, settings, realCount ->
        val effectiveDemo = settings.demoModeOverride ?: (realCount == 0)
        if (effectiveDemo) simStates else realStates
    }

    val uiState: StateFlow<StoreUiState> = combine(
        catalogFlow,
        installedMapFlow,
        mergedInstallStatesFlow,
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
            showUnknownAppsDialog = nav.showUnknownAppsDialog,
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
        UpdateNotificationHelper.ensureChannel(application)
        viewModelScope.launch(Dispatchers.IO) {
            ApkDownloader.cleanupStaleApks(application)
        }

        viewModelScope.launch {
            settingsState.collect {
                if (catalogFlow.value.isNotEmpty()) {
                    recomputeInstalledApps()
                }
            }
        }

        viewModelScope.launch {
            settingsState
                .map { it.checkFrequency to it.wifiOnly }
                .distinctUntilChanged()
                .collect { (frequency, wifiOnly) ->
                    UpdateWorkScheduler.sync(getApplication(), frequency, wifiOnly)
                }
        }

        loadInitialCatalogAndSilentlyRefresh()
    }

    private fun isEffectiveDemoMode(): Boolean =
        settingsState.value.demoModeOverride ?: (realInstalledCountFlow.value == 0)

    private fun loadInitialCatalogAndSilentlyRefresh() {
        viewModelScope.launch {
            isLoadingFlow.value = true
            runCatching { catalogRepository.loadBundledCatalog() }
                .onSuccess { response ->
                    catalogFlow.value = response.apps
                    realInstalledCountFlow.value =
                        installedAppsReader.countRealNonSelfInstalled(response.apps)
                    recomputeInstalledApps()
                }
            isLoadingFlow.value = false

            // Silently refresh remote catalog once on launch after showing bundled apps.json immediately
            val remoteResult = catalogRepository.fetchRemoteCatalog()
            remoteResult.onSuccess { remote ->
                if (remote.apps.isNotEmpty()) {
                    catalogFlow.value = remote.apps
                    realInstalledCountFlow.value =
                        installedAppsReader.countRealNonSelfInstalled(remote.apps)
                    recomputeInstalledApps()
                    settingsRepository.setLastChecked(System.currentTimeMillis())
                }
            }
        }
    }

    fun refreshSystemStatus() {
        val canInstall = installedAppsReader.canRequestPackageInstalls()
        canInstallUnknownAppsFlow.value = canInstall
        if (canInstall && showUnknownAppsDialogFlow.value) {
            showUnknownAppsDialogFlow.value = false
        }
        val catalog = catalogFlow.value
        if (catalog.isNotEmpty()) {
            realInstalledCountFlow.value = installedAppsReader.countRealNonSelfInstalled(catalog)
            recomputeInstalledApps()
        }
    }

    private fun recomputeInstalledApps() {
        val catalog = catalogFlow.value
        installedMapFlow.value =
            installedAppsReader.readInstalledApps(catalog, isEffectiveDemoMode())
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

    fun onDismissUnknownAppsDialog() {
        showUnknownAppsDialogFlow.value = false
    }

    fun onInstallOrUpdate(item: StoreAppItem) {
        if (!isEffectiveDemoMode()) {
            val canInstall = installedAppsReader.canRequestPackageInstalls()
            canInstallUnknownAppsFlow.value = canInstall
            if (!canInstall) {
                showUnknownAppsDialogFlow.value = true
                return
            }
        }
        activeInstaller().enqueueInstall(item.entry, isUpdate = item.hasUpdate)
    }

    fun onUpdateAll() {
        val pending = uiState.value.pendingUpdateItems
        if (pending.isEmpty()) return
        if (!isEffectiveDemoMode()) {
            val canInstall = installedAppsReader.canRequestPackageInstalls()
            canInstallUnknownAppsFlow.value = canInstall
            if (!canInstall) {
                showUnknownAppsDialogFlow.value = true
                return
            }
        }
        activeInstaller().enqueueAll(pending.map { it.entry to true })
    }

    fun onCancelInstall(appId: String) {
        activeInstaller().cancel(appId)
    }

    fun onOpenApp(item: StoreAppItem) {
        val ctx = getApplication<Application>()
        val packageId = if (item.entry.isSelf) {
            ctx.packageName
        } else {
            item.entry.android?.packageId ?: return
        }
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
                data = "package:${installed.packageId}".toUri()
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
            UpdateWorkScheduler.sync(getApplication(), frequency, settingsState.value.wifiOnly)
        }
    }

    fun onWifiOnlyChange(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setWifiOnly(enabled)
            UpdateWorkScheduler.sync(getApplication(), settingsState.value.checkFrequency, enabled)
        }
    }

    fun onToggleDemoMode(enabled: Boolean) {
        viewModelScope.launch {
            simulatedInstaller.resetAll()
            realInstaller.resetAll()
            if (enabled) {
                installedAppsReader.resetDemoState(catalogFlow.value)
            } else {
                installedAppsReader.clearSessionSimulatedInstalls()
            }
            settingsRepository.setDemoMode(enabled)
        }
    }
}

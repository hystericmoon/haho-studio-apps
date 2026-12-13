package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.CatalogRepository
import com.example.data.InstalledAppsReader
import com.example.data.model.StoreAppItem
import com.example.data.model.StoreFilter
import com.example.data.model.StoreTab
import com.example.data.model.ThemeMode
import com.example.data.model.UrlSafety
import com.example.ui.StoreUiState
import com.example.ui.screens.StoreScreen
import com.example.ui.screens.UpdatesScreen
import com.example.ui.theme.HahoStoreTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `app name resource matches Haho Store`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Haho Store", context.getString(R.string.app_name))
    }

    @Test
    fun `bundled catalog parses all 15 apps with valid https URLs and sha256 hashes`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = CatalogRepository(context)
        val catalog = repository.loadBundledCatalog()

        assertEquals(1, catalog.schemaVersion)
        assertEquals("haho-store", catalog.storeAppId)
        assertEquals(15, catalog.apps.size)

        val selfApps = catalog.apps.filter { it.isSelf }
        assertEquals(1, selfApps.size)
        assertEquals("haho-store", selfApps.first().id)

        catalog.apps.forEach { app ->
            app.android?.let { android ->
                assertTrue("APK URL must be HTTPS for ${app.id}", UrlSafety.isSafeHttpsUrl(android.apkUrl))
                assertEquals("SHA-256 must be 64 hex chars for ${app.id}", 64, android.sha256.length)
            }
            app.desktop?.downloads?.forEach { dl ->
                assertTrue("Download URL must be HTTPS for ${app.id}", UrlSafety.isSafeHttpsUrl(dl.url))
            }
        }
    }

    @Test
    fun `installed apps reader seeds demo state and reflects simulated install and uninstall`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val catalog = CatalogRepository(context).loadBundledCatalog().apps
        val reader = InstalledAppsReader(context)

        val installedDemo = reader.readInstalledApps(catalog, demoModeEnabled = true)
        val items = catalog.map { StoreAppItem(it, installedDemo[it.id]) }

        // Self update + 3 pending updates (Adwam, Haho Learn, samar) + 2 up to date (Ikhfa, Ufuq)
        assertTrue(items.first { it.entry.id == "haho-store" }.hasUpdate)
        assertEquals(3, items.count { !it.entry.isSelf && it.hasUpdate })
        assertEquals(2, items.count { !it.entry.isSelf && it.isUpToDate })

        // Install HyperFragz in demo mode
        val hyperfragz = catalog.first { it.id == "hyperfragz" }
        reader.markSimulatedInstall(hyperfragz, demoModeEnabled = true)
        val afterInstall = reader.readInstalledApps(catalog, demoModeEnabled = true)
        assertNotNull(afterInstall["hyperfragz"])

        // Uninstall HyperFragz in demo mode
        reader.markSimulatedUninstall("hyperfragz")
        val afterUninstall = reader.readInstalledApps(catalog, demoModeEnabled = true)
        assertNull(afterUninstall["hyperfragz"])
    }

    @Test
    fun `store screen renders android catalog, filters, and search input`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val catalog = CatalogRepository(context).loadBundledCatalog().apps
        val installed = InstalledAppsReader(context).readInstalledApps(catalog, demoModeEnabled = true)
        val items = catalog.filterNot { it.isSelf }.map { StoreAppItem(it, installed[it.id]) }
        val androidOnly = items.filter { it.entry.isAndroidInstallable }

        var capturedFilter = StoreFilter.ALL
        var capturedQuery = ""

        composeTestRule.setContent {
            HahoStoreTheme(themeMode = ThemeMode.DARK) {
                StoreScreen(
                    uiState = StoreUiState(
                        isLoading = false,
                        selectedFilter = StoreFilter.ALL,
                        filteredStoreItems = androidOnly
                    ),
                    onSearchQueryChange = { capturedQuery = it },
                    onSelectFilter = { capturedFilter = it },
                    onAppClick = {},
                    onInstallOrUpdate = {},
                    onOpenApp = {},
                    onCancelInstall = {},
                    onRefresh = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Adwam").assertIsDisplayed()
        composeTestRule.onNodeWithTag("filter_chip_desktop").performClick()
        composeTestRule.waitForIdle()
        assertEquals(StoreFilter.DESKTOP, capturedFilter)

        composeTestRule.onNodeWithTag("store_search_input").performTextInput("perfume")
        composeTestRule.waitForIdle()
        assertEquals("perfume", capturedQuery)
    }

    @Test
    fun `updates screen renders self-update banner, pending updates count, and update all`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val catalog = CatalogRepository(context).loadBundledCatalog().apps
        val installed = InstalledAppsReader(context).readInstalledApps(catalog, demoModeEnabled = true)
        val allItems = catalog.map { StoreAppItem(it, installed[it.id]) }
        val selfItem = allItems.first { it.entry.isSelf }
        val pending = allItems.filter { !it.entry.isSelf && it.hasUpdate }
        val upToDate = allItems.filter { !it.entry.isSelf && it.isUpToDate }

        var updateAllClicked = false

        composeTestRule.setContent {
            HahoStoreTheme(themeMode = ThemeMode.DARK) {
                UpdatesScreen(
                    uiState = StoreUiState(
                        isLoading = false,
                        selectedTab = StoreTab.UPDATES,
                        selfUpdateItem = selfItem,
                        pendingUpdateItems = pending,
                        upToDateItems = upToDate,
                        totalUpdatesCount = pending.size + 1
                    ),
                    onAppClick = {},
                    onInstallOrUpdate = {},
                    onUpdateAll = { updateAllClicked = true },
                    onOpenApp = {},
                    onCancelInstall = {},
                    onCheckNow = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("self_update_banner_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("3 updates available").assertIsDisplayed()
        composeTestRule.onNodeWithTag("update_all_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(updateAllClicked)
    }
}

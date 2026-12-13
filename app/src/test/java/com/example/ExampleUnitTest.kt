package com.example

import com.example.data.model.AndroidRelease
import com.example.data.model.AppEntry
import com.example.data.model.AppInstallState
import com.example.data.model.CatalogFormatters
import com.example.data.model.CatalogResponse
import com.example.data.model.UrlSafety
import com.example.installer.SimulatedInstallerController
import java.io.File
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExampleUnitTest {

    @Test
    fun `bundled apps json parses all 15 apps with valid https URLs and sha256 hashes`() {
        val assetFile = listOf(
            File("src/main/assets/apps.json"),
            File("app/src/main/assets/apps.json")
        ).first { it.exists() }
        val json = Json {
            ignoreUnknownKeys = true
            isLenient = true
            coerceInputValues = true
        }
        val catalog = json.decodeFromString<CatalogResponse>(assetFile.readText())

        assertEquals(1, catalog.schemaVersion)
        assertEquals("haho-store", catalog.storeAppId)
        assertEquals(15, catalog.apps.size)
        assertEquals(1, catalog.apps.count { it.isSelf })
        assertEquals(8, catalog.apps.count { !it.isSelf && it.isAndroidInstallable })
        assertEquals(6, catalog.apps.count { it.isDesktopOnly })

        catalog.apps.forEach { app ->
            app.android?.let { android ->
                assertTrue("APK URL must use HTTPS for ${app.id}", UrlSafety.isSafeHttpsUrl(android.apkUrl))
                assertEquals("SHA-256 must be 64 chars for ${app.id}", 64, android.sha256.length)
            }
            app.desktop?.downloads?.forEach { dl ->
                assertTrue("Desktop URL must use HTTPS for ${app.id}", UrlSafety.isSafeHttpsUrl(dl.url))
            }
        }
    }

    @Test
    fun `formatBytes formats B KB MB GB accurately`() {
        assertEquals("0 B", CatalogFormatters.formatBytes(0))
        assertEquals("512 B", CatalogFormatters.formatBytes(512))
        assertEquals("4 KB", CatalogFormatters.formatBytes(4096))
        assertEquals("40.1 MB", CatalogFormatters.formatBytes(42_058_383))
        assertEquals("1.00 GB", CatalogFormatters.formatBytes(1_073_741_824))
    }

    @Test
    fun `formatReleaseDate parses ISO UTC timestamp`() {
        assertEquals("Dec 12, 2026", CatalogFormatters.formatReleaseDate("2026-12-12T06:42:10Z"))
        assertEquals("", CatalogFormatters.formatReleaseDate(""))
    }

    @Test
    fun `url safety strictly allows only valid https URLs`() {
        assertTrue(UrlSafety.isSafeHttpsUrl("https://github.com/hystericmoon/app-store-releases/main/apps.json"))
        assertTrue(UrlSafety.isSafeHttpsUrl("https://slicemark.vercel.app"))
        assertFalse(UrlSafety.isSafeHttpsUrl("http://example.com/app.apk"))
        assertFalse(UrlSafety.isSafeHttpsUrl("javascript:alert(1)"))
        assertFalse(UrlSafety.isSafeHttpsUrl("file:///etc/passwd"))
        assertFalse(UrlSafety.isSafeHttpsUrl(""))
        assertFalse(UrlSafety.isSafeHttpsUrl("https://example.com/has space.apk"))
    }

    @Test
    fun `sequential update all downloads one app at a time while others stay queued`() = runTest {
        val completed = mutableListOf<String>()
        val controller = SimulatedInstallerController(
            scope = this,
            onInstallSuccess = { app, _ -> completed.add(app.id) }
        )

        val app1 = sampleAndroidApp("app-1", 4_000_000L)
        val app2 = sampleAndroidApp("app-2", 4_000_000L)
        val app3 = sampleAndroidApp("app-3", 4_000_000L)

        controller.enqueueAll(listOf(app1 to true, app2 to true, app3 to true))
        runCurrent()
        advanceTimeBy(120L)

        assertTrue(controller.states.value["app-1"] is AppInstallState.Downloading)
        assertEquals(AppInstallState.Queued, controller.states.value["app-2"])
        assertEquals(AppInstallState.Queued, controller.states.value["app-3"])

        advanceUntilIdle()
        assertEquals(listOf("app-1", "app-2", "app-3"), completed)
        assertTrue(controller.states.value.isEmpty())
    }

    @Test
    fun `cancelling active download immediately advances queue to next app`() = runTest {
        val completed = mutableListOf<String>()
        val cancelled = mutableListOf<String>()
        val controller = SimulatedInstallerController(
            scope = this,
            onInstallSuccess = { app, _ -> completed.add(app.id) },
            onInstallCancelled = { app -> cancelled.add(app.id) }
        )

        val app1 = sampleAndroidApp("app-1", 10_000_000L)
        val app2 = sampleAndroidApp("app-2", 4_000_000L)

        controller.enqueueAll(listOf(app1 to false, app2 to false))
        runCurrent()
        advanceTimeBy(200L)
        assertTrue(controller.states.value["app-1"] is AppInstallState.Downloading)

        controller.cancel("app-1")
        runCurrent()
        advanceTimeBy(120L)

        assertEquals(listOf("app-1"), cancelled)
        assertFalse(controller.states.value.containsKey("app-1"))
        assertTrue(controller.states.value["app-2"] is AppInstallState.Downloading)

        advanceUntilIdle()
        assertEquals(listOf("app-2"), completed)
    }

    private fun sampleAndroidApp(id: String, sizeBytes: Long) = AppEntry(
        id = id,
        name = "App $id",
        tagline = "Sample tagline",
        description = "Sample description",
        category = "Utilities",
        platforms = listOf("android"),
        android = AndroidRelease(
            packageId = "com.example.$id",
            versionName = "1.0.1",
            versionCode = 2,
            apkUrl = "https://github.com/hystericmoon/test/releases/download/v1.0.1/$id.apk",
            sizeBytes = sizeBytes,
            sha256 = "0".repeat(64)
        )
    )
}

package com.example.data

import android.content.Context
import com.example.BuildConfig
import com.example.data.model.AppEntry
import com.example.data.model.CatalogResponse
import com.example.data.model.UrlSafety
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class CatalogRepository(
    private val context: Context,
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(false)
        .build()
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    suspend fun loadBundledCatalog(): CatalogResponse = withContext(Dispatchers.IO) {
        val raw = context.assets.open(BUNDLED_ASSET_NAME).bufferedReader().use { it.readText() }
        sanitizeCatalog(json.decodeFromString<CatalogResponse>(raw))
    }

    suspend fun fetchRemoteCatalog(): Result<CatalogResponse> = withContext(Dispatchers.IO) {
        runCatching {
            require(UrlSafety.isSafeHttpsUrl(CATALOG_URL)) { "Catalog URL must use HTTPS" }
            val request = Request.Builder()
                .url(CATALOG_URL)
                .header("Accept", "application/json")
                .header("Cache-Control", "no-cache")
                .header("User-Agent", "HahoStore/${BuildConfig.VERSION_NAME}")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("HTTP ${response.code}")
                }
                val responseBody = response.body ?: error("Empty catalog response")
                val declaredLength = responseBody.contentLength()
                if (declaredLength > MAX_CATALOG_BYTES) {
                    error("Catalog payload exceeds size limit")
                }
                val bytes = responseBody.byteStream().use { stream ->
                    val buffer = ByteArray(8 * 1024)
                    val out = java.io.ByteArrayOutputStream()
                    var total = 0
                    while (true) {
                        val read = stream.read(buffer)
                        if (read == -1) break
                        total += read
                        if (total > MAX_CATALOG_BYTES) {
                            error("Catalog payload exceeds size limit")
                        }
                        out.write(buffer, 0, read)
                    }
                    out.toString(Charsets.UTF_8.name())
                }
                val parsed = json.decodeFromString<CatalogResponse>(bytes)
                require(parsed.schemaVersion >= 1) { "Unsupported catalog schema" }
                sanitizeCatalog(parsed)
            }
        }
    }

    private fun sanitizeCatalog(raw: CatalogResponse): CatalogResponse {
        val validApps = raw.apps
            .filter { it.id.isNotBlank() && it.name.isNotBlank() }
            .distinctBy { it.id }
            .map { app -> sanitizeAppEntry(app) }
        return raw.copy(apps = validApps)
    }

    private fun sanitizeAppEntry(app: AppEntry): AppEntry {
        val safeIcon = if (UrlSafety.isSafeHttpsUrl(app.iconUrl)) app.iconUrl else ""
        val safeScreenshots = app.screenshots.filter { UrlSafety.isSafeHttpsUrl(it) }
        val safeAndroid = app.android?.takeIf {
            it.packageId.isNotBlank() && UrlSafety.isSafeHttpsUrl(it.apkUrl)
        }
        val safeDesktop = app.desktop?.let { desk ->
            val safeDownloads = desk.downloads.filter { UrlSafety.isSafeHttpsUrl(it.url) }
            if (safeDownloads.isEmpty()) null else desk.copy(downloads = safeDownloads)
        }
        return app.copy(
            iconUrl = safeIcon,
            screenshots = safeScreenshots,
            android = safeAndroid,
            desktop = safeDesktop
        )
    }

    companion object {
        const val CATALOG_URL =
            "https://raw.githubusercontent.com/hystericmoon/app-store-releases/main/apps.json"
        private const val BUNDLED_ASSET_NAME = "apps.json"
        private const val MAX_CATALOG_BYTES = 2 * 1024 * 1024 // 2 MB cap
    }
}

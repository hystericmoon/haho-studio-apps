package com.example.data

import android.content.Context
import com.example.data.model.CatalogResponse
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
        .build()
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    suspend fun loadBundledCatalog(): CatalogResponse = withContext(Dispatchers.IO) {
        val raw = context.assets.open(BUNDLED_ASSET_NAME).bufferedReader().use { it.readText() }
        json.decodeFromString<CatalogResponse>(raw)
    }

    suspend fun fetchRemoteCatalog(): Result<CatalogResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(CATALOG_URL)
                .header("Accept", "application/json")
                .header("Cache-Control", "no-cache")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("HTTP ${response.code}")
                }
                val body = response.body?.string() ?: error("Empty catalog response")
                json.decodeFromString<CatalogResponse>(body)
            }
        }
    }

    companion object {
        const val CATALOG_URL =
            "https://raw.githubusercontent.com/hystericmoon/app-store-releases/main/apps.json"
        private const val BUNDLED_ASSET_NAME = "apps.json"
    }
}

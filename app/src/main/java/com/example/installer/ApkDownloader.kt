package com.example.installer

import android.content.Context
import com.example.BuildConfig
import com.example.data.model.AppEntry
import com.example.data.model.UrlSafety
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class ApkDownloader(
    private val context: Context,
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()
) {
    private val activeCalls = ConcurrentHashMap<String, Call>()

    suspend fun downloadApk(
        app: AppEntry,
        onProgress: (Float) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val androidRelease = app.android ?: error("No Android release for ${app.name}")
        require(UrlSafety.isSafeHttpsUrl(androidRelease.apkUrl)) {
            "APK URL must use HTTPS"
        }

        val apkDir = File(context.cacheDir, APKS_DIR_NAME).apply { mkdirs() }
        val safeId = app.id.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val targetFile = File(apkDir, "$safeId-${androidRelease.versionCode}.apk")
        if (targetFile.exists()) {
            targetFile.delete()
        }

        val request = Request.Builder()
            .url(androidRelease.apkUrl)
            .header("User-Agent", "HahoStore/${BuildConfig.VERSION_NAME}")
            .build()

        val call = httpClient.newCall(request)
        activeCalls[app.id] = call

        try {
            call.execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("HTTP ${response.code}")
                }
                val body = response.body ?: throw IOException("Empty APK response")
                val declaredLength = body.contentLength()
                val totalBytes = when {
                    declaredLength > 0L -> declaredLength
                    androidRelease.sizeBytes > 0L -> androidRelease.sizeBytes
                    else -> -1L
                }

                onProgress(0f)

                body.byteStream().use { input ->
                    FileOutputStream(targetFile).use { output ->
                        val buffer = ByteArray(CHUNK_SIZE_BYTES)
                        var downloaded = 0L
                        var lastEmitMs = 0L

                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read

                            val now = System.currentTimeMillis()
                            if (now - lastEmitMs >= 50L || (totalBytes > 0L && downloaded >= totalBytes)) {
                                lastEmitMs = now
                                val progress = if (totalBytes > 0L) {
                                    (downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                                } else {
                                    0.5f
                                }
                                onProgress(progress)
                            }
                        }
                        output.flush()
                    }
                }
                onProgress(1f)
            }
            targetFile
        } catch (ce: CancellationException) {
            targetFile.delete()
            throw ce
        } catch (e: Exception) {
            targetFile.delete()
            if (call.isCanceled()) {
                throw CancellationException("Download cancelled")
            }
            throw e
        } finally {
            activeCalls.remove(app.id, call)
        }
    }

    fun cancel(appId: String) {
        activeCalls.remove(appId)?.cancel()
    }

    fun cancelAll() {
        val calls = activeCalls.values.toList()
        activeCalls.clear()
        calls.forEach { it.cancel() }
    }

    companion object {
        const val APKS_DIR_NAME = "apks"
        private const val CHUNK_SIZE_BYTES = 16 * 1024

        fun cleanupStaleApks(context: Context) {
            runCatching {
                val apkDir = File(context.cacheDir, APKS_DIR_NAME)
                if (apkDir.exists() && apkDir.isDirectory) {
                    apkDir.listFiles()?.forEach { file ->
                        if (file.isFile) {
                            file.delete()
                        }
                    }
                }
            }
        }
    }
}

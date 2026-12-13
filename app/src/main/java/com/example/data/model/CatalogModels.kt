package com.example.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable
import java.net.URI
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Immutable
@Serializable
data class CatalogResponse(
    val schemaVersion: Int = 1,
    val updatedAt: String = "",
    val storeAppId: String = "haho-store",
    val apps: List<AppEntry> = emptyList()
)

@Immutable
@Serializable
data class AppEntry(
    val id: String,
    val name: String,
    val tagline: String,
    val description: String,
    val category: String,
    val accentHex: String = "#6C9BFF",
    val isSelf: Boolean = false,
    val platforms: List<String> = emptyList(),
    val iconUrl: String = "",
    val screenshots: List<String> = emptyList(),
    val android: AndroidRelease? = null,
    val desktop: DesktopRelease? = null
) {
    val isAndroidInstallable: Boolean
        get() = android != null

    val hasDesktopOrWeb: Boolean
        get() = desktop != null && desktop.downloads.isNotEmpty()

    val isDesktopOnly: Boolean
        get() = android == null && hasDesktopOrWeb

    val displayVersion: String
        get() = when {
            android != null -> "v${android.versionName}"
            desktop != null -> {
                val ver = desktop.versionName
                if (ver.equals("Web", ignoreCase = true)) ver else "v$ver"
            }
            else -> ""
        }

    val isPrerelease: Boolean
        get() = android?.prerelease == true

    val isNewRelease: Boolean
        get() = android?.releasedAt?.let { CatalogFormatters.isWithinDays(it, 7) } == true

    val shareUrl: String
        get() = android?.apkUrl?.takeIf { it.isNotBlank() }
            ?: desktop?.downloads?.firstOrNull()?.url.orEmpty()
}

@Immutable
@Serializable
data class AndroidRelease(
    val packageId: String,
    val versionName: String,
    val versionCode: Int,
    val minSdk: Int = 24,
    val apkUrl: String,
    val sizeBytes: Long,
    val sha256: String = "",
    val releasedAt: String = "",
    val prerelease: Boolean = false,
    val changelog: String = ""
)

@Immutable
@Serializable
data class DesktopRelease(
    val versionName: String,
    val downloads: List<DesktopDownload> = emptyList()
)

@Immutable
@Serializable
data class DesktopDownload(
    val platform: String,
    val label: String,
    val url: String,
    val sizeBytes: Long? = null
)

@Immutable
data class InstalledAppInfo(
    val packageId: String,
    val versionName: String,
    val versionCode: Long,
    val isSimulated: Boolean = false,
    val isInstalledByStore: Boolean = false
)

enum class StoreFilter {
    ALL,
    INSTALLED,
    NOT_INSTALLED,
    DESKTOP
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    DARK("Dark"),
    LIGHT("Light")
}

enum class CheckFrequency(val label: String, val hours: Int) {
    EVERY_6H("Every 6h", 6),
    EVERY_12H("Every 12h", 12),
    DAILY("Daily", 24),
    MANUAL("Manual", 0)
}

enum class StoreTab {
    STORE,
    UPDATES
}

@Immutable
sealed interface AppInstallState {
    data object Idle : AppInstallState
    data object Queued : AppInstallState
    data class Downloading(val progress: Float) : AppInstallState
    data object Verifying : AppInstallState
    data object Installing : AppInstallState
    data class Installed(
        val versionName: String,
        val versionCode: Int,
        val isUpdate: Boolean
    ) : AppInstallState
    data class Error(val message: String) : AppInstallState

    val isBusy: Boolean
        get() = this is Queued || this is Downloading || this is Verifying || this is Installing
}

@Immutable
data class StoreAppItem(
    val entry: AppEntry,
    val installed: InstalledAppInfo?,
    val installState: AppInstallState = AppInstallState.Idle
) {
    val isInstalled: Boolean
        get() = installed != null

    val hasUpdate: Boolean
        get() {
            val android = entry.android ?: return false
            val current = installed ?: return false
            return android.versionCode.toLong() > current.versionCode
        }

    val isUpToDate: Boolean
        get() = isInstalled && !hasUpdate
}

object UrlSafety {
    fun isSafeHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty() || trimmed.any { it.isWhitespace() || it.isISOControl() }) {
            return false
        }
        return try {
            val parsed = URI(trimmed)
            parsed.scheme.equals("https", ignoreCase = true) && !parsed.host.isNullOrBlank()
        } catch (_: Exception) {
            false
        }
    }
}

object CatalogFormatters {
    private val isoUtcParser = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat =
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
    }

    private val releaseDateFormatter = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat =
            SimpleDateFormat("MMM d, yyyy", Locale.US)
    }

    private val checkedTimestampFormatter = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat =
            SimpleDateFormat("MMM d, HH:mm", Locale.US)
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        val kb = 1024.0
        val mb = kb * 1024.0
        val gb = mb * 1024.0
        return when {
            bytes >= gb -> String.format(Locale.US, "%.2f GB", bytes / gb)
            bytes >= mb -> String.format(Locale.US, "%.1f MB", bytes / mb)
            bytes >= kb -> String.format(Locale.US, "%.0f KB", bytes / kb)
            else -> "$bytes B"
        }
    }

    fun formatPlatformLabel(platform: String): String = when (platform.lowercase(Locale.US)) {
        "android" -> "Android"
        "macos" -> "macOS"
        "windows" -> "Windows"
        "linux" -> "Linux"
        "web" -> "Web"
        else -> platform.replaceFirstChar { it.uppercase(Locale.US) }
    }

    fun formatReleaseDate(isoTimestamp: String): String {
        if (isoTimestamp.isBlank()) return ""
        return try {
            val parsed = isoUtcParser.get()?.parse(isoTimestamp) ?: return isoTimestamp.take(10)
            releaseDateFormatter.get()?.format(parsed) ?: isoTimestamp.take(10)
        } catch (_: Exception) {
            isoTimestamp.take(10)
        }
    }

    fun isWithinDays(
        isoTimestamp: String,
        days: Int,
        nowMs: Long = System.currentTimeMillis()
    ): Boolean {
        if (isoTimestamp.isBlank() || days <= 0) return false
        return try {
            val parsed = isoUtcParser.get()?.parse(isoTimestamp) ?: return false
            val ageMs = nowMs - parsed.time
            val maxAgeMs = days.toLong() * 24L * 60L * 60L * 1000L
            // Allow up to 24h clock/timezone lead so brand-new UTC releases show "New" immediately
            ageMs >= -24L * 60L * 60L * 1000L && ageMs <= maxAgeMs
        } catch (_: Exception) {
            false
        }
    }

    fun formatCheckedTimestamp(epochMs: Long): String {
        return checkedTimestampFormatter.get()?.format(Date(epochMs)) ?: ""
    }

    fun formatMinAndroidVersion(minSdk: Int): String = when (minSdk) {
        24 -> "7.0"
        25 -> "7.1"
        26 -> "8.0"
        27 -> "8.1"
        28 -> "9"
        29 -> "10"
        30 -> "11"
        31 -> "12"
        32 -> "12L"
        33 -> "13"
        34 -> "14"
        35 -> "15"
        36 -> "16"
        else -> "API $minSdk"
    }
}

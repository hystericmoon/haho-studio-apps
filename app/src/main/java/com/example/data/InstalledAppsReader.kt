package com.example.data

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import com.example.BuildConfig
import com.example.data.model.AppEntry
import com.example.data.model.InstalledAppInfo

class InstalledAppsReader(private val context: Context) {

    private val demoOverrides = mutableMapOf<String, InstalledAppInfo>()
    private val sessionSimulatedInstalls = mutableMapOf<String, InstalledAppInfo>()
    private var demoInitialized = false

    fun readRealInstalledApps(catalog: List<AppEntry>): Map<String, InstalledAppInfo> {
        val result = mutableMapOf<String, InstalledAppInfo>()
        val pm = context.packageManager

        catalog.forEach { app ->
            val androidRelease = app.android ?: return@forEach
            if (app.isSelf) {
                result[app.id] = InstalledAppInfo(
                    packageId = context.packageName,
                    versionName = BuildConfig.VERSION_NAME,
                    versionCode = BuildConfig.VERSION_CODE.toLong(),
                    isSimulated = false,
                    isInstalledByStore = isInstalledByThisStore(context.packageName)
                )
            } else {
                val info = getPackageInfoCompat(pm, androidRelease.packageId)
                if (info != null) {
                    result[app.id] = InstalledAppInfo(
                        packageId = androidRelease.packageId,
                        versionName = info.versionName ?: "1.0",
                        versionCode = getVersionCodeCompat(info),
                        isSimulated = false,
                        isInstalledByStore = isInstalledByThisStore(androidRelease.packageId)
                    )
                }
            }
        }
        return result
    }

    fun countRealNonSelfInstalled(catalog: List<AppEntry>): Int {
        val pm = context.packageManager
        return catalog.count { app ->
            val androidRelease = app.android
            !app.isSelf && androidRelease != null && getPackageInfoCompat(pm, androidRelease.packageId) != null
        }
    }

    fun readInstalledApps(
        catalog: List<AppEntry>,
        demoModeEnabled: Boolean
    ): Map<String, InstalledAppInfo> {
        val realInstalled = readRealInstalledApps(catalog)
        val merged = LinkedHashMap<String, InstalledAppInfo>(realInstalled)

        if (demoModeEnabled) {
            if (!demoInitialized) {
                seedDemoState(catalog)
            }
            demoOverrides.forEach { (appId, info) ->
                if (!merged.containsKey(appId) || appId == "haho-store") {
                    merged[appId] = info
                }
            }
        } else {
            sessionSimulatedInstalls.forEach { (appId, info) ->
                val existing = merged[appId]
                if (existing == null || info.versionCode > existing.versionCode) {
                    merged[appId] = info
                }
            }
        }
        return merged
    }

    fun markSimulatedInstall(app: AppEntry, demoModeEnabled: Boolean) {
        val androidRelease = app.android ?: return
        val info = InstalledAppInfo(
            packageId = if (app.isSelf) context.packageName else androidRelease.packageId,
            versionName = androidRelease.versionName,
            versionCode = androidRelease.versionCode.toLong(),
            isSimulated = true,
            isInstalledByStore = supportsSilentUpdates()
        )
        if (demoModeEnabled) {
            demoOverrides[app.id] = info
        } else {
            sessionSimulatedInstalls[app.id] = info
        }
    }

    fun markSimulatedUninstall(appId: String) {
        demoOverrides.remove(appId)
        sessionSimulatedInstalls.remove(appId)
    }

    fun resetDemoState(catalog: List<AppEntry>) {
        demoOverrides.clear()
        sessionSimulatedInstalls.clear()
        demoInitialized = false
        seedDemoState(catalog)
    }

    fun clearSessionSimulatedInstalls() {
        sessionSimulatedInstalls.clear()
    }

    private fun seedDemoState(catalog: List<AppEntry>) {
        demoInitialized = true
        val byId = catalog.associateBy { it.id }

        val silentCapable = supportsSilentUpdates()
        byId["haho-store"]?.android?.let {
            demoOverrides["haho-store"] = InstalledAppInfo(
                packageId = context.packageName,
                versionName = "1.0.0",
                versionCode = 1L,
                isSimulated = true,
                isInstalledByStore = silentCapable
            )
        }

        byId["adwam"]?.android?.let {
            demoOverrides["adwam"] = InstalledAppInfo(
                packageId = it.packageId,
                versionName = "1.32.1",
                versionCode = (it.versionCode - 3).coerceAtLeast(1).toLong(),
                isSimulated = true,
                isInstalledByStore = silentCapable
            )
        }
        byId["haho-learn"]?.android?.let {
            demoOverrides["haho-learn"] = InstalledAppInfo(
                packageId = it.packageId,
                versionName = "1.10",
                versionCode = (it.versionCode - 2).coerceAtLeast(1).toLong(),
                isSimulated = true,
                isInstalledByStore = false
            )
        }
        byId["samar"]?.android?.let {
            demoOverrides["samar"] = InstalledAppInfo(
                packageId = it.packageId,
                versionName = "1.2",
                versionCode = (it.versionCode - 1).coerceAtLeast(1).toLong(),
                isSimulated = true,
                isInstalledByStore = false
            )
        }

        byId["ikhfa"]?.android?.let {
            demoOverrides["ikhfa"] = InstalledAppInfo(
                packageId = it.packageId,
                versionName = it.versionName,
                versionCode = it.versionCode.toLong(),
                isSimulated = true,
                isInstalledByStore = silentCapable
            )
        }
        byId["ufuq"]?.android?.let {
            demoOverrides["ufuq"] = InstalledAppInfo(
                packageId = it.packageId,
                versionName = it.versionName,
                versionCode = it.versionCode.toLong(),
                isSimulated = true,
                isInstalledByStore = silentCapable
            )
        }
    }

    fun canRequestPackageInstalls(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun supportsSilentUpdates(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    }

    fun isInstalledByThisStore(packageId: String): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
        return try {
            val sourceInfo = context.packageManager.getInstallSourceInfo(packageId)
            sourceInfo.installingPackageName == context.packageName
        } catch (_: Exception) {
            false
        }
    }

    @Suppress("DEPRECATION")
    private fun getPackageInfoCompat(pm: PackageManager, packageId: String): PackageInfo? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageId, PackageManager.PackageInfoFlags.of(0))
            } else {
                pm.getPackageInfo(packageId, 0)
            }
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }
    }

    @Suppress("DEPRECATION")
    private fun getVersionCodeCompat(info: PackageInfo): Long {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.longVersionCode
        } else {
            info.versionCode.toLong()
        }
    }
}

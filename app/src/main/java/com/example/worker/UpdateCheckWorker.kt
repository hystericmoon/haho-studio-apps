package com.example.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.CatalogRepository
import com.example.data.InstalledAppsReader
import com.example.data.SettingsRepository

class UpdateCheckWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val catalogRepository = CatalogRepository(applicationContext)
        val installedAppsReader = InstalledAppsReader(applicationContext)
        val settingsRepository = SettingsRepository(applicationContext)

        val fetchResult = catalogRepository.fetchRemoteCatalog()
        val remoteCatalog = fetchResult.getOrNull() ?: return Result.retry()

        settingsRepository.setLastChecked(System.currentTimeMillis())

        val realInstalled = installedAppsReader.readRealInstalledApps(remoteCatalog.apps)
        val updatableAppNames = remoteCatalog.apps.mapNotNull { app ->
            val androidRelease = app.android ?: return@mapNotNull null
            val installed = realInstalled[app.id] ?: return@mapNotNull null
            if (androidRelease.versionCode.toLong() > installed.versionCode) {
                app.name
            } else {
                null
            }
        }

        if (updatableAppNames.isNotEmpty()) {
            UpdateNotificationHelper.postUpdatesAvailableNotification(
                context = applicationContext,
                updatedAppNames = updatableAppNames
            )
        }

        return Result.success()
    }
}

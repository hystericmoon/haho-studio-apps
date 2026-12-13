package com.example.installer

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import com.example.R
import com.example.data.model.AppEntry
import com.example.data.model.AppInstallState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream

private data class RealQueuedTask(
    val app: AppEntry,
    val isUpdate: Boolean
)

class RealPackageInstallerController(
    private val context: Context,
    private val scope: CoroutineScope,
    private val apkDownloader: ApkDownloader = ApkDownloader(context),
    private val onInstallSuccess: (AppEntry, Boolean) -> Unit,
    private val onInstallCancelled: (AppEntry, String) -> Unit,
    private val onInstallError: (AppEntry, String) -> Unit
) : AppInstallerController {

    private val _states = MutableStateFlow<Map<String, AppInstallState>>(emptyMap())
    override val states: StateFlow<Map<String, AppInstallState>> = _states.asStateFlow()

    private val queue = ArrayDeque<RealQueuedTask>()
    private var activeTask: RealQueuedTask? = null
    private var activeJob: Job? = null
    private var activeSessionId: Int = -1

    override fun enqueueInstall(app: AppEntry, isUpdate: Boolean) {
        if (app.android == null) return
        val currentState = _states.value[app.id]
        if (currentState != null && currentState.isBusy) return
        if (activeTask?.app?.id == app.id || queue.any { it.app.id == app.id }) return

        queue.addLast(RealQueuedTask(app, isUpdate))
        setAppState(app.id, AppInstallState.Queued)
        pumpQueue()
    }

    override fun enqueueAll(apps: List<Pair<AppEntry, Boolean>>) {
        apps.forEach { (app, isUpdate) ->
            if (app.android != null) {
                val currentState = _states.value[app.id]
                val alreadyPending = activeTask?.app?.id == app.id || queue.any { it.app.id == app.id }
                if (!alreadyPending && (currentState == null || !currentState.isBusy)) {
                    queue.addLast(RealQueuedTask(app, isUpdate))
                    setAppState(app.id, AppInstallState.Queued)
                }
            }
        }
        pumpQueue()
    }

    override fun cancel(appId: String) {
        val removedFromQueue = queue.firstOrNull { it.app.id == appId }
        if (removedFromQueue != null) {
            queue.remove(removedFromQueue)
            setAppState(appId, AppInstallState.Idle)
            onInstallCancelled(removedFromQueue.app, context.getString(R.string.snackbar_cancelled))
            return
        }

        val current = activeTask
        if (current?.app?.id == appId) {
            apkDownloader.cancel(appId)
            abandonSessionQuietly(activeSessionId)
            activeSessionId = -1
            activeJob?.cancel()
            activeJob = null
            activeTask = null
            setAppState(appId, AppInstallState.Idle)
            onInstallCancelled(current.app, context.getString(R.string.snackbar_cancelled))
            pumpQueue()
        }
    }

    override fun resetAll() {
        apkDownloader.cancelAll()
        abandonSessionQuietly(activeSessionId)
        activeSessionId = -1
        activeJob?.cancel()
        activeJob = null
        activeTask = null
        queue.clear()
        _states.value = emptyMap()
    }

    private fun pumpQueue() {
        if (activeJob?.isActive == true) return
        val next = queue.removeFirstOrNull() ?: return
        activeTask = next

        activeJob = scope.launch {
            val androidRelease = next.app.android ?: return@launch
            var downloadedFile: File? = null
            var resultCollectorJob: Job? = null

            try {
                // 1. Stream download APK with live progress
                setAppState(next.app.id, AppInstallState.Downloading(0f))
                downloadedFile = apkDownloader.downloadApk(next.app) { progress ->
                    setAppState(next.app.id, AppInstallState.Downloading(progress))
                }

                // 2. Verify SHA-256 digest when present
                setAppState(next.app.id, AppInstallState.Verifying)
                val verified = Sha256Verifier.verify(downloadedFile, androidRelease.sha256)
                if (!verified) {
                    downloadedFile.delete()
                    val msg = context.getString(R.string.error_checksum_mismatch)
                    setAppState(next.app.id, AppInstallState.Error(msg))
                    onInstallError(next.app, msg)
                    return@launch
                }

                // 3. Commit PackageInstaller session
                setAppState(next.app.id, AppInstallState.Installing)
                val targetPackage = if (next.app.isSelf) {
                    context.packageName
                } else {
                    androidRelease.packageId
                }

                val sessionDeferred = CompletableDeferred<InstallResultEvent>()
                var expectedSessionId = -1

                // Subscribe before committing so no broadcast result can be missed
                resultCollectorJob = launch {
                    InstallResultBus.events.collect { event ->
                        val matchesSession = expectedSessionId != -1 && event.sessionId == expectedSessionId
                        val matchesApp = event.appId == next.app.id
                        if (matchesSession || matchesApp) {
                            sessionDeferred.complete(event)
                        }
                    }
                }

                expectedSessionId = commitInstallSession(
                    app = next.app,
                    targetPackageName = targetPackage,
                    apkFile = downloadedFile
                )
                activeSessionId = expectedSessionId

                val result = sessionDeferred.await()
                activeSessionId = -1
                downloadedFile.delete()

                when (result.status) {
                    PackageInstaller.STATUS_SUCCESS -> {
                        onInstallSuccess(next.app, next.isUpdate)
                        setAppState(
                            next.app.id,
                            AppInstallState.Installed(
                                versionName = androidRelease.versionName,
                                versionCode = androidRelease.versionCode,
                                isUpdate = next.isUpdate
                            )
                        )
                        delay(260L)
                        setAppState(next.app.id, AppInstallState.Idle)
                    }

                    PackageInstaller.STATUS_FAILURE_ABORTED -> {
                        setAppState(next.app.id, AppInstallState.Idle)
                        onInstallCancelled(
                            next.app,
                            context.getString(R.string.snackbar_install_cancelled)
                        )
                    }

                    PackageInstaller.STATUS_FAILURE_CONFLICT,
                    PackageInstaller.STATUS_FAILURE_INCOMPATIBLE -> {
                        val msg = context.getString(R.string.error_signing_conflict)
                        setAppState(next.app.id, AppInstallState.Error(msg))
                        onInstallError(next.app, msg)
                    }

                    PackageInstaller.STATUS_FAILURE_STORAGE -> {
                        val msg = context.getString(R.string.error_storage_full)
                        setAppState(next.app.id, AppInstallState.Error(msg))
                        onInstallError(next.app, msg)
                    }

                    else -> {
                        val msg = result.statusMessage?.takeIf { it.isNotBlank() }
                            ?: "Installation failed (code ${result.status})"
                        setAppState(next.app.id, AppInstallState.Error(msg))
                        onInstallError(next.app, msg)
                    }
                }
            } catch (_: CancellationException) {
                downloadedFile?.delete()
                abandonSessionQuietly(activeSessionId)
                activeSessionId = -1
                setAppState(next.app.id, AppInstallState.Idle)
            } catch (e: Exception) {
                downloadedFile?.delete()
                abandonSessionQuietly(activeSessionId)
                activeSessionId = -1
                val msg = e.message?.takeIf { it.isNotBlank() } ?: "Install failed"
                setAppState(next.app.id, AppInstallState.Error(msg))
                onInstallError(next.app, msg)
            } finally {
                resultCollectorJob?.cancel()
                if (activeTask?.app?.id == next.app.id) {
                    activeTask = null
                    activeJob = null
                }
                pumpQueue()
            }
        }
    }

    private suspend fun commitInstallSession(
        app: AppEntry,
        targetPackageName: String,
        apkFile: File
    ): Int = withContext(Dispatchers.IO) {
        val packageInstaller = context.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
            setAppPackageName(targetPackageName)
            setSize(apkFile.length())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
            }
        }

        val sessionId = packageInstaller.createSession(params)
        var session: PackageInstaller.Session? = null
        try {
            session = packageInstaller.openSession(sessionId)
            session.openWrite("base.apk", 0, apkFile.length()).use { outStream ->
                FileInputStream(apkFile).use { inStream ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = inStream.read(buffer)
                        if (read == -1) break
                        outStream.write(buffer, 0, read)
                    }
                }
                session.fsync(outStream)
            }

            val callbackIntent = Intent(context, InstallResultReceiver::class.java).apply {
                putExtra(InstallResultReceiver.EXTRA_APP_ID, app.id)
                putExtra(InstallResultReceiver.EXTRA_PACKAGE_NAME, targetPackageName)
            }
            val pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                sessionId,
                callbackIntent,
                pendingFlags
            )

            session.commit(pendingIntent.intentSender)
            sessionId
        } catch (e: Exception) {
            runCatching { session?.abandon() }
            runCatching { packageInstaller.abandonSession(sessionId) }
            throw e
        } finally {
            runCatching { session?.close() }
        }
    }

    private fun abandonSessionQuietly(sessionId: Int) {
        if (sessionId == -1) return
        runCatching {
            context.packageManager.packageInstaller.abandonSession(sessionId)
        }
    }

    private fun setAppState(appId: String, state: AppInstallState) {
        _states.update { current ->
            if (state is AppInstallState.Idle) {
                current - appId
            } else {
                current + (appId to state)
            }
        }
    }
}

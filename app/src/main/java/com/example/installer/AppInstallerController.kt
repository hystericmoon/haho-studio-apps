package com.example.installer

import com.example.data.model.AppEntry
import com.example.data.model.AppInstallState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

interface AppInstallerController {
    val states: StateFlow<Map<String, AppInstallState>>
    fun enqueueInstall(app: AppEntry, isUpdate: Boolean)
    fun enqueueAll(apps: List<Pair<AppEntry, Boolean>>)
    fun cancel(appId: String)
    fun resetAll()
}

private data class QueuedInstallTask(
    val app: AppEntry,
    val isUpdate: Boolean
)

class SimulatedInstallerController(
    private val scope: CoroutineScope,
    private val onInstallSuccess: (AppEntry, Boolean) -> Unit,
    private val onInstallCancelled: (AppEntry) -> Unit = {}
) : AppInstallerController {

    private val _states = MutableStateFlow<Map<String, AppInstallState>>(emptyMap())
    override val states: StateFlow<Map<String, AppInstallState>> = _states.asStateFlow()

    private val queue = ArrayDeque<QueuedInstallTask>()
    private var activeTask: QueuedInstallTask? = null
    private var activeJob: Job? = null

    override fun enqueueInstall(app: AppEntry, isUpdate: Boolean) {
        if (app.android == null) return
        val currentState = _states.value[app.id]
        if (currentState != null && currentState.isBusy) return
        if (activeTask?.app?.id == app.id || queue.any { it.app.id == app.id }) return

        queue.addLast(QueuedInstallTask(app, isUpdate))
        setAppState(app.id, AppInstallState.Queued)
        pumpQueue()
    }

    override fun enqueueAll(apps: List<Pair<AppEntry, Boolean>>) {
        apps.forEach { (app, isUpdate) ->
            if (app.android != null) {
                val currentState = _states.value[app.id]
                val alreadyPending = activeTask?.app?.id == app.id || queue.any { it.app.id == app.id }
                if (!alreadyPending && (currentState == null || !currentState.isBusy)) {
                    queue.addLast(QueuedInstallTask(app, isUpdate))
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
            onInstallCancelled(removedFromQueue.app)
            return
        }

        val current = activeTask
        if (current?.app?.id == appId) {
            activeJob?.cancel()
            activeJob = null
            activeTask = null
            setAppState(appId, AppInstallState.Idle)
            onInstallCancelled(current.app)
            pumpQueue()
        }
    }

    override fun resetAll() {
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
            try {
                // Scale download duration gently with APK size (1.4s to 2.6s)
                val sizeMb = (androidRelease.sizeBytes / (1024.0 * 1024.0)).coerceIn(2.0, 50.0)
                val totalDownloadMs = (1400.0 + sizeMb * 24.0).roundToLong()
                val steps = 36
                val stepDelay = (totalDownloadMs / steps).coerceAtLeast(32L)

                for (step in 1..steps) {
                    val progress = step / steps.toFloat()
                    setAppState(next.app.id, AppInstallState.Downloading(progress))
                    delay(stepDelay)
                }

                setAppState(next.app.id, AppInstallState.Verifying)
                delay(520L)

                setAppState(next.app.id, AppInstallState.Installing)
                delay(680L)

                onInstallSuccess(next.app, next.isUpdate)
                setAppState(
                    next.app.id,
                    AppInstallState.Installed(
                        versionName = androidRelease.versionName,
                        versionCode = androidRelease.versionCode,
                        isUpdate = next.isUpdate
                    )
                )
                delay(240L)
                setAppState(next.app.id, AppInstallState.Idle)
            } catch (_: CancellationException) {
                setAppState(next.app.id, AppInstallState.Idle)
            } catch (e: Exception) {
                setAppState(next.app.id, AppInstallState.Error(e.message ?: "Install failed"))
            } finally {
                if (activeTask?.app?.id == next.app.id) {
                    activeTask = null
                    activeJob = null
                }
                pumpQueue()
            }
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

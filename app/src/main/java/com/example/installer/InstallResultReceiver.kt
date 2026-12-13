package com.example.installer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

data class InstallResultEvent(
    val sessionId: Int,
    val appId: String,
    val packageName: String,
    val status: Int,
    val statusMessage: String?
)

object InstallResultBus {
    private val _events = MutableSharedFlow<InstallResultEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<InstallResultEvent> = _events.asSharedFlow()

    fun emit(event: InstallResultEvent) {
        _events.tryEmit(event)
    }
}

class InstallResultReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(
            PackageInstaller.EXTRA_STATUS,
            PackageInstaller.STATUS_FAILURE
        )
        val sessionId = intent.getIntExtra(PackageInstaller.EXTRA_SESSION_ID, -1)
        val statusMessage = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
        val appId = intent.getStringExtra(EXTRA_APP_ID).orEmpty()
        val packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME).orEmpty()

        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            val confirmIntent = getConfirmIntentCompat(intent)
            if (confirmIntent != null) {
                confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching {
                    context.startActivity(confirmIntent)
                }.onFailure { error ->
                    InstallResultBus.emit(
                        InstallResultEvent(
                            sessionId = sessionId,
                            appId = appId,
                            packageName = packageName,
                            status = PackageInstaller.STATUS_FAILURE,
                            statusMessage = error.message ?: "Could not launch installer prompt"
                        )
                    )
                }
            } else {
                InstallResultBus.emit(
                    InstallResultEvent(
                        sessionId = sessionId,
                        appId = appId,
                        packageName = packageName,
                        status = PackageInstaller.STATUS_FAILURE,
                        statusMessage = "Missing install confirmation intent"
                    )
                )
            }
            return
        }

        InstallResultBus.emit(
            InstallResultEvent(
                sessionId = sessionId,
                appId = appId,
                packageName = packageName,
                status = status,
                statusMessage = statusMessage
            )
        )
    }

    @Suppress("DEPRECATION")
    private fun getConfirmIntentCompat(intent: Intent): Intent? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
        } else {
            intent.getParcelableExtra(Intent.EXTRA_INTENT)
        }
    }

    companion object {
        const val EXTRA_APP_ID = "com.example.installer.EXTRA_APP_ID"
        const val EXTRA_PACKAGE_NAME = "com.example.installer.EXTRA_PACKAGE_NAME"
    }
}

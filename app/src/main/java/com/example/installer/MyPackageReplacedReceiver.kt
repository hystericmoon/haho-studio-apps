package com.example.installer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.worker.UpdateNotificationHelper

class MyPackageReplacedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        ApkDownloader.cleanupStaleApks(context)
        UpdateNotificationHelper.postSelfUpdatedNotification(context)
    }
}

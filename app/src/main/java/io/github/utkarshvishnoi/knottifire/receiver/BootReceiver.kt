package io.github.utkarshvishnoi.knottifire.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.github.utkarshvishnoi.knottifire.service.NotificationListenerService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val serviceIntent = Intent(context, NotificationListenerService::class.java)

            context.startForegroundService(serviceIntent)
        }
    }
}
package io.github.utkarshvishnoi.knottifire

import android.app.Application
import android.content.Intent
import io.github.utkarshvishnoi.knottifire.service.NotificationListenerService
import io.github.utkarshvishnoi.knottifire.worker.CleanupWorker

class KnottifireApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        // Start background service
        startBackgroundService()

        // Schedule cleanup worker
        CleanupWorker.schedule(this)
    }

    private fun startBackgroundService() {
        val serviceIntent = Intent(this, NotificationListenerService::class.java)

        startForegroundService(serviceIntent)
    }
}
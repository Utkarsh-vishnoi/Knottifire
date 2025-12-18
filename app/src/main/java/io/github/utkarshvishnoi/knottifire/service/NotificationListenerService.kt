package io.github.utkarshvishnoi.knottifire.service

import android.app.*
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import io.github.utkarshvishnoi.knottifire.R
import io.github.utkarshvishnoi.knottifire.receiver.ServiceRestartReceiver
import io.github.utkarshvishnoi.knottifire.ui.MainActivity

class NotificationListenerService : Service() {

    companion object {
        const val CHANNEL_ID = "KnottifireServiceChannel"
        const val NOTIFICATION_ID = 1
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = createServiceNotification()
        startForeground(NOTIFICATION_ID, notification)

        // Service is running - FCM will handle message delivery
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        // Restart service
        val restartIntent = Intent(applicationContext, ServiceRestartReceiver::class.java)
        sendBroadcast(restartIntent)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Knottifire Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps Knottifire running in background"
            }

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }

    private fun createServiceNotification(): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Knottifire Active")
            .setContentText("Listening for notifications")
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }
}
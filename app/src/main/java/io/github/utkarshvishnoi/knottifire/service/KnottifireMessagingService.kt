package io.github.utkarshvishnoi.knottifire.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.bumptech.glide.Glide
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import io.github.utkarshvishnoi.knottifire.R
import io.github.utkarshvishnoi.knottifire.data.database.AppDatabase
import io.github.utkarshvishnoi.knottifire.data.model.NotificationRecord
import io.github.utkarshvishnoi.knottifire.ui.NotificationDetailActivity
import io.github.utkarshvishnoi.knottifire.util.ApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID
import androidx.core.net.toUri

class KnottifireMessagingService : FirebaseMessagingService() {

    companion object {
        const val CHANNEL_ID = "KnottifireNotifications"
        private const val TAG = "KnottifireMessaging"
    }

    private val database by lazy { AppDatabase.getDatabase(this) }
    private val notificationDao by lazy { database.notificationDao() }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "New FCM token: $token")
        // Send token to N8N backend
        CoroutineScope(Dispatchers.IO).launch {
            ApiClient.registerToken(token)
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.d(TAG, "Message received from: ${remoteMessage.from}")

        remoteMessage.data.let { data ->
            if (data.isNotEmpty()) {
                handleNotification(data)
            }
        }
    }

    private fun handleNotification(data: Map<String, String>) {
        val notificationId = data["notificationId"] ?: UUID.randomUUID().toString()
        val title = data["title"] ?: "Knottifire"
        val message = data["message"] ?: ""
        val imageUrl = data["image"]
        val isDismissible = data["isDismissible"]?.toBoolean() ?: true
        val ctaEnabled = data["ctaEnabled"]?.toBoolean() ?: false
        val ctaType = data["ctaType"]
        val ctaTarget = data["ctaTarget"]

        // Save to database
        val record = NotificationRecord(
            id = notificationId,
            title = title,
            message = message,
            imageUrl = imageUrl,
            isDismissible = isDismissible,
            ctaEnabled = ctaEnabled,
            ctaType = ctaType,
            ctaTarget = ctaTarget,
            receivedAt = System.currentTimeMillis(),
            readAt = null,
            deliveryConfirmed = false
        )

        CoroutineScope(Dispatchers.IO).launch {
            notificationDao.insertNotification(record)

            // Send delivery confirmation
            ApiClient.confirmDelivery(notificationId)

            // Update confirmation status
            notificationDao.updateNotification(record.copy(deliveryConfirmed = true))
        }

        // Display Android notification
        displayNotification(record)
    }

    private fun displayNotification(notification: NotificationRecord) {
        createNotificationChannel()

        val intent = Intent(this, NotificationDetailActivity::class.java).apply {
            putExtra("notification_id", notification.id)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            this, notification.id.hashCode(), intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(notification.title)
            .setContentText(notification.message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(notification.isDismissible)
            .setOngoing(!notification.isDismissible)

        // Load and set image if available
        notification.imageUrl?.let { url ->
            try {
                val bitmap: Bitmap = Glide.with(this)
                    .asBitmap()
                    .load(url)
                    .submit()
                    .get()
                builder.setLargeIcon(bitmap)
                builder.setStyle(
                    NotificationCompat.BigPictureStyle()
                        .bigPicture(bitmap)
                        .bigLargeIcon(null as Bitmap?)
                )
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load image: ${e.message}")
            }
        }

        // Add CTA button if enabled
        if (notification.ctaEnabled && notification.ctaTarget != null) {
            val ctaIntent = when (notification.ctaType) {
                "web" -> Intent(Intent.ACTION_VIEW, notification.ctaTarget.toUri())
                "app" -> packageManager.getLaunchIntentForPackage(notification.ctaTarget)
                else -> null
            }

            ctaIntent?.let {
                val ctaPendingIntent = PendingIntent.getActivity(
                    this,
                    (notification.id.hashCode() + 1),
                    it,
                    PendingIntent.FLAG_IMMUTABLE
                )
                builder.addAction(0, "Open", ctaPendingIntent)
            }
        }

        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(notification.id.hashCode(), builder.build())
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Knottifire Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications from Knottifire"
            }

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}
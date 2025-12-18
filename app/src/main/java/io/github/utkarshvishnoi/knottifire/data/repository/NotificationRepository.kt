package io.github.utkarshvishnoi.knottifire.data.repository

import androidx.lifecycle.LiveData
import io.github.utkarshvishnoi.knottifire.data.database.NotificationDao
import io.github.utkarshvishnoi.knottifire.data.model.NotificationRecord

class NotificationRepository(private val notificationDao: NotificationDao) {

    val allNotifications: LiveData<List<NotificationRecord>> = notificationDao.getAllNotifications()

    suspend fun insertNotification(notification: NotificationRecord) {
        notificationDao.insertNotification(notification)
    }

    suspend fun getNotificationById(id: String): NotificationRecord? {
        return notificationDao.getNotificationById(id)
    }

    suspend fun updateNotification(notification: NotificationRecord) {
        notificationDao.updateNotification(notification)
    }

    suspend fun deleteOldNotifications(retentionDays: Int) {
        val cutoffTime = System.currentTimeMillis() - (retentionDays * 24 * 60 * 60 * 1000L)
        notificationDao.deleteOldNotifications(cutoffTime)
    }

    suspend fun getNotificationCount(): Int {
        return notificationDao.getNotificationCount()
    }
}
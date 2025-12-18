package io.github.utkarshvishnoi.knottifire.data.database

import androidx.lifecycle.LiveData
import androidx.room.*
import io.github.utkarshvishnoi.knottifire.data.model.NotificationRecord

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY receivedAt DESC")
    fun getAllNotifications(): LiveData<List<NotificationRecord>>

    @Query("SELECT * FROM notifications WHERE id = :id")
    suspend fun getNotificationById(id: String): NotificationRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationRecord)

    @Update
    suspend fun updateNotification(notification: NotificationRecord)

    @Query("DELETE FROM notifications WHERE receivedAt < :cutoffTime")
    suspend fun deleteOldNotifications(cutoffTime: Long)

    @Query("SELECT COUNT(*) FROM notifications")
    suspend fun getNotificationCount(): Int
}
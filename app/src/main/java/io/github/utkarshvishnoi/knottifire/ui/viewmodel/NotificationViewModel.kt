package io.github.utkarshvishnoi.knottifire.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import io.github.utkarshvishnoi.knottifire.data.database.AppDatabase
import io.github.utkarshvishnoi.knottifire.data.model.NotificationRecord
import io.github.utkarshvishnoi.knottifire.data.repository.NotificationRepository
import kotlinx.coroutines.launch

class NotificationViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NotificationRepository
    val notifications: LiveData<List<NotificationRecord>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = NotificationRepository(database.notificationDao())
        notifications = repository.allNotifications
    }

    suspend fun getNotificationById(id: String): NotificationRecord? {
        return repository.getNotificationById(id)
    }

    fun markAsRead(id: String) {
        viewModelScope.launch {
            val notification = repository.getNotificationById(id)
            notification?.let {
                if (it.readAt == null) {
                    repository.updateNotification(
                        it.copy(readAt = System.currentTimeMillis())
                    )
                }
            }
        }
    }
}
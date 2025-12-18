package io.github.utkarshvishnoi.knottifire.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class NotificationRecord(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val imageUrl: String?,
    val isDismissible: Boolean,
    val ctaEnabled: Boolean,
    val ctaType: String?, // "web" or "app"
    val ctaTarget: String?,
    val receivedAt: Long,
    val readAt: Long?,
    val deliveryConfirmed: Boolean
)
package io.github.utkarshvishnoi.knottifire.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import io.github.utkarshvishnoi.knottifire.data.model.NotificationRecord
import io.github.utkarshvishnoi.knottifire.databinding.ItemNotificationBinding
import java.text.SimpleDateFormat
import java.util.*

class NotificationAdapter(
    private val onClick: (NotificationRecord) -> Unit
) : ListAdapter<NotificationRecord, NotificationAdapter.NotificationViewHolder>(NotificationDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val binding = ItemNotificationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return NotificationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.bind(getItem(position), onClick)
    }

    class NotificationViewHolder(
        private val binding: ItemNotificationBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(notification: NotificationRecord, onClick: (NotificationRecord) -> Unit) {
            binding.title.text = notification.title
            binding.message.text = notification.message
            binding.timestamp.text = formatTimestamp(notification.receivedAt)

            // Highlight unread notifications
            binding.root.alpha = if (notification.readAt == null) 1.0f else 0.7f

            binding.root.setOnClickListener {
                onClick(notification)
            }
        }

        private fun formatTimestamp(timestamp: Long): String {
            val now = System.currentTimeMillis()
            val diff = now - timestamp

            return when {
                diff < 60000 -> "Just now"
                diff < 3600000 -> "${diff / 60000}m ago"
                diff < 86400000 -> "${diff / 3600000}h ago"
                else -> {
                    val sdf = SimpleDateFormat("MMM dd", Locale.getDefault())
                    sdf.format(Date(timestamp))
                }
            }
        }
    }

    class NotificationDiffCallback : DiffUtil.ItemCallback<NotificationRecord>() {
        override fun areItemsTheSame(oldItem: NotificationRecord, newItem: NotificationRecord): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: NotificationRecord, newItem: NotificationRecord): Boolean {
            return oldItem == newItem
        }
    }
}
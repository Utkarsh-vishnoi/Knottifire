package io.github.utkarshvishnoi.knottifire.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import io.github.utkarshvishnoi.knottifire.databinding.ActivityNotificationDetailBinding
import io.github.utkarshvishnoi.knottifire.ui.viewmodel.NotificationViewModel
import kotlinx.coroutines.launch

class NotificationDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotificationDetailBinding
    private lateinit var viewModel: NotificationViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewModel = ViewModelProvider(this)[NotificationViewModel::class.java]

        val notificationId = intent.getStringExtra("notification_id")
        if (notificationId != null) {
            loadNotification(notificationId)
        }
    }

    private fun loadNotification(id: String) {
        lifecycleScope.launch {
            val notification = viewModel.getNotificationById(id)

            notification?.let {
                binding.title.text = it.title
                binding.message.text = it.message
                binding.timestamp.text = formatTimestamp(it.receivedAt)

                // Load image if available
                if (!it.imageUrl.isNullOrEmpty()) {
                    binding.image.visibility = View.VISIBLE
                    Glide.with(this@NotificationDetailActivity)
                        .load(it.imageUrl)
                        .into(binding.image)
                } else {
                    binding.image.visibility = View.GONE
                }

                // Setup CTA button
                if (it.ctaEnabled && it.ctaTarget != null) {
                    binding.ctaButton.visibility = View.VISIBLE
                    binding.ctaButton.setOnClickListener { _ ->
                        handleCTA(it.ctaType, it.ctaTarget)
                    }
                } else {
                    binding.ctaButton.visibility = View.GONE
                }

                // Mark as read
                viewModel.markAsRead(id)
            }
        }
    }

    private fun handleCTA(type: String?, target: String) {
        val intent = when (type) {
            "web" -> Intent(Intent.ACTION_VIEW, Uri.parse(target))
            "app" -> packageManager.getLaunchIntentForPackage(target)
            else -> null
        }

        intent?.let {
            try {
                startActivity(it)
            } catch (e: Exception) {
                android.widget.Toast.makeText(
                    this,
                    "Unable to open: $target",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun formatTimestamp(timestamp: Long): String {
        val sdf = java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(timestamp))
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
package io.github.utkarshvishnoi.knottifire.ui

import android.os.Bundle
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.messaging.FirebaseMessaging
import io.github.utkarshvishnoi.knottifire.databinding.ActivitySettingsBinding
import io.github.utkarshvishnoi.knottifire.util.PreferenceManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var prefs: PreferenceManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        prefs = PreferenceManager(this)

        setupRetentionSlider()
        setupFCMToken()
    }

    private fun setupRetentionSlider() {
        val currentRetention = prefs.retentionDays
        binding.retentionSeekBar.progress = currentRetention
        binding.retentionValue.text = "$currentRetention days"

        binding.retentionSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val days = maxOf(1, progress) // Minimum 1 day
                binding.retentionValue.text = "$days days"
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                val days = maxOf(1, seekBar?.progress ?: 30)
                prefs.retentionDays = days
            }
        })
    }

    private fun setupFCMToken() {
        CoroutineScope(Dispatchers.Main).launch {
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val token = task.result
                    binding.fcmToken.text = token
                    binding.fcmToken.setOnClickListener {
                        // Copy to clipboard
                        val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        val clip = android.content.ClipData.newPlainText("FCM Token", token)
                        clipboard.setPrimaryClip(clip)
                        android.widget.Toast.makeText(
                            this@SettingsActivity,
                            "Token copied to clipboard",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
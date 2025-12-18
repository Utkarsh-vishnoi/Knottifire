package io.github.utkarshvishnoi.knottifire.util

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class PreferenceManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("knottifire_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_RETENTION_DAYS = "retention_days"
        private const val KEY_SERVICE_ENABLED = "service_enabled"
        private const val DEFAULT_RETENTION_DAYS = 30
    }

    var retentionDays: Int
        get() = prefs.getInt(KEY_RETENTION_DAYS, DEFAULT_RETENTION_DAYS)
        set(value) = prefs.edit { putInt(KEY_RETENTION_DAYS, value) }

    var serviceEnabled: Boolean
        get() = prefs.getBoolean(KEY_SERVICE_ENABLED, true)
        set(value) = prefs.edit { putBoolean(KEY_SERVICE_ENABLED, value) }
}
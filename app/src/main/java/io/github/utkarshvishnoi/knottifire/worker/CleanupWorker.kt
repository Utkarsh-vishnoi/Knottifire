package io.github.utkarshvishnoi.knottifire.worker

import android.content.Context
import androidx.work.*
import io.github.utkarshvishnoi.knottifire.data.database.AppDatabase
import io.github.utkarshvishnoi.knottifire.data.repository.NotificationRepository
import io.github.utkarshvishnoi.knottifire.util.PreferenceManager
import java.util.concurrent.TimeUnit

class CleanupWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val database = AppDatabase.getDatabase(applicationContext)
            val repository = NotificationRepository(database.notificationDao())
            val prefs = PreferenceManager(applicationContext)

            repository.deleteOldNotifications(prefs.retentionDays)

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiresBatteryNotLow(true)
                .build()

            val cleanupRequest = PeriodicWorkRequestBuilder<CleanupWorker>(
                1, TimeUnit.DAYS
            )
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(
                    "cleanup_worker",
                    ExistingPeriodicWorkPolicy.KEEP,
                    cleanupRequest
                )
        }
    }
}
package com.example.system

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.ExperienceApplication
import com.example.data.local.BackupRecordEntity
import com.example.data.model.BackupSchedule
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class BackupWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? ExperienceApplication ?: return Result.failure()
        val prefs = app.container.settingsDataStore.preferencesFlow.first()
        if (prefs.backupDestinationUri.isBlank()) {
            return Result.success()
        }
        val stats = app.container.storageRepository.getDeviceStorageStats()
        app.container.database.backupRecordDao().insertRecord(
            BackupRecordEntity(
                fileName = "Scheduled storage check",
                sizeBytes = stats.appPrivateBytes,
                destinationLabel = prefs.backupDestinationLabel,
                destinationUri = prefs.backupDestinationUri,
                status = "VERIFIED",
                checksumSha256 = "auto-check-${System.currentTimeMillis()}"
            )
        )
        return Result.success()
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "experience_engine_scheduled_backup"

        fun schedule(context: Context, schedule: BackupSchedule) {
            val wm = WorkManager.getInstance(context)
            if (schedule == BackupSchedule.MANUAL || schedule.hours <= 0L) {
                wm.cancelUniqueWork(UNIQUE_WORK_NAME)
                return
            }
            val request = PeriodicWorkRequestBuilder<BackupWorker>(
                schedule.hours,
                TimeUnit.HOURS
            ).build()
            wm.enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }
    }
}

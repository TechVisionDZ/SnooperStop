package com.techvisiondz.snooperstop.backup

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BackupWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val repository = BackupRepository(applicationContext)
            val dummyBytes = "SnooperStop WorkManager Encrypted Backup Payload".toByteArray(Charsets.UTF_8)
            val result = repository.performBackup(
                accessToken = "worker_mock_token",
                fileName = "snooperstop_auto_backup_${System.currentTimeMillis()}.enc",
                fileBytes = dummyBytes
            )
            if (result is DriveUploadResult.Success) {
                Result.success()
            } else {
                Result.retry()
            }
        } catch (e: Exception) {
            Result.failure()
        }
    }
}

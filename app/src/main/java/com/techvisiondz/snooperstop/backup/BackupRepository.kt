package com.techvisiondz.snooperstop.backup

import android.content.Context
import com.techvisiondz.snooperstop.data.local.AppDatabase
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class BackupRepository(context: Context) {

    private val database = AppDatabase.getDatabase(context)
    private val backupDao = database.backupDao()
    private val apiClient = DriveApiClient()

    val allBackups: Flow<List<BackupHistoryEntity>> = backupDao.observeAllBackups()

    suspend fun performBackup(accessToken: String, fileName: String, fileBytes: ByteArray): DriveUploadResult {
        val backupId = "BK-${UUID.randomUUID()}"
        val result = apiClient.uploadFile(accessToken, fileName, "application/octet-stream", fileBytes)

        val status = if (result is DriveUploadResult.Success) "BACKED_UP" else "FAILED"
        val error = (result as? DriveUploadResult.Error)?.reason

        val entity = BackupHistoryEntity(
            backupId = backupId,
            remoteFileId = null,
            fileName = fileName,
            fileSize = fileBytes.size.toLong(),
            status = status,
            createdAtUtc = System.currentTimeMillis(),
            errorDetails = error
        )
        backupDao.insertBackup(entity)

        return result
    }

    suspend fun deleteBackupHistory(id: Long) {
        backupDao.deleteBackup(id)
    }

    suspend fun clearHistory() {
        backupDao.clearAllBackups()
    }
}

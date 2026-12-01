package com.techvisiondz.snooperstop.backup

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BackupViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BackupRepository(application)

    val backupHistory: StateFlow<List<BackupHistoryEntity>> = repository.allBackups.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun startTestBackup(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val dummyBytes = "SnooperStop Encrypted Backup Manifest Payload".toByteArray(Charsets.UTF_8)
                val result = repository.performBackup(
                    accessToken = "mock_token_for_drive",
                    fileName = "snooperstop_backup_${System.currentTimeMillis()}.enc",
                    fileBytes = dummyBytes
                )

                if (result is DriveUploadResult.Success) {
                    onResult(true, "Backup uploaded to Google Drive successfully!")
                } else {
                    val err = (result as? DriveUploadResult.Error)?.reason ?: "Unknown error"
                    onResult(false, "Backup failed: $err")
                }
            } catch (e: Exception) {
                onResult(false, "Exception: ${e.localizedMessage}")
            }
        }
    }

    fun deleteBackup(id: Long) {
        viewModelScope.launch {
            repository.deleteBackupHistory(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }
}

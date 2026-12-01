package com.techvisiondz.snooperstop.backup

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "backup_history",
    indices = [
        Index(value = ["backupId"]),
        Index(value = ["createdAtUtc"])
    ]
)
data class BackupHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val backupId: String,
    val remoteFileId: String? = null,
    val fileName: String,
    val fileSize: Long,
    val status: String, // "QUEUED", "UPLOADING", "BACKED_UP", "FAILED"
    val createdAtUtc: Long,
    val errorDetails: String? = null
)

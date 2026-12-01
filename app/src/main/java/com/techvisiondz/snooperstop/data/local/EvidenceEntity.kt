package com.techvisiondz.snooperstop.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "evidence",
    indices = [
        Index(value = ["incidentId"]),
        Index(value = ["createdAtUtc"])
    ]
)
data class EvidenceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val incidentId: Long = 0L,
    val evidenceType: String, // "PHOTO", "USER_NOTE"
    val fileName: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val createdAtUtc: Long,
    val sha256Hash: String,
    val encryptionVersion: String = "AES-256-GCM-v1",
    val consentGranted: Boolean,
    val description: String? = null,
    val storageStatus: String = "AVAILABLE" // "AVAILABLE", "PENDING", "DELETED"
)

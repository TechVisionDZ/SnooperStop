package com.techvisiondz.snooperstop.reporting

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "report_history",
    indices = [
        Index(value = ["incidentId"]),
        Index(value = ["createdAtUtc"])
    ]
)
data class IncidentReportHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val incidentId: Long = 0L,
    val recipient: String,
    val subject: String,
    val createdAtUtc: Long,
    val status: String, // "SENT", "FAILED", "PENDING"
    val gmailMessageId: String? = null,
    val errorDetails: String? = null,
    val hasLocation: Boolean = false,
    val attachmentCount: Int = 0
)

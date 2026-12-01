package com.techvisiondz.snooperstop.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "incidents",
    indices = [
        Index(value = ["timestampUtc"]),
        Index(value = ["eventType"])
    ]
)
data class IncidentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val eventType: String, // "FAILED" or "SUCCEEDED_AFTER_FAILURE" or "SUCCEEDED"
    val timestampUtc: Long,
    val consecutiveFailures: Int,
    val totalFailures: Int,
    val previousFailureCount: Int,
    val source: String = "DeviceAdmin"
)

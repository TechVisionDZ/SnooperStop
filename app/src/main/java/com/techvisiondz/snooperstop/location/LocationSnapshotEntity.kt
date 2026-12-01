package com.techvisiondz.snooperstop.location

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "location_snapshots",
    indices = [
        Index(value = ["incidentId"]),
        Index(value = ["capturedAtUtc"])
    ]
)
data class LocationSnapshotEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val incidentId: Long = 0L,
    val capturedAtUtc: Long,
    val encryptedLatitude: String,
    val latitudeIv: String,
    val encryptedLongitude: String,
    val longitudeIv: String,
    val accuracyMeters: Float,
    val provider: String,
    val precision: String, // "FINE" or "COARSE"
    val consentGranted: Boolean
)

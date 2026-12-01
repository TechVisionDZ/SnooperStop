package com.techvisiondz.snooperstop.backup

data class BackupManifest(
    val formatVersion: Int = 1,
    val backupId: String,
    val createdAtUtc: Long,
    val appVersion: String = "1.0",
    val incidentCount: Int,
    val evidenceCount: Int,
    val fileNames: List<String>
)

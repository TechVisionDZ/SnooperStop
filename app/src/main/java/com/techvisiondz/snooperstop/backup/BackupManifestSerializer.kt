package com.techvisiondz.snooperstop.backup

class BackupManifestSerializer {
    fun serialize(manifest: BackupManifest): String {
        return "{\"formatVersion\":${manifest.formatVersion},\"backupId\":\"${manifest.backupId}\",\"createdAtUtc\":${manifest.createdAtUtc},\"appVersion\":\"${manifest.appVersion}\",\"incidentCount\":${manifest.incidentCount},\"evidenceCount\":${manifest.evidenceCount}}"
    }
}

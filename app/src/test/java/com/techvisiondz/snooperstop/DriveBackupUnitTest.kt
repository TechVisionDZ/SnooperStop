package com.techvisiondz.snooperstop

import com.techvisiondz.snooperstop.backup.BackupHistoryEntity
import com.techvisiondz.snooperstop.backup.BackupManifest
import com.techvisiondz.snooperstop.backup.BackupManifestSerializer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DriveBackupUnitTest {

    @Test
    fun testBackupHistoryEntityCreation() {
        val timestamp = System.currentTimeMillis()
        val backup = BackupHistoryEntity(
            id = 1L,
            backupId = "BK-123",
            remoteFileId = "remote_file_999",
            fileName = "backup.enc",
            fileSize = 2048L,
            status = "BACKED_UP",
            createdAtUtc = timestamp,
            errorDetails = null
        )

        assertEquals(1L, backup.id)
        assertEquals("BK-123", backup.backupId)
        assertEquals("remote_file_999", backup.remoteFileId)
        assertEquals(2048L, backup.fileSize)
        assertEquals("BACKED_UP", backup.status)
        assertEquals(timestamp, backup.createdAtUtc)
    }

    @Test
    fun testBackupManifestSerialization() {
        val manifest = BackupManifest(
            formatVersion = 1,
            backupId = "BK-456",
            createdAtUtc = System.currentTimeMillis(),
            appVersion = "1.0",
            incidentCount = 5,
            evidenceCount = 2,
            fileNames = listOf("ev1.enc", "ev2.enc")
        )

        val serializer = BackupManifestSerializer()
        val json = serializer.serialize(manifest)

        assertNotNull(json)
        assertTrue(json.contains("BK-456"))
        assertTrue(json.contains("\"incidentCount\":5"))
        assertTrue(json.contains("\"evidenceCount\":2"))
    }
}

package com.techvisiondz.snooperstop

import com.techvisiondz.snooperstop.settings.StorageStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class SettingsUnitTest {

    @Test
    fun testStorageStatsCreation() {
        val stats = StorageStats(
            incidentCount = 10,
            evidenceCount = 2,
            evidenceTotalSizeBytes = 4096L,
            reportHistoryCount = 3,
            backupHistoryCount = 1
        )

        assertNotNull(stats)
        assertEquals(10, stats.incidentCount)
        assertEquals(2, stats.evidenceCount)
        assertEquals(4096L, stats.evidenceTotalSizeBytes)
        assertEquals(3, stats.reportHistoryCount)
        assertEquals(1, stats.backupHistoryCount)
    }
}

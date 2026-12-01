package com.techvisiondz.snooperstop

import com.techvisiondz.snooperstop.data.local.IncidentEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class IncidentEntityUnitTest {

    @Test
    fun testIncidentEntityCreation() {
        val timestamp = System.currentTimeMillis()
        val incident = IncidentEntity(
            id = 1L,
            eventType = "FAILED",
            timestampUtc = timestamp,
            consecutiveFailures = 2,
            totalFailures = 2,
            previousFailureCount = 0,
            source = "DeviceAdmin"
        )

        assertEquals(1L, incident.id)
        assertEquals("FAILED", incident.eventType)
        assertEquals(timestamp, incident.timestampUtc)
        assertEquals(2, incident.consecutiveFailures)
        assertEquals(2, incident.totalFailures)
        assertEquals(0, incident.previousFailureCount)
        assertEquals("DeviceAdmin", incident.source)
    }

    @Test
    fun testSuccessfulAfterFailureEventType() {
        val incident = IncidentEntity(
            eventType = "SUCCEEDED_AFTER_FAILURE",
            timestampUtc = System.currentTimeMillis(),
            consecutiveFailures = 0,
            totalFailures = 3,
            previousFailureCount = 3
        )

        assertEquals("SUCCEEDED_AFTER_FAILURE", incident.eventType)
        assertEquals(3, incident.previousFailureCount)
    }
}

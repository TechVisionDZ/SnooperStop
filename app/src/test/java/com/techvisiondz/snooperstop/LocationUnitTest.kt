package com.techvisiondz.snooperstop

import com.techvisiondz.snooperstop.location.LocationSnapshotEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class LocationUnitTest {

    @Test
    fun testLocationSnapshotEntityCreation() {
        val timestamp = System.currentTimeMillis()
        val snapshot = LocationSnapshotEntity(
            id = 1L,
            incidentId = 100L,
            capturedAtUtc = timestamp,
            encryptedLatitude = "encLat",
            latitudeIv = "ivLat",
            encryptedLongitude = "encLon",
            longitudeIv = "ivLon",
            accuracyMeters = 5.0f,
            provider = "fused",
            precision = "FINE",
            consentGranted = true
        )

        assertEquals(1L, snapshot.id)
        assertEquals(100L, snapshot.incidentId)
        assertEquals(timestamp, snapshot.capturedAtUtc)
        assertEquals("FINE", snapshot.precision)
        assertEquals(true, snapshot.consentGranted)
    }
}

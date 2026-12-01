package com.techvisiondz.snooperstop

import com.techvisiondz.snooperstop.data.local.IncidentEntity
import com.techvisiondz.snooperstop.reporting.GmailMessageBuilder
import com.techvisiondz.snooperstop.reporting.IncidentReportGenerator
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GmailReportingUnitTest {

    @Test
    fun testReportGeneratorContent() {
        val generator = IncidentReportGenerator()
        val incident = IncidentEntity(
            id = 1L,
            eventType = "FAILED",
            timestampUtc = System.currentTimeMillis(),
            consecutiveFailures = 3,
            totalFailures = 3,
            previousFailureCount = 0
        )

        val body = generator.generateReportBody(incident, null, null, "Test Notes")
        assertNotNull(body)
        assertTrue(body.contains("SNOOPERSTOP SECURITY INCIDENT REPORT"))
        assertTrue(body.contains("Incident ID: #1"))
        assertTrue(body.contains("Test Notes"))
    }

    @Test
    fun testGmailMessageBuilderMime() {
        val builder = GmailMessageBuilder()
        val rawBase64Url = builder.buildRawMessage("user@example.com", "Test Subject", "Test Body")
        assertNotNull(rawBase64Url)
        assertTrue(rawBase64Url.isNotEmpty())
    }
}

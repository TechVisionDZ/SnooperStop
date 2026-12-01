package com.techvisiondz.snooperstop.reporting

import com.techvisiondz.snooperstop.data.local.IncidentEntity
import com.techvisiondz.snooperstop.location.LocationSnapshotEntity
import java.text.SimpleDateFormat
import java.util.*

class IncidentReportGenerator {

    fun generateReportBody(
        incident: IncidentEntity,
        location: LocationSnapshotEntity?,
        locationCoords: Pair<Double, Double>?,
        userNotes: String?
    ): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss z", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val incidentDate = dateFormat.format(Date(incident.timestampUtc))
        val reportDate = dateFormat.format(Date())

        val sb = StringBuilder()
        sb.append("=== SNOOPERSTOP SECURITY INCIDENT REPORT ===\n\n")
        sb.append("Report Generated (UTC): $reportDate\n")
        sb.append("Report ID: RPT-${System.currentTimeMillis()}\n\n")

        sb.append("-- INCIDENT DETAILS --\n")
        sb.append("Incident ID: #${incident.id}\n")
        sb.append("Event Type: ${incident.eventType}\n")
        sb.append("Occurrence Time (UTC): $incidentDate\n")
        sb.append("Consecutive Failures: ${incident.consecutiveFailures}\n")
        sb.append("Total Failures: ${incident.totalFailures}\n\n")

        if (location != null) {
            val locDate = dateFormat.format(Date(location.capturedAtUtc))
            sb.append("-- LOCATION CONTEXT --\n")
            sb.append("Capture Time (UTC): $locDate\n")
            sb.append("Precision: ${location.precision} (${location.accuracyMeters.toInt()}m accuracy)\n")
            if (locationCoords != null) {
                sb.append("Latitude: ${locationCoords.first}\n")
                sb.append("Longitude: ${locationCoords.second}\n")
            } else {
                sb.append("Coordinates: Encrypted / Not Revealed\n")
            }
            sb.append("\n")
        }

        if (!userNotes.isNullOrBlank()) {
            sb.append("-- USER NOTES --\n")
            sb.append("$userNotes\n\n")
        }

        sb.append("-- PRIVACY NOTICE --\n")
        sb.append("This security report was generated locally by SnooperStop and transmitted explicitly via Gmail API upon user confirmation. No secrets, PINs, or credentials are included.\n")

        return sb.toString()
    }
}

package com.techvisiondz.snooperstop.reporting

import android.content.Context
import com.techvisiondz.snooperstop.data.local.AppDatabase
import kotlinx.coroutines.flow.Flow

class IncidentReportRepository(context: Context) {

    private val database = AppDatabase.getDatabase(context)
    private val reportDao = database.reportDao()
    private val apiClient = GmailApiClient()
    private val messageBuilder = GmailMessageBuilder()
    private val reportGenerator = IncidentReportGenerator()

    val allReports: Flow<List<IncidentReportHistoryEntity>> = reportDao.observeAllReports()

    suspend fun sendReport(
        accessToken: String,
        recipient: String,
        subject: String,
        incident: com.techvisiondz.snooperstop.data.local.IncidentEntity,
        location: com.techvisiondz.snooperstop.location.LocationSnapshotEntity?,
        locationCoords: Pair<Double, Double>?,
        userNotes: String?,
        attachments: List<EmailAttachment>
    ): GmailSendResult {
        val body = reportGenerator.generateReportBody(incident, location, locationCoords, userNotes)
        val rawMessage = messageBuilder.buildRawMessage(recipient, subject, body, attachments)

        val result = apiClient.sendMessage(accessToken, rawMessage)

        val status = if (result is GmailSendResult.Success) "SENT" else "FAILED"
        val messageId = (result as? GmailSendResult.Success)?.messageIdJson
        val error = (result as? GmailSendResult.Error)?.reason

        val historyEntity = IncidentReportHistoryEntity(
            incidentId = incident.id,
            recipient = recipient,
            subject = subject,
            createdAtUtc = System.currentTimeMillis(),
            status = status,
            gmailMessageId = messageId,
            errorDetails = error,
            hasLocation = location != null,
            attachmentCount = attachments.size
        )
        reportDao.insertReport(historyEntity)

        return result
    }

    suspend fun deleteReport(id: Long) {
        reportDao.deleteReport(id)
    }

    suspend fun clearHistory() {
        reportDao.clearAllReports()
    }
}

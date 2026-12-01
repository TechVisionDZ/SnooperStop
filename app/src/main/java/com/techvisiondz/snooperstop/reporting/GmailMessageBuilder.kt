package com.techvisiondz.snooperstop.reporting

import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.util.Base64

class GmailMessageBuilder {

    fun buildRawMessage(
        recipient: String,
        subject: String,
        bodyText: String,
        attachments: List<EmailAttachment> = emptyList()
    ): String {
        val boundary = "==SnooperStop_MIME_Boundary_" + System.currentTimeMillis()
        val stream = ByteArrayOutputStream()
        val writer = stream.writer(StandardCharsets.UTF_8)

        writer.write("To: $recipient\r\n")
        writer.write("Subject: $subject\r\n")
        writer.write("MIME-Version: 1.0\r\n")

        if (attachments.isEmpty()) {
            writer.write("Content-Type: text/plain; charset=UTF-8\r\n\r\n")
            writer.write(bodyText)
        } else {
            writer.write("Content-Type: multipart/mixed; boundary=\"$boundary\"\r\n\r\n")
            writer.write("--$boundary\r\n")
            writer.write("Content-Type: text/plain; charset=UTF-8\r\n\r\n")
            writer.write(bodyText)
            writer.write("\r\n")

            for (att in attachments) {
                writer.write("--$boundary\r\n")
                writer.write("Content-Type: ${att.mimeType}; name=\"${att.fileName}\"\r\n")
                writer.write("Content-Disposition: attachment; filename=\"${att.fileName}\"\r\n")
                writer.write("Content-Transfer-Encoding: base64\r\n\r\n")
                writer.flush()

                val base64Data = Base64.getEncoder().encodeToString(att.data)
                stream.write(base64Data.toByteArray(StandardCharsets.US_ASCII))
                stream.write("\r\n".toByteArray(StandardCharsets.US_ASCII))
            }
            writer.write("--$boundary--\r\n")
        }
        writer.flush()

        val rawBytes = stream.toByteArray()
        return Base64.getUrlEncoder().withoutPadding().encodeToString(rawBytes)
    }
}

data class EmailAttachment(
    val fileName: String,
    val mimeType: String,
    val data: ByteArray
)

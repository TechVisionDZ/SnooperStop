package com.techvisiondz.snooperstop.backup

import android.util.Log
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

class DriveApiClient {

    companion object {
        private const val TAG = "DriveApiClient"
        private const val UPLOAD_URL = "https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart"
    }

    fun uploadFile(accessToken: String, fileName: String, mimeType: String, fileBytes: ByteArray): DriveUploadResult {
        return try {
            val boundary = "==SnooperStop_Drive_Boundary_" + System.currentTimeMillis()
            val url = URL(UPLOAD_URL)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "multipart/related; boundary=\"$boundary\"")
                doOutput = true
                connectTimeout = 20000
                readTimeout = 20000
            }

            val metadataJson = "{\"name\":\"$fileName\",\"mimeType\":\"$mimeType\"}"
            val stream = ByteArrayOutputStream()
            val writer = stream.writer(StandardCharsets.UTF_8)

            writer.write("--$boundary\r\n")
            writer.write("Content-Type: application/json; charset=UTF-8\r\n\r\n")
            writer.write(metadataJson)
            writer.write("\r\n")

            writer.write("--$boundary\r\n")
            writer.write("Content-Type: $mimeType\r\n\r\n")
            writer.flush()

            stream.write(fileBytes)
            stream.write("\r\n--$boundary--\r\n".toByteArray(StandardCharsets.US_ASCII))
            stream.flush()

            connection.outputStream.use { os ->
                os.write(stream.toByteArray())
            }

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                val responseString = connection.inputStream.bufferedReader().use { it.readText() }
                DriveUploadResult.Success(responseString)
            } else {
                val errorString = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: "Unknown error"
                Log.e(TAG, "Drive upload failed with code $responseCode: $errorString")
                DriveUploadResult.Error("HTTP $responseCode: $errorString")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during Drive upload", e)
            DriveUploadResult.Error(e.localizedMessage ?: "Network or connection error")
        }
    }
}

sealed interface DriveUploadResult {
    data class Success(val fileMetadataJson: String) : DriveUploadResult
    data class Error(val reason: String) : DriveUploadResult
}

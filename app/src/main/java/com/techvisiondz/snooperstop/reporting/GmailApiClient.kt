package com.techvisiondz.snooperstop.reporting

import android.util.Log
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

class GmailApiClient {

    companion object {
        private const val TAG = "GmailApiClient"
        private const val SEND_URL = "https://gmail.googleapis.com/gmail/v1/users/me/messages/send"
    }

    fun sendMessage(accessToken: String, rawMessageBase64Url: String): GmailSendResult {
        return try {
            val url = URL(SEND_URL)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                doOutput = true
                connectTimeout = 15000
                readTimeout = 15000
            }

            val jsonBody = "{\"raw\":\"$rawMessageBase64Url\"}"
            connection.outputStream.use { os ->
                os.write(jsonBody.toByteArray(StandardCharsets.UTF_8))
            }

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                val responseString = connection.inputStream.bufferedReader().use { it.readText() }
                GmailSendResult.Success(responseString)
            } else {
                val errorString = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: "Unknown error"
                Log.e(TAG, "Gmail send failed with code $responseCode: $errorString")
                GmailSendResult.Error("HTTP $responseCode: $errorString")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during Gmail send", e)
            GmailSendResult.Error(e.localizedMessage ?: "Network or connection error")
        }
    }
}

sealed interface GmailSendResult {
    data class Success(val messageIdJson: String) : GmailSendResult
    data class Error(val reason: String) : GmailSendResult
}

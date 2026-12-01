package com.techvisiondz.snooperstop.security.admin

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.os.UserHandle
import android.util.Log
import com.techvisiondz.snooperstop.data.local.AppDatabase
import com.techvisiondz.snooperstop.data.local.IncidentEntity
import com.techvisiondz.snooperstop.data.repository.IncidentRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SnooperStopDeviceAdminReceiver : DeviceAdminReceiver() {

    private val receiverJob = SupervisorJob()
    private val receiverScope = CoroutineScope(Dispatchers.IO + receiverJob)

    companion object {
        private const val TAG = "SnooperStopAdmin"
        var consecutiveFailures = 0
            private set
    }

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Log.i(TAG, "Device Admin: enabled")
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Log.i(TAG, "Device Admin: disabled")
    }

    override fun onPasswordFailed(context: Context, intent: Intent, user: UserHandle) {
        super.onPasswordFailed(context, intent, user)
        Log.w(TAG, "Password attempt FAILED")
        consecutiveFailures++
        val pendingResult = goAsync()

        receiverScope.launch {
            try {
                val db = AppDatabase.getDatabase(context)
                val repository = IncidentRepository(db.incidentDao())
                val incident = IncidentEntity(
                    eventType = "FAILED",
                    timestampUtc = System.currentTimeMillis(),
                    consecutiveFailures = consecutiveFailures,
                    totalFailures = consecutiveFailures,
                    previousFailureCount = 0
                )
                repository.insertIncident(incident)
                Log.i(TAG, "Failed login incident recorded successfully.")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to record password failure event", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onPasswordSucceeded(context: Context, intent: Intent, user: UserHandle) {
        super.onPasswordSucceeded(context, intent, user)
        Log.i(TAG, "Password attempt SUCCEEDED")
        val prevFailures = consecutiveFailures
        val eventType = if (prevFailures > 0) "SUCCEEDED_AFTER_FAILURE" else "SUCCEEDED"
        consecutiveFailures = 0

        val pendingResult = goAsync()

        receiverScope.launch {
            try {
                val db = AppDatabase.getDatabase(context)
                val repository = IncidentRepository(db.incidentDao())
                val incident = IncidentEntity(
                    eventType = eventType,
                    timestampUtc = System.currentTimeMillis(),
                    consecutiveFailures = 0,
                    totalFailures = prevFailures,
                    previousFailureCount = prevFailures
                )
                repository.insertIncident(incident)
                Log.i(TAG, "Success login event recorded successfully (prev failures: $prevFailures).")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to record password success event", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

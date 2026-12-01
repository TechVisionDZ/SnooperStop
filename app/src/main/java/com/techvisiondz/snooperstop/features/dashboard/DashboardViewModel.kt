package com.techvisiondz.snooperstop.features.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.techvisiondz.snooperstop.data.local.AppDatabase
import com.techvisiondz.snooperstop.data.local.IncidentEntity
import com.techvisiondz.snooperstop.data.repository.IncidentRepository
import com.techvisiondz.snooperstop.security.detection.SecurityMonitor
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

data class DashboardUiState(
    val isDeviceAdminActive: Boolean = false,
    val totalIncidents: Int = 0,
    val failedAttempts: Int = 0,
    val successfulAfterFailure: Int = 0,
    val recentIncidents: List<IncidentEntity> = emptyList()
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: IncidentRepository
    private val securityMonitor: SecurityMonitor

    init {
        val database = AppDatabase.getDatabase(application)
        repository = IncidentRepository(database.incidentDao())
        securityMonitor = SecurityMonitor(application)
    }

    val uiState: StateFlow<DashboardUiState> = flow {
        repository.allIncidents.collect { incidents ->
            val isActive = securityMonitor.isDeviceAdminActive()
            val failed = incidents.count { it.eventType == "FAILED" }
            val successAfterFail = incidents.count { it.eventType == "SUCCEEDED_AFTER_FAILURE" }
            emit(
                DashboardUiState(
                    isDeviceAdminActive = isActive,
                    totalIncidents = incidents.size,
                    failedAttempts = failed,
                    successfulAfterFailure = successAfterFail,
                    recentIncidents = incidents.take(5)
                )
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )

    fun refreshAdminStatus() {
        // StateFlow will reflect updated status on next collection or we can emit
    }
}

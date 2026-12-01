package com.techvisiondz.snooperstop.features.incidents

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.techvisiondz.snooperstop.data.local.AppDatabase
import com.techvisiondz.snooperstop.data.local.IncidentEntity
import com.techvisiondz.snooperstop.data.repository.IncidentRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class IncidentHistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: IncidentRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = IncidentRepository(database.incidentDao())
    }

    val incidents: StateFlow<List<IncidentEntity>> = repository.allIncidents.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun deleteIncident(incidentId: Long) {
        viewModelScope.launch {
            repository.deleteIncident(incidentId)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }
}

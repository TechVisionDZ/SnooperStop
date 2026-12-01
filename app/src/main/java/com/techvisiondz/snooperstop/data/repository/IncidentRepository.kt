package com.techvisiondz.snooperstop.data.repository

import com.techvisiondz.snooperstop.data.local.IncidentDao
import com.techvisiondz.snooperstop.data.local.IncidentEntity
import kotlinx.coroutines.flow.Flow

class IncidentRepository(private val incidentDao: IncidentDao) {

    val allIncidents: Flow<List<IncidentEntity>> = incidentDao.observeAllIncidents()
    val totalIncidentCount: Flow<Int> = incidentDao.observeTotalIncidentCount()
    val failedAttemptCount: Flow<Int> = incidentDao.observeFailedAttemptCount()
    val successfulAfterFailureCount: Flow<Int> = incidentDao.observeSuccessfulAfterFailureCount()

    fun getRecentIncidents(limit: Int): Flow<List<IncidentEntity>> {
        return incidentDao.observeRecentIncidents(limit)
    }

    suspend fun insertIncident(incident: IncidentEntity): Long {
        return incidentDao.insertIncident(incident)
    }

    suspend fun deleteIncident(incidentId: Long) {
        incidentDao.deleteIncidentById(incidentId)
    }

    suspend fun clearHistory() {
        incidentDao.clearAllIncidents()
    }

    suspend fun getLatestIncident(): IncidentEntity? {
        return incidentDao.getLatestIncident()
    }
}

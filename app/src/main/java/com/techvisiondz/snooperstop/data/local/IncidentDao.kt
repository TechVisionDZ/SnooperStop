package com.techvisiondz.snooperstop.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface IncidentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncident(incident: IncidentEntity): Long

    @Query("SELECT * FROM incidents ORDER BY timestampUtc DESC")
    fun observeAllIncidents(): Flow<List<IncidentEntity>>

    @Query("SELECT * FROM incidents ORDER BY timestampUtc DESC LIMIT :limit")
    fun observeRecentIncidents(limit: Int): Flow<List<IncidentEntity>>

    @Query("SELECT COUNT(*) FROM incidents")
    fun observeTotalIncidentCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM incidents WHERE eventType = 'FAILED'")
    fun observeFailedAttemptCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM incidents WHERE eventType = 'SUCCEEDED_AFTER_FAILURE'")
    fun observeSuccessfulAfterFailureCount(): Flow<Int>

    @Query("DELETE FROM incidents WHERE id = :incidentId")
    suspend fun deleteIncidentById(incidentId: Long)

    @Query("DELETE FROM incidents")
    suspend fun clearAllIncidents()

    @Query("SELECT * FROM incidents ORDER BY timestampUtc DESC LIMIT 1")
    suspend fun getLatestIncident(): IncidentEntity?
}

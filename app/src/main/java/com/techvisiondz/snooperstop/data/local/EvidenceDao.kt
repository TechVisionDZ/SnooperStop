package com.techvisiondz.snooperstop.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EvidenceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvidence(evidence: EvidenceEntity): Long

    @Query("SELECT * FROM evidence ORDER BY createdAtUtc DESC")
    fun observeAllEvidence(): Flow<List<EvidenceEntity>>

    @Query("SELECT * FROM evidence WHERE incidentId = :incidentId ORDER BY createdAtUtc DESC")
    fun observeEvidenceForIncident(incidentId: Long): Flow<List<EvidenceEntity>>

    @Query("SELECT * FROM evidence WHERE id = :evidenceId")
    suspend fun getEvidenceById(evidenceId: Long): EvidenceEntity?

    @Query("UPDATE evidence SET storageStatus = :status WHERE id = :evidenceId")
    suspend fun updateStorageStatus(evidenceId: Long, status: String)

    @Query("DELETE FROM evidence WHERE id = :evidenceId")
    suspend fun deleteEvidenceById(evidenceId: Long)

    @Query("DELETE FROM evidence")
    suspend fun clearAllEvidence()

    @Query("SELECT COUNT(*) FROM evidence")
    fun observeTotalEvidenceCount(): Flow<Int>
}

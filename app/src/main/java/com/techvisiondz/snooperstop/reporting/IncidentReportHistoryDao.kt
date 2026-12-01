package com.techvisiondz.snooperstop.reporting

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface IncidentReportHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: IncidentReportHistoryEntity): Long

    @Query("SELECT * FROM report_history ORDER BY createdAtUtc DESC")
    fun observeAllReports(): Flow<List<IncidentReportHistoryEntity>>

    @Query("DELETE FROM report_history WHERE id = :id")
    suspend fun deleteReport(id: Long)

    @Query("DELETE FROM report_history")
    suspend fun clearAllReports()
}

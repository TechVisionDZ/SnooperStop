package com.techvisiondz.snooperstop.backup

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BackupHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBackup(backup: BackupHistoryEntity): Long

    @Query("SELECT * FROM backup_history ORDER BY createdAtUtc DESC")
    fun observeAllBackups(): Flow<List<BackupHistoryEntity>>

    @Query("DELETE FROM backup_history WHERE id = :id")
    suspend fun deleteBackup(id: Long)

    @Query("DELETE FROM backup_history")
    suspend fun clearAllBackups()
}

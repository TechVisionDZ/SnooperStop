package com.techvisiondz.snooperstop.location

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationSnapshotDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocation(snapshot: LocationSnapshotEntity): Long

    @Query("SELECT * FROM location_snapshots ORDER BY capturedAtUtc DESC")
    fun observeAllLocations(): Flow<List<LocationSnapshotEntity>>

    @Query("SELECT * FROM location_snapshots WHERE incidentId = :incidentId ORDER BY capturedAtUtc DESC")
    fun observeLocationsForIncident(incidentId: Long): Flow<List<LocationSnapshotEntity>>

    @Query("SELECT * FROM location_snapshots WHERE id = :id")
    suspend fun getLocationById(id: Long): LocationSnapshotEntity?

    @Query("DELETE FROM location_snapshots WHERE id = :id")
    suspend fun deleteLocationById(id: Long)

    @Query("DELETE FROM location_snapshots")
    suspend fun clearAllLocations()
}

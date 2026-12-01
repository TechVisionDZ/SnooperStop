package com.techvisiondz.snooperstop.location

import android.content.Context
import android.util.Base64
import com.techvisiondz.snooperstop.data.local.AppDatabase
import com.techvisiondz.snooperstop.evidence.EvidenceEncryptionManager
import kotlinx.coroutines.flow.Flow

class LocationRepository(context: Context) {

    private val database = AppDatabase.getDatabase(context)
    private val locationDao = database.locationDao()
    private val encryptionManager = EvidenceEncryptionManager()

    val allLocations: Flow<List<LocationSnapshotEntity>> = locationDao.observeAllLocations()

    fun getLocationsForIncident(incidentId: Long): Flow<List<LocationSnapshotEntity>> {
        return locationDao.observeLocationsForIncident(incidentId)
    }

    suspend fun saveLocationSnapshot(
        incidentId: Long,
        latitude: Double,
        longitude: Double,
        accuracy: Float,
        provider: String,
        precision: String,
        consentGranted: Boolean
    ): Long {
        val latBytes = latitude.toString().toByteArray(Charsets.UTF_8)
        val lonBytes = longitude.toString().toByteArray(Charsets.UTF_8)

        val encryptedLat = encryptionManager.encrypt(latBytes)
        val encryptedLon = encryptionManager.encrypt(lonBytes)

        val entity = LocationSnapshotEntity(
            incidentId = incidentId,
            capturedAtUtc = System.currentTimeMillis(),
            encryptedLatitude = Base64.encodeToString(encryptedLat.ciphertext, Base64.NO_WRAP),
            latitudeIv = Base64.encodeToString(encryptedLat.iv, Base64.NO_WRAP),
            encryptedLongitude = Base64.encodeToString(encryptedLon.ciphertext, Base64.NO_WRAP),
            longitudeIv = Base64.encodeToString(encryptedLon.iv, Base64.NO_WRAP),
            accuracyMeters = accuracy,
            provider = provider,
            precision = precision,
            consentGranted = consentGranted
        )

        return locationDao.insertLocation(entity)
    }

    fun decryptCoordinates(snapshot: LocationSnapshotEntity): Pair<Double, Double>? {
        return try {
            val latCipher = Base64.decode(snapshot.encryptedLatitude, Base64.NO_WRAP)
            val latIv = Base64.decode(snapshot.latitudeIv, Base64.NO_WRAP)
            val lonCipher = Base64.decode(snapshot.encryptedLongitude, Base64.NO_WRAP)
            val lonIv = Base64.decode(snapshot.longitudeIv, Base64.NO_WRAP)

            val latBytes = encryptionManager.decrypt(latCipher, latIv)
            val lonBytes = encryptionManager.decrypt(lonCipher, lonIv)

            val lat = String(latBytes, Charsets.UTF_8).toDouble()
            val lon = String(lonBytes, Charsets.UTF_8).toDouble()
            Pair(lat, lon)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun deleteLocation(id: Long) {
        locationDao.deleteLocationById(id)
    }

    suspend fun clearAll() {
        locationDao.clearAllLocations()
    }
}

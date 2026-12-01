package com.techvisiondz.snooperstop.location

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LocationViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LocationRepository(application)
    private val captureManager = LocationCaptureManager(application)

    val locations: StateFlow<List<LocationSnapshotEntity>> = repository.allLocations.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun captureAndSaveLocation(incidentId: Long, precise: Boolean, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val location = captureManager.getCurrentLocation(precise)
            if (location != null) {
                repository.saveLocationSnapshot(
                    incidentId = incidentId,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    accuracy = location.accuracy,
                    provider = location.provider ?: "fused",
                    precision = if (precise) "FINE" else "COARSE",
                    consentGranted = true
                )
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    fun decrypt(snapshot: LocationSnapshotEntity): Pair<Double, Double>? {
        return repository.decryptCoordinates(snapshot)
    }

    fun deleteLocation(id: Long) {
        viewModelScope.launch {
            repository.deleteLocation(id)
        }
    }
}

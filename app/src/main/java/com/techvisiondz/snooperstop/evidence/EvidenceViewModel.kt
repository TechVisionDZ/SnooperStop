package com.techvisiondz.snooperstop.evidence

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.techvisiondz.snooperstop.data.local.EvidenceEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EvidenceViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = EvidenceRepository(application)

    val evidenceList: StateFlow<List<EvidenceEntity>> = repository.allEvidence.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun saveSampleEvidence(rawBytes: ByteArray, description: String?) {
        viewModelScope.launch {
            repository.saveEvidence(
                incidentId = 0L,
                evidenceType = "PHOTO",
                rawBytes = rawBytes,
                mimeType = "image/jpeg",
                consentGranted = true,
                description = description
            )
        }
    }

    suspend fun verifyIntegrity(evidenceId: Long): Boolean {
        return repository.verifyEvidenceIntegrity(evidenceId)
    }

    fun deleteEvidence(evidenceId: Long) {
        viewModelScope.launch {
            repository.deleteEvidence(evidenceId)
        }
    }

    fun clearAllEvidence() {
        viewModelScope.launch {
            repository.clearAllEvidence()
        }
    }
}

package com.techvisiondz.snooperstop.evidence

import android.content.Context
import com.techvisiondz.snooperstop.data.local.AppDatabase
import com.techvisiondz.snooperstop.data.local.EvidenceDao
import com.techvisiondz.snooperstop.data.local.EvidenceEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class EvidenceRepository(context: Context) {

    private val database = AppDatabase.getDatabase(context)
    private val evidenceDao: EvidenceDao = database.evidenceDao()
    private val storageManager = EvidenceStorageManager(context)
    private val encryptionManager = EvidenceEncryptionManager()
    private val integrityManager = EvidenceIntegrityManager()

    val allEvidence: Flow<List<EvidenceEntity>> = evidenceDao.observeAllEvidence()
    val totalEvidenceCount: Flow<Int> = evidenceDao.observeTotalEvidenceCount()

    fun getEvidenceForIncident(incidentId: Long): Flow<List<EvidenceEntity>> {
        return evidenceDao.observeEvidenceForIncident(incidentId)
    }

    suspend fun saveEvidence(
        incidentId: Long,
        evidenceType: String,
        rawBytes: ByteArray,
        mimeType: String,
        consentGranted: Boolean,
        description: String?
    ): Long {
        val fileName = "ev_${UUID.randomUUID()}.enc"
        val sha256 = integrityManager.calculateSha256(rawBytes)
        val encryptedData = encryptionManager.encrypt(rawBytes)
        val file = storageManager.saveEncryptedFile(fileName, encryptedData)

        val entity = EvidenceEntity(
            incidentId = incidentId,
            evidenceType = evidenceType,
            fileName = fileName,
            mimeType = mimeType,
            fileSizeBytes = file.length(),
            createdAtUtc = System.currentTimeMillis(),
            sha256Hash = sha256,
            consentGranted = consentGranted,
            description = description,
            storageStatus = "AVAILABLE"
        )

        return evidenceDao.insertEvidence(entity)
    }

    suspend fun verifyEvidenceIntegrity(evidenceId: Long): Boolean {
        val entity = evidenceDao.getEvidenceById(evidenceId) ?: return false
        try {
            val decryptedBytes = storageManager.readEncryptedFile(entity.fileName)
            return integrityManager.verifyHash(decryptedBytes, entity.sha256Hash)
        } catch (e: Exception) {
            return false
        }
    }

    suspend fun deleteEvidence(evidenceId: Long) {
        val entity = evidenceDao.getEvidenceById(evidenceId)
        if (entity != null) {
            storageManager.deleteFile(entity.fileName)
            evidenceDao.deleteEvidenceById(evidenceId)
        }
    }

    suspend fun clearAllEvidence() {
        evidenceDao.clearAllEvidence()
    }
}

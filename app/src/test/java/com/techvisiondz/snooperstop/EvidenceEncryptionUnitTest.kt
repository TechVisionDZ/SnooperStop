package com.techvisiondz.snooperstop

import com.techvisiondz.snooperstop.evidence.EvidenceEncryptionManager
import com.techvisiondz.snooperstop.evidence.EvidenceIntegrityManager
import org.junit.Assert.*
import org.junit.Test

class EvidenceEncryptionUnitTest {

    @Test
    fun testIntegrityManagerSha256() {
        val integrityManager = EvidenceIntegrityManager()
        val data = "SnooperStop Secret Evidence".toByteArray()
        val hash1 = integrityManager.calculateSha256(data)
        val hash2 = integrityManager.calculateSha256(data)

        assertEquals(hash1, hash2)
        assertTrue(integrityManager.verifyHash(data, hash1))
        assertFalse(integrityManager.verifyHash("Tampered Data".toByteArray(), hash1))
    }
}

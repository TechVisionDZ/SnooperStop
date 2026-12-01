package com.techvisiondz.snooperstop.evidence

import java.security.MessageDigest

class EvidenceIntegrityManager {

    fun calculateSha256(data: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(data)
        return hashBytes.joinToString("") { "%02x".format(it) }
    }

    fun verifyHash(data: ByteArray, expectedHash: String): Boolean {
        val calculated = calculateSha256(data)
        return calculated.equals(expectedHash, ignoreCase = true)
    }
}

package com.techvisiondz.snooperstop.evidence

import android.content.Context
import java.io.File
import java.nio.ByteBuffer

class EvidenceStorageManager(private val context: Context) {

    private val evidenceDir: File = File(context.filesDir, "evidence").apply {
        if (!exists()) mkdirs()
    }

    fun saveEncryptedFile(fileName: String, encryptedData: EncryptedData): File {
        val file = File(evidenceDir, fileName)
        val ivLength = encryptedData.iv.size
        val buffer = ByteBuffer.allocate(4 + ivLength + encryptedData.ciphertext.size)
        buffer.putInt(ivLength)
        buffer.put(encryptedData.iv)
        buffer.put(encryptedData.ciphertext)
        file.writeBytes(buffer.array())
        return file
    }

    fun readEncryptedFile(fileName: String): ByteArray {
        val file = File(evidenceDir, fileName)
        val bytes = file.readBytes()
        val buffer = ByteBuffer.wrap(bytes)
        val ivLength = buffer.int
        val iv = ByteArray(ivLength)
        buffer.get(iv)
        val ciphertext = ByteArray(buffer.remaining())
        buffer.get(ciphertext)

        val encryptionManager = EvidenceEncryptionManager()
        return encryptionManager.decrypt(ciphertext, iv)
    }

    fun deleteFile(fileName: String): Boolean {
        val file = File(evidenceDir, fileName)
        if (file.exists()) {
            return file.delete()
        }
        return false
    }

    fun getFile(fileName: String): File {
        return File(evidenceDir, fileName)
    }
}

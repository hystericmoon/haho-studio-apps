package com.example.installer

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest

object Sha256Verifier {

    private const val CHUNK_SIZE_BYTES = 16 * 1024

    suspend fun verify(file: File, expectedSha256: String): Boolean = withContext(Dispatchers.IO) {
        val expected = expectedSha256.trim()
        if (expected.isEmpty()) return@withContext true
        if (!file.exists() || !file.isFile) return@withContext false

        val actual = computeSha256(file)
        actual.equals(expected, ignoreCase = true)
    }

    suspend fun computeSha256(file: File): String = withContext(Dispatchers.IO) {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(CHUNK_SIZE_BYTES)
        FileInputStream(file).use { input ->
            while (true) {
                currentCoroutineContext().ensureActive()
                val read = input.read(buffer)
                if (read == -1) break
                digest.update(buffer, 0, read)
            }
        }
        digest.digest().joinToString(separator = "") { byte ->
            "%02x".format(byte.toInt() and 0xFF)
        }
    }
}

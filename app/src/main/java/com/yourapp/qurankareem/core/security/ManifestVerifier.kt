package com.yourapp.qurankareem.core.security

import com.google.crypto.tink.CleartextKeysetHandle
import com.google.crypto.tink.JsonKeysetReader
import com.google.crypto.tink.PublicKeyVerify
import com.google.crypto.tink.signature.SignatureConfig
import java.io.File
import java.io.InputStream
import java.security.GeneralSecurityException
import java.security.MessageDigest

/**
 * API 24+-compatible Ed25519 detached signature verifier powered by Google Tink
 * (avoiding Android's built-in JCA Ed25519 provider, which requires API 33+).
 *
 * Also exposes streaming SHA-256 checksum helpers for both compressed downloads
 * and inflated SQLite content packs.
 */
object ManifestVerifier {
    init {
        SignatureConfig.register()
    }

    /**
     * Verifies raw `manifest.json` bytes against the detached binary signature (`manifest.json.sig`)
     * using the embedded public-only Tink Ed25519 keyset JSON.
     */
    fun verifyDetachedSignature(
        manifestBytes: ByteArray,
        detachedSignatureBytes: ByteArray,
        publicKeysetJson: String
    ): Boolean = try {
        val handle = CleartextKeysetHandle.read(JsonKeysetReader.withString(publicKeysetJson))
        val verifier = handle.getPrimitive(PublicKeyVerify::class.java)
        verifier.verify(detachedSignatureBytes, manifestBytes)
        true
    } catch (_: GeneralSecurityException) {
        false
    }

    fun sha256Hex(file: File): String = file.inputStream().buffered().use { sha256Hex(it) }

    fun sha256Hex(input: InputStream): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(16 * 1024)
        while (true) {
            val read = input.read(buffer)
            if (read <= 0) break
            digest.update(buffer, 0, read)
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    fun matchesSha256(file: File, expectedHex: String): Boolean {
        val actual = sha256Hex(file)
        return MessageDigest.isEqual(
            actual.lowercase().toByteArray(Charsets.US_ASCII),
            expectedHex.trim().lowercase().toByteArray(Charsets.US_ASCII)
        )
    }
}

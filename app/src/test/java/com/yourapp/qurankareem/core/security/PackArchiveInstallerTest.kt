package com.yourapp.qurankareem.core.security

import com.yourapp.qurankareem.core.network.model.PackDescriptor
import com.yourapp.qurankareem.core.network.model.PackType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.GZIPOutputStream

/**
 * Verifies Section B.3 double SHA-256 checksum enforcement and temp-file cleanup
 * when a single byte is corrupted in a downloaded content pack.
 */
class PackArchiveInstallerTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun installGzipPack_succeedsWhenBothChecksumsMatch() {
        val payload = "verified-sqlite-content".toByteArray()
        val gzBytes = gzip(payload)
        val compressed = tempFolder.newFile("pack.db.gz").apply { writeBytes(gzBytes) }
        val targetDir = tempFolder.newFolder("packs")

        val descriptor = PackDescriptor(
            id = "trans_ps_abdulwali",
            type = PackType.TRANSLATION,
            lang = "ps",
            title = "Pashto — Abdul Wali",
            source = "AlQuran Cloud",
            license = "Attribution",
            version = 1,
            minAppVersion = 1,
            sizeBytes = gzBytes.size.toLong(),
            url = "https://cdn.example.com/packs/trans_ps_abdulwali_v1.db.gz",
            sha256 = ManifestVerifier.sha256Hex(gzBytes.inputStream()),
            uncompressedSha256 = ManifestVerifier.sha256Hex(payload.inputStream())
        )

        val result = PackArchiveInstaller.installGzipPack(compressed, descriptor, targetDir)

        assertTrue(result.isSuccess)
        val installed = result.getOrThrow()
        assertEquals(String(payload), installed.readText())
        assertFalse(compressed.exists())
    }

    @Test
    fun installGzipPack_rejectsSingleByteFlipAndCleansUpTempFiles() {
        val payload = "verified-sqlite-content".toByteArray()
        val gzBytes = gzip(payload)
        val corrupted = gzBytes.copyOf().also { it[it.lastIndex] = (it.last().toInt() xor 0x01).toByte() }
        val compressed = tempFolder.newFile("corrupt.db.gz").apply { writeBytes(corrupted) }
        val targetDir = tempFolder.newFolder("packs_corrupt")

        val descriptor = PackDescriptor(
            id = "trans_en_sahih",
            type = PackType.TRANSLATION,
            lang = "en",
            title = "Sahih International",
            source = "Tanzil",
            license = "CC-BY",
            version = 1,
            minAppVersion = 1,
            sizeBytes = gzBytes.size.toLong(),
            url = "https://cdn.example.com/packs/trans_en_sahih_v1.db.gz",
            sha256 = ManifestVerifier.sha256Hex(gzBytes.inputStream()),
            uncompressedSha256 = ManifestVerifier.sha256Hex(payload.inputStream())
        )

        val result = PackArchiveInstaller.installGzipPack(compressed, descriptor, targetDir)

        assertTrue(result.isFailure)
        assertTrue(targetDir.listFiles().isNullOrEmpty())
        assertFalse(compressed.exists())
    }

    private fun gzip(input: ByteArray): ByteArray = ByteArrayOutputStream().use { bos ->
        GZIPOutputStream(bos).use { it.write(input) }
        bos.toByteArray()
    }
}

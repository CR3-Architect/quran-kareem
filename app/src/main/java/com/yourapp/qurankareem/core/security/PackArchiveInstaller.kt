package com.yourapp.qurankareem.core.security

import com.yourapp.qurankareem.core.network.model.PackDescriptor
import com.yourapp.qurankareem.core.network.model.PackType
import java.io.File
import java.io.IOException
import java.util.zip.GZIPInputStream

/**
 * Enforces Section B.3 security contract for every downloaded content pack:
 * 1. Verify compressed download SHA-256 BEFORE inflating.
 * 2. Stream-inflate with a strict byte cap (min(12x declared size, pack max ceiling)) to stop gzip bombs.
 * 3. Verify uncompressed SQLite SHA-256 BEFORE atomic rename into files/packs/.
 * 4. Delete temp files immediately on any mismatch or error.
 */
object PackArchiveInstaller {
    private const val MAX_RATIO = 12L

    private fun ceilingBytesFor(type: PackType): Long = when (type) {
        PackType.TRANSLATION -> 40L * 1024 * 1024
        PackType.TAFSEER -> 120L * 1024 * 1024
        PackType.MUSHAF_LAYOUT -> 80L * 1024 * 1024
        PackType.RECITATION_TIMING -> 60L * 1024 * 1024
        PackType.HADITH -> 120L * 1024 * 1024
        PackType.MASAIL -> 60L * 1024 * 1024
        PackType.FONT -> 25L * 1024 * 1024
        PackType.AZAN_AUDIO -> 25L * 1024 * 1024
    }

    fun installGzipPack(
        compressedTempFile: File,
        descriptor: PackDescriptor,
        targetDir: File
    ): Result<File> {
        val inflatedTemp = File(targetDir, "${descriptor.id}_v${descriptor.version}.tmp")
        val finalFile = File(targetDir, "${descriptor.id}_v${descriptor.version}.db")

        return try {
            targetDir.mkdirs()

            // Step 1: Verify compressed SHA-256 before inflating
            if (!ManifestVerifier.matchesSha256(compressedTempFile, descriptor.sha256)) {
                throw SecurityException("Compressed SHA-256 mismatch for pack ${descriptor.id}")
            }

            // Step 2: Bounded streaming gunzip (gzip bomb protection)
            val maxAllowedBytes = minOf(
                maxOf(descriptor.sizeBytes * MAX_RATIO, 1L * 1024 * 1024),
                ceilingBytesFor(descriptor.type)
            )
            var totalWritten = 0L
            GZIPInputStream(compressedTempFile.inputStream().buffered()).use { gz ->
                inflatedTemp.outputStream().buffered().use { out ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = gz.read(buffer)
                        if (read <= 0) break
                        totalWritten += read
                        if (totalWritten > maxAllowedBytes) {
                            throw IOException("Pack ${descriptor.id} exceeded safe decompression limit ($maxAllowedBytes bytes)")
                        }
                        out.write(buffer, 0, read)
                    }
                }
            }

            // Step 3: Verify uncompressed SQLite SHA-256 before exposing pack
            if (!ManifestVerifier.matchesSha256(inflatedTemp, descriptor.uncompressedSha256)) {
                throw SecurityException("Uncompressed SHA-256 mismatch for pack ${descriptor.id}")
            }

            // Step 4: Atomic promote into final destination
            if (finalFile.exists()) finalFile.delete()
            if (!inflatedTemp.renameTo(finalFile)) {
                inflatedTemp.copyTo(finalFile, overwrite = true)
                inflatedTemp.delete()
            }
            Result.success(finalFile)
        } catch (e: Exception) {
            inflatedTemp.delete()
            Result.failure(e)
        } finally {
            compressedTempFile.delete()
        }
    }
}

package com.yourapp.qurankareem.core.network.model

import kotlinx.serialization.Serializable

@Serializable
enum class PackType {
    TRANSLATION,
    TAFSEER,
    MUSHAF_LAYOUT,
    RECITATION_TIMING,
    HADITH,
    MASAIL,
    FONT,
    AZAN_AUDIO
}

/**
 * Static HTTPS CDN manifest contract verified via detached `manifest.json.sig` (Ed25519 / Tink).
 */
@Serializable
data class CdnManifest(
    val schemaVersion: Int,
    val generatedAt: String,
    val packs: List<PackDescriptor>
)

@Serializable
data class PackDescriptor(
    val id: String,
    val type: PackType,
    val lang: String,
    val title: String,
    val source: String,
    val license: String,
    val version: Int,
    val minAppVersion: Int,
    val sizeBytes: Long,
    val url: String,
    val sha256: String,
    val uncompressedSha256: String,
    val layoutId: String? = null, // e.g., MADANI_15_LINE, INDOPAK_15_LINE, INDOPAK_16_LINE
    val madhhab: String? = null   // e.g., HANAFI, SHAFII, CONSENSUS
)

package com.yourapp.qurankareem.core.database.localstate.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

object TargetType {
    const val AYAH = "AYAH"
    const val SURAH = "SURAH"
    const val PAGE = "PAGE"
    const val DUA = "DUA"
    const val HADITH = "HADITH"
    const val MASAIL = "MASAIL"
}

object ItemStatus {
    const val NONE = "NONE"
    const val CHECK_LATER = "CHECK_LATER"
    const val IN_PROGRESS = "IN_PROGRESS"
    const val DONE = "DONE"
}

object ProgressSlot {
    const val LAST_READ_MUSHAF = "LAST_READ_MUSHAF"
    const val LAST_READ_LIST = "LAST_READ_LIST"
    const val LAST_LISTEN = "LAST_LISTEN"
}

/**
 * Device-only user state keyed strictly by canonical natural keys (never internal row IDs).
 * Retain row while any of isFavorite, isBookmarked, status != NONE, note != null, or tags exist.
 */
@Entity(
    tableName = "saved_items",
    indices = [
        Index(value = ["targetType", "targetKey"], unique = true),
        Index(value = ["isFavorite"]),
        Index(value = ["isBookmarked"]),
        Index(value = ["status"])
    ]
)
data class SavedItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val targetType: String,
    val targetKey: String, // e.g., "1:7", "dua:morning_12", "masail:hanafi_wudu_01"
    val surahNumber: Int? = null,
    val ayahNumber: Int? = null,
    val pageNumber: Int? = null,
    val isFavorite: Boolean = false,
    val isBookmarked: Boolean = false,
    val status: String = ItemStatus.NONE,
    val highlightColor: String? = null,
    val note: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "tags",
    indices = [Index(value = ["name"], unique = true)]
)
data class TagEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorHex: String
)

@Entity(
    tableName = "saved_item_tags",
    primaryKeys = ["savedItemId", "tagId"],
    foreignKeys = [
        ForeignKey(
            entity = SavedItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["savedItemId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TagEntity::class,
            parentColumns = ["id"],
            childColumns = ["tagId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["tagId"])]
)
data class SavedItemTagCrossRef(
    val savedItemId: Long,
    val tagId: Long
)

@Entity(tableName = "progress_state")
data class ProgressStateEntity(
    @PrimaryKey val slotKey: String, // LAST_READ_MUSHAF | LAST_READ_LIST | LAST_LISTEN
    val surahNumber: Int,
    val ayahNumber: Int,
    val pageNumber: Int,
    val layoutId: String? = null,
    val scrollOffsetPx: Int = 0,
    val reciterId: String? = null,
    val audioPositionMs: Long = 0L,
    val updatedAt: Long
)

@Entity(tableName = "surah_completion")
data class SurahCompletionEntity(
    @PrimaryKey val surahNumber: Int,
    val completedCount: Int = 0,
    val lastCompletedAt: Long? = null
)

/**
 * Schema contract for independently downloadable Masail & Hadith CDN packs.
 * Explicit madhhab, scholar source, reference citation, and verified date allow
 * adding Shafi'i, Maliki, Hanbali, or Ja'fari packs later with zero schema migrations.
 */
@Entity(
    tableName = "pack_masail",
    indices = [Index(value = ["madhhab", "category"])]
)
data class MasailPackEntity(
    @PrimaryKey val stableKey: String, // e.g., "masail:hanafi_wudu_01"
    val category: String,
    val language: String,
    val madhhab: String, // HANAFI | SHAFII | MALIKI | HANBALI | JAFARI | CONSENSUS
    val question: String,
    val answer: String,
    val scholarSource: String,
    val referenceCitation: String,
    val verifiedDate: String, // ISO-8601 date, e.g., "2026-12-20"
    val verificationStatus: String // SCHOLAR_VERIFIED | SOURCE_CITED
)

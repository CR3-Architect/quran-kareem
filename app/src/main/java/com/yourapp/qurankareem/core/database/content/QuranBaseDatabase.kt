package com.yourapp.qurankareem.core.database.content

import androidx.room3.ColumnInfo
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.Fts5
import androidx.room3.Index
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "surahs")
data class SurahEntity(
    @PrimaryKey val surahNumber: Int,
    val arabicName: String,
    val transliteratedName: String,
    val englishMeaning: String,
    val revelationType: String, // "MECCAN" or "MEDINAN"
    val ayahCount: Int,
    val startPageMadani: Int,
    val startJuz: Int,
    val startHizb: Int
)

/**
 * Core Arabic Ayah table — strictly split by purpose so Tajweed tags never break search:
 * - [textPlain]: pure unaltered Uthmani/IndoPak script (Tajweed OFF)
 * - [textSearchClean]: stripped of tashkeel/diacritics & tags for @Fts5 search
 * - [textTajweed]: inline semantic rule markers (e.g., [m6]...[/m6]), NEVER hex colors or offsets
 */
@Entity(
    tableName = "ayahs",
    indices = [
        Index(value = ["surahNumber", "ayahNumber"], unique = true),
        Index(value = ["pageMadani"]),
        Index(value = ["juzNumber"])
    ]
)
data class AyahEntity(
    @PrimaryKey val id: Int,
    val surahNumber: Int,
    val ayahNumber: Int,
    val globalAyahNumber: Int,
    val juzNumber: Int,
    val hizbNumber: Int,
    val rukuNumber: Int,
    val pageMadani: Int,
    val isSajda: Boolean,
    val textPlain: String,
    val textSearchClean: String,
    val textTajweed: String,
    val textIndoPakPlain: String
)

@Fts5(contentEntity = AyahEntity::class)
@Entity(tableName = "ayahs_fts")
data class AyahFtsEntity(
    @ColumnInfo(name = "textSearchClean")
    val textSearchClean: String
)

/**
 * Flexible line-count Mushaf page mapping supporting 15-line Madani, 15-line IndoPak,
 * 16-line IndoPak, 13-line IndoPak, and 14-line IndoPak editions without changing core Ayah rows.
 */
@Entity(
    tableName = "mushaf_page_map",
    primaryKeys = ["layoutId", "pageNumber", "lineNumber"],
    indices = [Index(value = ["layoutId", "surahNumber", "startAyahNumber"])]
)
data class MushafPageLineEntity(
    val layoutId: String, // e.g., MADANI_15_LINE, INDOPAK_15_LINE, INDOPAK_16_LINE, INDOPAK_13_LINE
    val pageNumber: Int,
    val lineNumber: Int,
    val lineType: String, // "SURAH_HEADER", "BISMILLAH", "AYAH"
    val surahNumber: Int,
    val startAyahNumber: Int,
    val endAyahNumber: Int,
    val juzNumber: Int,
    val hizbNumber: Int,
    val lineText: String
)

@Entity(
    tableName = "core_duas",
    indices = [Index(value = ["categoryId"])]
)
data class CoreDuaEntity(
    @PrimaryKey val stableKey: String, // e.g., "dua:morning_1"
    val categoryId: String,
    val arabicText: String,
    val transliteration: String,
    val englishTranslation: String,
    val repeatCount: Int,
    val sourceReference: String
)

@Dao
interface QuranBaseDao {
    @Query("SELECT * FROM surahs ORDER BY surahNumber ASC")
    fun observeAllSurahs(): Flow<List<SurahEntity>>

    @Query("SELECT * FROM surahs WHERE surahNumber = :surahNumber LIMIT 1")
    suspend fun getSurah(surahNumber: Int): SurahEntity?

    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    fun observeAyahsBySurah(surahNumber: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber LIMIT 1")
    suspend fun getAyah(surahNumber: Int, ayahNumber: Int): AyahEntity?

    @Query("SELECT * FROM ayahs WHERE globalAyahNumber = :globalNumber LIMIT 1")
    suspend fun getAyahByGlobalNumber(globalNumber: Int): AyahEntity?

    @Query("SELECT * FROM ayahs WHERE surahNumber IN (:surahNumbers)")
    suspend fun getAyahsBySurahs(surahNumbers: List<Int>): List<AyahEntity>

    @Query(
        """
        SELECT a.* FROM ayahs a
        JOIN ayahs_fts f ON a.id = f.rowid
        WHERE ayahs_fts MATCH :query
        LIMIT :limit
        """
    )
    suspend fun searchAyahsFts(query: String, limit: Int = 60): List<AyahEntity>

    @Query("SELECT * FROM mushaf_page_map WHERE layoutId = :layoutId AND pageNumber = :pageNumber ORDER BY lineNumber ASC")
    suspend fun getPageLines(layoutId: String, pageNumber: Int): List<MushafPageLineEntity>

    @Query("SELECT MAX(pageNumber) FROM mushaf_page_map WHERE layoutId = :layoutId")
    suspend fun getPageCount(layoutId: String): Int?

    @Query("SELECT * FROM core_duas ORDER BY categoryId, stableKey")
    fun observeAllDuas(): Flow<List<CoreDuaEntity>>
}

@Database(
    entities = [
        SurahEntity::class,
        AyahEntity::class,
        AyahFtsEntity::class,
        MushafPageLineEntity::class,
        CoreDuaEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class QuranBaseDatabase : RoomDatabase() {
    abstract fun quranBaseDao(): QuranBaseDao

    companion object {
        const val DB_NAME = "quran_base.db"
        const val ASSET_PATH = "db/quran_base.db"
    }
}

package com.yourapp.qurankareem.core.database.localstate.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import com.yourapp.qurankareem.core.database.localstate.entity.ProgressStateEntity
import com.yourapp.qurankareem.core.database.localstate.entity.SavedItemEntity
import com.yourapp.qurankareem.core.database.localstate.entity.SavedItemTagCrossRef
import com.yourapp.qurankareem.core.database.localstate.entity.SurahCompletionEntity
import com.yourapp.qurankareem.core.database.localstate.entity.TagEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalStateDao {
    @Query("SELECT * FROM saved_items ORDER BY updatedAt DESC")
    fun observeAllSavedItems(): Flow<List<SavedItemEntity>>

    @Query("SELECT * FROM saved_items WHERE targetType = :type AND targetKey = :key LIMIT 1")
    suspend fun getSavedItem(type: String, key: String): SavedItemEntity?

    @Query("SELECT * FROM saved_items WHERE targetType = :type AND isBookmarked = 1 ORDER BY updatedAt DESC")
    fun observeBookmarks(type: String): Flow<List<SavedItemEntity>>

    @Query("SELECT * FROM saved_items WHERE isFavorite = 1 ORDER BY updatedAt DESC")
    fun observeFavorites(): Flow<List<SavedItemEntity>>

    @Query("SELECT * FROM saved_items WHERE status = :status ORDER BY updatedAt DESC")
    fun observeByStatus(status: String): Flow<List<SavedItemEntity>>

    @Upsert
    suspend fun upsertSavedItem(item: SavedItemEntity): Long

    @Delete
    suspend fun deleteSavedItem(item: SavedItemEntity)

    @Query("SELECT * FROM tags ORDER BY name ASC")
    fun observeAllTags(): Flow<List<TagEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTag(tag: TagEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun attachTag(crossRef: SavedItemTagCrossRef)

    @Delete
    suspend fun detachTag(crossRef: SavedItemTagCrossRef)

    @Query("SELECT COUNT(*) FROM saved_item_tags WHERE savedItemId = :savedItemId")
    suspend fun countTagsForItem(savedItemId: Long): Int

    @Query("SELECT * FROM progress_state WHERE slotKey = :slotKey LIMIT 1")
    fun observeProgress(slotKey: String): Flow<ProgressStateEntity?>

    @Query("SELECT * FROM progress_state")
    fun observeAllProgress(): Flow<List<ProgressStateEntity>>

    @Upsert
    suspend fun upsertProgress(progress: ProgressStateEntity)

    @Query("SELECT * FROM surah_completion ORDER BY surahNumber ASC")
    fun observeSurahCompletions(): Flow<List<SurahCompletionEntity>>

    @Upsert
    suspend fun upsertSurahCompletion(entry: SurahCompletionEntity)

    @Query("PRAGMA wal_checkpoint(TRUNCATE)")
    suspend fun checkpointWal(): Int
}

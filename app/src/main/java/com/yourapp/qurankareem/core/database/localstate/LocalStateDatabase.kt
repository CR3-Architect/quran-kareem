package com.yourapp.qurankareem.core.database.localstate

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.yourapp.qurankareem.core.database.localstate.dao.LocalStateDao
import com.yourapp.qurankareem.core.database.localstate.entity.ProgressStateEntity
import com.yourapp.qurankareem.core.database.localstate.entity.SavedItemEntity
import com.yourapp.qurankareem.core.database.localstate.entity.SavedItemTagCrossRef
import com.yourapp.qurankareem.core.database.localstate.entity.SurahCompletionEntity
import com.yourapp.qurankareem.core.database.localstate.entity.TagEntity

/**
 * Device-only read-write database backed up via encrypted Android Auto Backup
 * (see res/xml/data_extraction_rules.xml). Never stores personal account info.
 */
@Database(
    entities = [
        SavedItemEntity::class,
        TagEntity::class,
        SavedItemTagCrossRef::class,
        ProgressStateEntity::class,
        SurahCompletionEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class LocalStateDatabase : RoomDatabase() {
    abstract fun localStateDao(): LocalStateDao

    /** Flush WAL journal cleanly on app stop and after major bookmark/tag edits. */
    suspend fun safeWalCheckpoint() {
        runCatching { localStateDao().checkpointWal() }
    }

    companion object {
        const val DB_NAME = "local_state.db"
    }
}

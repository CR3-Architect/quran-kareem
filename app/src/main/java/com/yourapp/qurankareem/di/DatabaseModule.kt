package com.yourapp.qurankareem.di

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.yourapp.qurankareem.core.database.content.QuranBaseDatabase
import com.yourapp.qurankareem.core.database.localstate.LocalStateDatabase
import com.yourapp.qurankareem.core.database.localstate.dao.LocalStateDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideLocalStateDatabase(@ApplicationContext context: Context): LocalStateDatabase =
        Room.databaseBuilder<LocalStateDatabase>(
            context = context,
            name = context.getDatabasePath(LocalStateDatabase.DB_NAME).absolutePath
        )
            .setDriver(BundledSQLiteDriver()) // 2.7.1 — 16 KB native .so aligned
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()

    @Provides
    fun provideLocalStateDao(db: LocalStateDatabase): LocalStateDao = db.localStateDao()

    @Provides
    @Singleton
    fun provideQuranBaseDatabase(@ApplicationContext context: Context): QuranBaseDatabase =
        Room.databaseBuilder<QuranBaseDatabase>(
            context = context,
            name = context.getDatabasePath(QuranBaseDatabase.DB_NAME).absolutePath
        )
            .createFromAsset(QuranBaseDatabase.ASSET_PATH)
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
}

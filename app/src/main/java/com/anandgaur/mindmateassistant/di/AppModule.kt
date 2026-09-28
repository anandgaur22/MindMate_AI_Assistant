package com.anandgaur.mindmateassistant.di

import android.content.Context
import androidx.room.Room
import com.anandgaur.mindmateassistant.data.local.MindMateDatabase
import com.anandgaur.mindmateassistant.data.local.dao.MemoryDao
import com.anandgaur.mindmateassistant.data.local.dao.NotesDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

/** Provides concrete singletons (DB, DAOs, app-wide coroutine scope). Interface bindings live in
 *  [BindingsModule]. */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MindMateDatabase =
        Room.databaseBuilder(context, MindMateDatabase::class.java, MindMateDatabase.NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideNotesDao(db: MindMateDatabase): NotesDao = db.notesDao()

    @Provides
    fun provideMemoryDao(db: MindMateDatabase): MemoryDao = db.memoryDao()

    /** Application-lifetime scope for background work (memory extraction, context compression). */
    @Provides
    @Singleton
    fun provideAppScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
}

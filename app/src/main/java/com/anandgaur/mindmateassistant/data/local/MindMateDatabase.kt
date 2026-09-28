package com.anandgaur.mindmateassistant.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.anandgaur.mindmateassistant.data.local.dao.MemoryDao
import com.anandgaur.mindmateassistant.data.local.dao.NotesDao
import com.anandgaur.mindmateassistant.data.local.entity.MemoryFactEntity
import com.anandgaur.mindmateassistant.data.local.entity.NoteEntity

@Database(
    entities = [NoteEntity::class, MemoryFactEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MindMateDatabase : RoomDatabase() {
    abstract fun notesDao(): NotesDao
    abstract fun memoryDao(): MemoryDao

    companion object {
        const val NAME = "mindmate.db"
    }
}

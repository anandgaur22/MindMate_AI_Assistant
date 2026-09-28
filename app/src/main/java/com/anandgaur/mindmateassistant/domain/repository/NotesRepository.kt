package com.anandgaur.mindmateassistant.domain.repository

import com.anandgaur.mindmateassistant.domain.model.Note
import kotlinx.coroutines.flow.Flow

interface NotesRepository {
    fun observeNotes(): Flow<List<Note>>
    suspend fun addNote(title: String, content: String): Long
    suspend fun search(query: String): List<Note>
    suspend fun delete(id: Long)
}

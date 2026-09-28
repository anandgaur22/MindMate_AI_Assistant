package com.anandgaur.mindmateassistant.data.repository

import com.anandgaur.mindmateassistant.data.local.dao.NotesDao
import com.anandgaur.mindmateassistant.data.local.entity.NoteEntity
import com.anandgaur.mindmateassistant.domain.model.Note
import com.anandgaur.mindmateassistant.domain.repository.NotesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotesRepositoryImpl @Inject constructor(
    private val dao: NotesDao
) : NotesRepository {

    override fun observeNotes(): Flow<List<Note>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun addNote(title: String, content: String): Long =
        dao.insert(NoteEntity(title = title.ifBlank { "Untitled" }, content = content))

    override suspend fun search(query: String): List<Note> =
        (if (query.isBlank()) dao.getAll() else dao.search(query)).map { it.toDomain() }

    override suspend fun delete(id: Long) = dao.deleteById(id)
}

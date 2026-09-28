package com.anandgaur.mindmateassistant.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.anandgaur.mindmateassistant.domain.model.Note

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toDomain() = Note(id = id, title = title, content = content, createdAt = createdAt)

    companion object {
        fun fromDomain(note: Note) =
            NoteEntity(id = note.id, title = note.title, content = note.content, createdAt = note.createdAt)
    }
}

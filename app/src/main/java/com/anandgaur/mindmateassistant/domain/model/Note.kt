package com.anandgaur.mindmateassistant.domain.model

/** A note saved by the user (or by the assistant via the saveNote tool). */
data class Note(
    val id: Long = 0,
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)

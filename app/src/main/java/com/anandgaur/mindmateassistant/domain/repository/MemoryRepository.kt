package com.anandgaur.mindmateassistant.domain.repository

import com.anandgaur.mindmateassistant.domain.model.MemoryFact
import kotlinx.coroutines.flow.Flow

interface MemoryRepository {
    fun observeFacts(): Flow<List<MemoryFact>>
    suspend fun getAll(): List<MemoryFact>

    /**
     * Store extracted facts, de-duplicating against existing ones (embedding cosine similarity
     * > 0.9 counts as a duplicate and is skipped). Returns the number actually inserted.
     */
    suspend fun storeFacts(facts: List<MemoryFact>): Int

    /** Build the profile string injected into the Gemini system instruction. */
    suspend fun getUserProfile(): String

    suspend fun forget(id: Long)
    suspend fun clearAll()
}

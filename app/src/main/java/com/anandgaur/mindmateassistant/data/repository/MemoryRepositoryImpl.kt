package com.anandgaur.mindmateassistant.data.repository

import com.anandgaur.mindmateassistant.data.local.dao.MemoryDao
import com.anandgaur.mindmateassistant.data.local.entity.MemoryFactEntity
import com.anandgaur.mindmateassistant.data.memory.EmbeddingService
import com.anandgaur.mindmateassistant.domain.model.MemoryCategory
import com.anandgaur.mindmateassistant.domain.model.MemoryFact
import com.anandgaur.mindmateassistant.domain.repository.MemoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MemoryRepositoryImpl @Inject constructor(
    private val dao: MemoryDao,
    private val embeddings: EmbeddingService
) : MemoryRepository {

    override fun observeFacts(): Flow<List<MemoryFact>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getAll(): List<MemoryFact> = dao.getAll().map { it.toDomain() }

    /**
     * De-duplicate against everything already stored (and against earlier items in this same batch)
     * using embedding cosine similarity. Anything scoring above [DUPLICATE_THRESHOLD] is skipped.
     */
    override suspend fun storeFacts(facts: List<MemoryFact>): Int {
        if (facts.isEmpty()) return 0
        val existing = dao.getAll().toMutableList()
        var inserted = 0

        for (fact in facts) {
            val text = fact.fact.trim()
            if (text.isEmpty()) continue

            val vector = embeddings.embed(text)
            val isDuplicate = existing.any { stored ->
                val storedVec = stored.embeddingVector() ?: embeddings.embed(stored.fact)
                embeddings.cosineSimilarity(vector, storedVec) > DUPLICATE_THRESHOLD
            }
            if (isDuplicate) continue

            val entity = MemoryFactEntity(
                fact = text,
                category = fact.category.name.lowercase(),
                confidence = fact.confidence,
                embedding = vector.joinToString(",")
            )
            val id = dao.insert(entity)
            existing += entity.copy(id = id)
            inserted++
        }
        return inserted
    }

    /**
     * Build the profile injected into the Gemini system instruction. Grouped by category and kept
     * compact so it does not dominate the context window.
     */
    override suspend fun getUserProfile(): String {
        val facts = dao.getAll()
        if (facts.isEmpty()) return ""

        val byCategory = facts.groupBy { MemoryCategory.fromRaw(it.category) }
        return buildString {
            append("What you know about the user (from previous conversations):\n")
            MemoryCategory.entries.forEach { category ->
                val items = byCategory[category].orEmpty()
                if (items.isNotEmpty()) {
                    append("- ${category.name.lowercase().replaceFirstChar { it.uppercase() }}: ")
                    append(items.joinToString("; ") { it.fact })
                    append("\n")
                }
            }
        }.trim()
    }

    override suspend fun forget(id: Long) = dao.deleteById(id)

    override suspend fun clearAll() = dao.clearAll()

    private companion object {
        const val DUPLICATE_THRESHOLD = 0.9f
    }
}

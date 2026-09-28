package com.anandgaur.mindmateassistant.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.anandgaur.mindmateassistant.domain.model.MemoryCategory
import com.anandgaur.mindmateassistant.domain.model.MemoryFact

@Entity(tableName = "memory_facts")
data class MemoryFactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fact: String,
    val category: String,
    val confidence: Float = 1.0f,
    /**
     * Pre-computed embedding of [fact], stored as a comma-separated string, used for cosine
     * de-duplication when new facts are extracted. Null if embeddings are unavailable.
     */
    val embedding: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toDomain() = MemoryFact(
        id = id,
        fact = fact,
        category = MemoryCategory.fromRaw(category),
        confidence = confidence,
        createdAt = createdAt
    )

    fun embeddingVector(): FloatArray? =
        embedding?.split(",")?.mapNotNull { it.toFloatOrNull() }?.toFloatArray()?.takeIf { it.isNotEmpty() }
}

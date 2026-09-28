package com.anandgaur.mindmateassistant.domain.model

/**
 * A durable fact the assistant remembers about the user across conversations (Pillar 3, Layer 2).
 * Surfaced on the Memory screen where the user can review and delete each one.
 */
data class MemoryFact(
    val id: Long = 0,
    val fact: String,
    val category: MemoryCategory,
    val confidence: Float = 1.0f,
    val createdAt: Long = System.currentTimeMillis()
)

enum class MemoryCategory {
    PERSONAL, WORK, PREFERENCE, PROJECT, OTHER;

    companion object {
        fun fromRaw(raw: String?): MemoryCategory = when (raw?.trim()?.lowercase()) {
            "personal" -> PERSONAL
            "work" -> WORK
            "preference" -> PREFERENCE
            "project" -> PROJECT
            else -> OTHER
        }
    }
}

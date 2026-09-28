package com.anandgaur.mindmateassistant.data.memory

import com.anandgaur.mindmateassistant.domain.model.MemoryCategory
import com.anandgaur.mindmateassistant.domain.model.MemoryFact
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import javax.inject.Inject
import javax.inject.Singleton

/**
 * PILLAR 3, Layer 2 — after a conversation turn, asks Gemini to distil DURABLE facts about the
 * user (name, job, location, stable preferences, ongoing projects) and ignore transient states
 * (mood, what they ate today). Returns structured facts for de-duplicated storage.
 */
@Singleton
class MemoryExtractor @Inject constructor() {

    private val model: GenerativeModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-2.0-flash",
            systemInstruction = content { text(SYSTEM_PROMPT) }
        )
    }

    suspend fun extract(userText: String, assistantText: String): List<MemoryFact> =
        withContext(Dispatchers.IO) {
            if (userText.isBlank()) return@withContext emptyList()
            runCatching {
                val prompt = """
                    Conversation turn:
                    User: $userText
                    Assistant: $assistantText

                    Extract durable facts about the USER only. Respond with a JSON array.
                """.trimIndent()

                val response = model.generateContent(content { text(prompt) })
                parse(response.text.orEmpty())
            }.getOrDefault(emptyList())
        }

    private fun parse(raw: String): List<MemoryFact> {
        // Be tolerant of stray prose or markdown fences around the JSON array.
        val start = raw.indexOf('[')
        val end = raw.lastIndexOf(']')
        if (start < 0 || end <= start) return emptyList()
        val jsonText = raw.substring(start, end + 1)
        return runCatching {
            val array = JSONArray(jsonText)
            (0 until array.length()).mapNotNull { i ->
                val obj = array.optJSONObject(i) ?: return@mapNotNull null
                val fact = obj.optString("fact").trim()
                if (fact.isEmpty()) return@mapNotNull null
                MemoryFact(
                    fact = fact,
                    category = MemoryCategory.fromRaw(obj.optString("category")),
                    confidence = obj.optDouble("confidence", 1.0).toFloat().coerceIn(0f, 1f)
                )
            }
        }.getOrDefault(emptyList())
    }

    private companion object {
        val SYSTEM_PROMPT = """
            You extract long-term memory about a user from a conversation turn.
            Return ONLY a JSON array (no prose, no markdown fences). Each element:
              {"fact": "...", "category": "personal|work|preference|project", "confidence": 0.0-1.0}
            Rules:
            - Include only DURABLE facts: name, job/role, location, stable preferences, ongoing projects,
              relationships, goals.
            - IGNORE transient states: current mood, what they ate, one-off tasks, the weather.
            - If nothing durable is present, return [].
            - Keep each fact short and self-contained.
        """.trimIndent()
    }
}

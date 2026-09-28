package com.anandgaur.mindmateassistant.data.memory

import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.Chat
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * PILLAR 3, Layer 3 — keeps the context window bounded. When the running history grows past
 * [THRESHOLD] messages, the oldest ones are summarised into a few sentences by Gemini and replaced
 * with that summary, while the most recent [KEEP_VERBATIM] messages are preserved word-for-word.
 *
 * Returns a NEW chat seeded with the compacted history (Firebase's Chat history is append-only),
 * or null if no compression was needed. The caller swaps its active chat for the returned one.
 */
@Singleton
class ContextManager @Inject constructor() {

    suspend fun compressIfNeeded(model: GenerativeModel?, chat: Chat?): Chat? =
        withContext(Dispatchers.IO) {
            if (model == null || chat == null) return@withContext null
            val history = chat.history.toList()
            if (history.size <= THRESHOLD) return@withContext null

            val older = history.dropLast(KEEP_VERBATIM)
            var recent = history.takeLast(KEEP_VERBATIM)
            // History must start with a user turn and alternate; trim leading model turns.
            while (recent.isNotEmpty() && recent.first().role == "model") {
                recent = recent.drop(1)
            }
            if (older.isEmpty()) return@withContext null

            val transcript = older.joinToString("\n") { c ->
                val who = if (c.role == "model") "Assistant" else "User"
                "$who: ${c.textOf()}"
            }

            val summaryResponse = runCatching {
                model.generateContent(
                    content {
                        text(
                            "Summarise the following earlier conversation in 3-4 sentences, keeping " +
                                "any facts, decisions, or context that later messages might rely on:\n\n$transcript"
                        )
                    }
                ).text
            }.getOrNull().orEmpty().ifBlank { return@withContext null }

            val seeded = buildList {
                add(content("user") { text("[Earlier conversation summary]\n$summaryResponse") })
                add(content("model") { text("Got it — I'll keep that context in mind.") })
                addAll(recent)
            }
            model.startChat(history = seeded.toMutableList())
        }

    private fun Content.textOf(): String =
        parts.joinToString(" ") { part ->
            (part as? com.google.firebase.ai.type.TextPart)?.text ?: ""
        }.trim()

    private companion object {
        const val THRESHOLD = 20
        const val KEEP_VERBATIM = 10
    }
}

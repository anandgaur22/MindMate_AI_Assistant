package com.anandgaur.mindmateassistant.domain.engine

import android.graphics.Bitmap
import com.anandgaur.mindmateassistant.domain.model.ChatEvent
import kotlinx.coroutines.flow.Flow

/**
 * The three interchangeable "brains", behind interfaces so the domain router never depends on
 * Firebase or ML Kit directly (Clean Architecture). Concrete implementations live in the data layer.
 */

/** Online Gemini 2.0 Flash with streaming + agentic tools (Pillars 1 & 2). */
interface CloudChatEngine {
    /** Streams the answer for one user turn, running the agentic tool loop as needed. */
    fun send(text: String, images: List<Bitmap>): Flow<ChatEvent>

    /** Rebuild the chat session, e.g. after memory changes or a "new chat" action. */
    suspend fun reset()
}

/** On-device Gemini Nano via ML Kit GenAI: summarise / proofread only, no tools (Pillar 4). */
interface OnDeviceChatEngine {
    fun send(text: String, images: List<Bitmap>): Flow<ChatEvent>
}

/** Last resort when fully offline with no on-device model: cached / honest fallback (Pillar 4). */
interface OfflineResponder {
    fun respond(text: String): Flow<ChatEvent>
}

package com.anandgaur.mindmateassistant.domain.model

import android.graphics.Bitmap
import java.util.UUID

/**
 * A single item in the conversation.
 *
 * Modelled as a sealed class so every UI branch is *forced* to handle both a user turn and an
 * assistant turn — there are no forgotten null checks. Multimodal from the start: a user message
 * can carry text, images, or both.
 */
sealed class ChatMessage {
    abstract val id: String
    abstract val timestamp: Long

    data class UserMessage(
        val text: String,
        val images: List<Bitmap> = emptyList(),
        override val id: String = UUID.randomUUID().toString(),
        override val timestamp: Long = System.currentTimeMillis()
    ) : ChatMessage()

    data class AssistantMessage(
        val text: String = "",
        /** True while tokens are still streaming in; the UI shows a live "typing" effect. */
        val isStreaming: Boolean = false,
        /** Names of any tools invoked to produce this answer (shown for transparency). */
        val toolsUsed: List<String> = emptyList(),
        /** Which mode produced this message, so the bubble can be labelled. */
        val mode: AssistantMode = AssistantMode.FULL_ONLINE,
        val isError: Boolean = false,
        override val id: String = UUID.randomUUID().toString(),
        override val timestamp: Long = System.currentTimeMillis()
    ) : ChatMessage()
}

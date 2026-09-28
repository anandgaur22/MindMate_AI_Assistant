package com.anandgaur.mindmateassistant.domain.model

/**
 * Fine-grained events streamed out of a session while it answers one user turn.
 *
 * The ViewModel folds these into a single [ChatMessage.AssistantMessage] that it updates *in place*
 * so the bubble appears to type itself. Tool events surface transparency ("[Checking: searchWeb...]")
 * before any result is shown.
 */
sealed interface ChatEvent {
    /** A chunk of assistant text just arrived. Append it to the current bubble. */
    data class Token(val delta: String) : ChatEvent

    /** Gemini decided to call a tool. Emitted BEFORE the tool runs, for transparency. */
    data class ToolStarted(val toolName: String) : ChatEvent

    /** A tool finished executing (result has been fed back to the model). */
    data class ToolFinished(val toolName: String) : ChatEvent

    /** The turn is complete. Carries the full list of tools used for the final bubble. */
    data class Completed(val toolsUsed: List<String> = emptyList()) : ChatEvent

    /** Something went wrong. The message is user-safe. */
    data class Failed(val message: String) : ChatEvent
}

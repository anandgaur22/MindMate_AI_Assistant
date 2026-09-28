package com.anandgaur.mindmateassistant.data.ai

import com.anandgaur.mindmateassistant.domain.engine.OfflineResponder
import com.anandgaur.mindmateassistant.domain.model.ChatEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * PILLAR 4, lowest tier — fully offline with no on-device model. Returns a cached answer if we have
 * one for this question, otherwise an honest, non-cryptic message describing what MindMate can and
 * cannot do right now. Never a bare error.
 */
@Singleton
class OfflineResponderImpl @Inject constructor(
    private val cache: ResponseCache
) : OfflineResponder {

    override fun respond(text: String): Flow<ChatEvent> = flow {
        val cached = cache.get(text)
        val message = if (cached != null) {
            "You're offline, so here's what I told you before:\n\n$cached"
        } else {
            "I'm offline right now and can't reach the internet, so I can't answer that. " +
                "Your notes and reminders still work, and I'll pick up right where we left off once " +
                "you're back online."
        }
        // Emit as a single block; there is no live generation to stream here.
        emit(ChatEvent.Token(message))
        emit(ChatEvent.Completed())
    }
}

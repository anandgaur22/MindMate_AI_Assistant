package com.anandgaur.mindmateassistant.domain.model

import android.graphics.Bitmap
import com.anandgaur.mindmateassistant.domain.engine.CloudChatEngine
import com.anandgaur.mindmateassistant.domain.engine.OfflineResponder
import com.anandgaur.mindmateassistant.domain.engine.OnDeviceChatEngine
import kotlinx.coroutines.flow.Flow

/**
 * The concrete path a single message will take, chosen once by the AssistantRouter.
 *
 * Modelling this as a sealed interface means the call site cannot forget a case: every code path
 * either sends via the cloud, via the on-device model, or via the offline responder. This is the
 * one place the "which model?" decision is materialised — no scattered `if (isOnline)` checks.
 */
sealed interface AssistantSession {
    val mode: AssistantMode

    fun send(text: String, images: List<Bitmap>): Flow<ChatEvent>

    /** Online: full capability + tools. */
    data class Cloud(private val engine: CloudChatEngine) : AssistantSession {
        override val mode = AssistantMode.FULL_ONLINE
        override fun send(text: String, images: List<Bitmap>) = engine.send(text, images)
    }

    /** Offline but Nano-capable: summarise / proofread. */
    data class OnDevice(private val engine: OnDeviceChatEngine) : AssistantSession {
        override val mode = AssistantMode.ON_DEVICE
        override fun send(text: String, images: List<Bitmap>) = engine.send(text, images)
    }

    /** Fully offline: cached responses + honest message. */
    data class Offline(private val responder: OfflineResponder) : AssistantSession {
        override val mode = AssistantMode.OFFLINE
        override fun send(text: String, images: List<Bitmap>) = responder.respond(text)
    }
}

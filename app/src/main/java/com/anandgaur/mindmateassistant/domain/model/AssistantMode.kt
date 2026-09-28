package com.anandgaur.mindmateassistant.domain.model

/**
 * Which "brain" is currently answering the user.
 *
 * The [com.anandgaur.mindmateassistant.domain.router.AssistantRouter] selects one of these per
 * message based on network status and on-device capability. The UI shows a persistent indicator
 * (see ModeIndicator) so the user always knows what they are talking to.
 */
enum class AssistantMode {
    /** Online: Firebase AI Logic (Gemini 2.0 Flash). Full capability + agentic tools. */
    FULL_ONLINE,

    /** Offline but the device supports Gemini Nano (ML Kit GenAI). Summarise / proofread only. */
    ON_DEVICE,

    /** Offline and no on-device model. Cached responses + an honest "I'm offline" message. */
    OFFLINE
}

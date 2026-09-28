package com.anandgaur.mindmateassistant.domain.config

import kotlinx.coroutines.flow.StateFlow

/**
 * Kill switches. Non-negotiable design principle #6: every AI feature checks a flag so it can be
 * disabled instantly (e.g. remote config, incident response, or a user toggle in Settings).
 */
interface FeatureFlags {
    /** Master switch. When false the router refuses cloud + on-device inference entirely. */
    val aiEnabled: StateFlow<Boolean>

    /** Allow the agentic tool loop (searchWeb / setReminder / saveNote / readNotes). */
    val toolsEnabled: StateFlow<Boolean>

    /** Allow durable cross-session memory extraction and injection. */
    val memoryEnabled: StateFlow<Boolean>

    fun setAiEnabled(enabled: Boolean)
    fun setToolsEnabled(enabled: Boolean)
    fun setMemoryEnabled(enabled: Boolean)
}

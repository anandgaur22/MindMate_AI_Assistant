package com.anandgaur.mindmateassistant.domain.engine

/**
 * Reports whether this device can run Gemini Nano (ML Kit GenAI). Not every Android device ships
 * the AICore feature, so the router must check before choosing [com.anandgaur.mindmateassistant
 * .domain.model.AssistantSession.OnDevice].
 */
interface OnDeviceAvailability {
    /** Cheap, cached best-effort check used on the hot path when picking a session. */
    fun isAvailableNow(): Boolean

    /** Accurate async check (may download/prepare the feature). Refreshes the cached value. */
    suspend fun refresh(): Boolean
}

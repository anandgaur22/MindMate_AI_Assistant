package com.anandgaur.mindmateassistant.domain.router

import com.anandgaur.mindmateassistant.domain.config.FeatureFlags
import com.anandgaur.mindmateassistant.domain.engine.CloudChatEngine
import com.anandgaur.mindmateassistant.domain.engine.OfflineResponder
import com.anandgaur.mindmateassistant.domain.engine.OnDeviceAvailability
import com.anandgaur.mindmateassistant.domain.engine.OnDeviceChatEngine
import com.anandgaur.mindmateassistant.domain.model.AssistantMode
import com.anandgaur.mindmateassistant.domain.model.AssistantSession
import com.anandgaur.mindmateassistant.domain.network.NetworkMonitor
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject
import javax.inject.Singleton

/**
 * THE BRAIN OF THE APP.
 *
 * Every user message flows through here. In a few milliseconds the router weighs three inputs —
 * the kill switch, network status, and on-device capability — and returns exactly one
 * [AssistantSession]. This single decision point replaces scattered `if (isOnline)` checks and
 * makes the app's behaviour trivial to reason about and test.
 *
 * Selection order:
 *   1. AI disabled (kill switch)        -> Offline (honest message)
 *   2. Online                           -> Cloud   (Gemini 2.0 Flash, full capability + tools)
 *   3. Offline + Nano-capable device    -> OnDevice (summarise / proofread)
 *   4. Otherwise                        -> Offline (cached responses + honest message)
 */
@Singleton
class AssistantRouter @Inject constructor(
    private val networkMonitor: NetworkMonitor,
    private val featureFlags: FeatureFlags,
    private val onDeviceAvailability: OnDeviceAvailability,
    private val cloudEngine: CloudChatEngine,
    private val onDeviceEngine: OnDeviceChatEngine,
    private val offlineResponder: OfflineResponder
) {

    /** Chooses the session for the *next* message. Called on the hot path — must be fast. */
    fun getActiveSession(): AssistantSession = when {
        !featureFlags.aiEnabled.value -> AssistantSession.Offline(offlineResponder)
        networkMonitor.isOnline.value -> AssistantSession.Cloud(cloudEngine)
        onDeviceAvailability.isAvailableNow() -> AssistantSession.OnDevice(onDeviceEngine)
        else -> AssistantSession.Offline(offlineResponder)
    }

    /** Start a fresh conversation: clears the cloud chat history (and its injected memory profile). */
    suspend fun resetConversation() = cloudEngine.reset()

    /** Convenience: run the next turn through the freshly chosen session. */
    fun route(text: String, images: List<android.graphics.Bitmap>): Flow<com.anandgaur.mindmateassistant.domain.model.ChatEvent> =
        getActiveSession().send(text, images)

    /**
     * Reactive view of the current mode for the always-visible UI indicator. Recomputes whenever
     * connectivity or the kill switch changes.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeMode(scope: CoroutineScope): StateFlow<AssistantMode> =
        combine(networkMonitor.isOnline, featureFlags.aiEnabled) { online, aiEnabled ->
            when {
                !aiEnabled -> AssistantMode.OFFLINE
                online -> AssistantMode.FULL_ONLINE
                onDeviceAvailability.isAvailableNow() -> AssistantMode.ON_DEVICE
                else -> AssistantMode.OFFLINE
            }
        }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), AssistantMode.OFFLINE)
}

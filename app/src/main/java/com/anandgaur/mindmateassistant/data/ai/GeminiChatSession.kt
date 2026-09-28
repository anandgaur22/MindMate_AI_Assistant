package com.anandgaur.mindmateassistant.data.ai

import android.graphics.Bitmap
import com.anandgaur.mindmateassistant.data.memory.ContextManager
import com.anandgaur.mindmateassistant.data.memory.MemoryExtractor
import com.anandgaur.mindmateassistant.domain.config.FeatureFlags
import com.anandgaur.mindmateassistant.domain.engine.CloudChatEngine
import com.anandgaur.mindmateassistant.domain.model.ChatEvent
import com.anandgaur.mindmateassistant.domain.repository.MemoryRepository
import com.anandgaur.mindmateassistant.domain.tool.ToolExecutor
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.FunctionCallPart
import com.google.firebase.ai.type.FunctionResponsePart
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Part
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * PILLARS 1 & 2 — the online brain.
 *
 * Wraps a single Firebase AI Logic (Gemini 2.0 Flash) chat, started once so it retains conversation
 * history automatically (Pillar 3, Layer 1). Every turn:
 *   - streams tokens as they arrive (response starts appearing well under 2s),
 *   - runs the agentic tool loop until Gemini produces a final text answer,
 *   - executes multiple tool calls in parallel when Gemini requests several at once,
 *   - after completion, extracts durable memory and compresses history in the background.
 *
 * The user's memory profile is injected as the system instruction, so the assistant "remembers"
 * the user across sessions.
 */
@Singleton
class GeminiChatSession @Inject constructor(
    private val toolExecutor: ToolExecutor,
    private val memoryRepository: MemoryRepository,
    private val memoryExtractor: MemoryExtractor,
    private val contextManager: ContextManager,
    private val featureFlags: FeatureFlags,
    private val responseCache: ResponseCache,
    private val appScope: CoroutineScope
) : CloudChatEngine {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private val buildLock = Mutex()

    private var model: GenerativeModel? = null
    private var chat: com.google.firebase.ai.Chat? = null

    // Rolling record of the current turn's exchange for memory extraction.
    @Volatile private var lastUserText: String = ""

    private suspend fun ensureChat(): com.google.firebase.ai.Chat = buildLock.withLock {
        chat ?: run {
            val profile = if (featureFlags.memoryEnabled.value) memoryRepository.getUserProfile() else ""
            val systemPrompt = buildSystemPrompt(profile)

            // TODO: Requires a configured Firebase project (google-services.json) with the
            // Firebase AI Logic API enabled. See README "Firebase setup".
            val newModel = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                modelName = "gemini-2.0-flash",
                systemInstruction = content { text(systemPrompt) },
                tools = if (featureFlags.toolsEnabled.value) listOf(ToolDeclarations.tool) else emptyList()
            )
            model = newModel
            newModel.startChat().also { chat = it }
        }
    }

    override suspend fun reset() = buildLock.withLock {
        model = null
        chat = null
    }

    override fun send(text: String, images: List<Bitmap>): Flow<ChatEvent> = flow {
        lastUserText = text
        val session = ensureChat()

        val firstContent = content("user") {
            images.forEach { image(it) }
            if (text.isNotBlank()) text(text)
        }

        val toolsUsed = mutableListOf<String>()
        val assistantText = StringBuilder()
        var nextInput: Content = firstContent

        // The agentic loop: keep going until Gemini answers with text instead of tool calls.
        loop@ while (true) {
            val pendingCalls = mutableListOf<FunctionCallPart>()

            session.sendMessageStream(nextInput).collect { chunk ->
                chunk.text?.let { delta ->
                    if (delta.isNotEmpty()) {
                        assistantText.append(delta)
                        emit(ChatEvent.Token(delta))
                    }
                }
                pendingCalls += chunk.functionCalls
            }

            if (pendingCalls.isEmpty()) {
                emit(ChatEvent.Completed(toolsUsed.distinct()))
                break@loop
            }

            // Transparency: announce every tool BEFORE running it (all emissions on this coroutine).
            pendingCalls.forEach { call ->
                toolsUsed += call.name
                emit(ChatEvent.ToolStarted(call.name))
            }

            // Parallel tool calling: run all requested tools concurrently.
            val responseParts: List<Part> = coroutineScope {
                pendingCalls.map { call ->
                    async(Dispatchers.Default) {
                        val result = toolExecutor.execute(call.name, call.toJsonObject())
                        FunctionResponsePart(call.name, result.toKotlinxJson()) as Part
                    }
                }.awaitAll()
            }

            pendingCalls.forEach { emit(ChatEvent.ToolFinished(it.name)) }

            nextInput = Content(role = "function", parts = responseParts)
        }

        // Background: learn durable facts + keep the context window in check. Never blocks the UI.
        val userTurn = lastUserText
        val reply = assistantText.toString()
        if (reply.isNotBlank()) responseCache.put(userTurn, reply)
        appScope.launch {
            if (featureFlags.memoryEnabled.value && userTurn.isNotBlank()) {
                runCatching {
                    val facts = memoryExtractor.extract(userTurn, reply)
                    if (facts.isNotEmpty()) memoryRepository.storeFacts(facts)
                }
            }
            runCatching {
                val compacted = contextManager.compressIfNeeded(model, chat)
                if (compacted != null) buildLock.withLock { chat = compacted }
            }
        }
    }.flowOn(Dispatchers.IO)
        .let { upstream ->
            // Convert any thrown error into a user-safe event instead of crashing the collector.
            flow {
                try {
                    upstream.collect { emit(it) }
                } catch (e: Exception) {
                    emit(ChatEvent.Failed(e.message ?: "Something went wrong talking to Gemini."))
                }
            }
        }

    private fun buildSystemPrompt(profile: String): String = buildString {
        append("You are MindMate, a fast, reliable personal assistant on the user's Android phone. ")
        append("Be concise and helpful. Prefer doing over explaining. ")
        append("Use your tools when they genuinely help (live info, reminders, notes); otherwise just answer. ")
        append("When you use a tool, weave the result naturally into your reply.\n")
        if (profile.isNotBlank()) {
            append("\n")
            append(profile)
        }
    }

    // --- JSON bridging between org.json (tools) and kotlinx.serialization (Firebase AI) ---

    private fun FunctionCallPart.toJsonObject(): JSONObject {
        val normalised = JsonObject(args.mapValues { (_, v) -> v ?: JsonNull })
        return JSONObject(json.encodeToString(JsonObject.serializer(), normalised))
    }

    private fun JSONObject.toKotlinxJson(): JsonObject =
        json.parseToJsonElement(this.toString()) as JsonObject
}

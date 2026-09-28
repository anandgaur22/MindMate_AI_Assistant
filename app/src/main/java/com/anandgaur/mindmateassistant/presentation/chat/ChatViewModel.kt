package com.anandgaur.mindmateassistant.presentation.chat

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anandgaur.mindmateassistant.domain.model.AssistantMode
import com.anandgaur.mindmateassistant.domain.model.ChatEvent
import com.anandgaur.mindmateassistant.domain.model.ChatMessage
import com.anandgaur.mindmateassistant.domain.router.AssistantRouter
import com.anandgaur.mindmateassistant.presentation.util.toBitmap
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val input: String = "",
    val attachedImages: List<android.graphics.Bitmap> = emptyList(),
    val mode: AssistantMode = AssistantMode.OFFLINE,
    val isResponding: Boolean = false,
    /** Tool currently executing, surfaced as "[Checking: searchWeb...]" for transparency. */
    val activeTool: String? = null
) {
    val canSend: Boolean get() = !isResponding && (input.isNotBlank() || attachedImages.isNotEmpty())
}

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val router: AssistantRouter,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _ui = MutableStateFlow(ChatUiState())
    val ui: StateFlow<ChatUiState> = _ui.asStateFlow()

    init {
        viewModelScope.launch {
            router.observeMode(viewModelScope).collect { mode ->
                _ui.update { it.copy(mode = mode) }
            }
        }
    }

    fun onInputChange(text: String) = _ui.update { it.copy(input = text) }

    fun onImagesPicked(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val bitmaps = uris.take(MAX_IMAGES).mapNotNull { it.toBitmap(context) }
            _ui.update { state ->
                state.copy(attachedImages = (state.attachedImages + bitmaps).take(MAX_IMAGES))
            }
        }
    }

    fun onCameraBitmap(bitmap: android.graphics.Bitmap) = _ui.update { state ->
        state.copy(attachedImages = (state.attachedImages + bitmap).take(MAX_IMAGES))
    }

    fun onRemoveImage(index: Int) = _ui.update { state ->
        state.copy(attachedImages = state.attachedImages.filterIndexed { i, _ -> i != index })
    }

    fun onNewChat() {
        viewModelScope.launch { router.resetConversation() }
        _ui.update { ChatUiState(mode = it.mode) }
    }

    fun onSend() {
        val current = _ui.value
        if (!current.canSend) return

        val text = current.input.trim()
        val images = current.attachedImages
        val userMessage = ChatMessage.UserMessage(text = text, images = images)
        val assistantMessage = ChatMessage.AssistantMessage(isStreaming = true, mode = current.mode)
        val assistantId = assistantMessage.id

        // Add the user message immediately + an empty streaming assistant bubble to update in place.
        _ui.update {
            it.copy(
                messages = it.messages + userMessage + assistantMessage,
                input = "",
                attachedImages = emptyList(),
                isResponding = true
            )
        }

        viewModelScope.launch {
            val builder = StringBuilder()
            val toolsUsed = mutableListOf<String>()

            router.route(text, images).collect { event ->
                when (event) {
                    is ChatEvent.Token -> {
                        builder.append(event.delta)
                        updateAssistant(assistantId) { it.copy(text = builder.toString()) }
                    }
                    is ChatEvent.ToolStarted -> {
                        toolsUsed += event.toolName
                        _ui.update { it.copy(activeTool = event.toolName) }
                    }
                    is ChatEvent.ToolFinished -> _ui.update { it.copy(activeTool = null) }
                    is ChatEvent.Completed -> updateAssistant(assistantId) {
                        it.copy(
                            isStreaming = false,
                            toolsUsed = (toolsUsed + event.toolsUsed).distinct()
                        )
                    }
                    is ChatEvent.Failed -> updateAssistant(assistantId) {
                        it.copy(
                            isStreaming = false,
                            isError = true,
                            text = builder.toString().ifBlank { event.message }
                        )
                    }
                }
            }
            _ui.update { it.copy(isResponding = false, activeTool = null) }
        }
    }

    private inline fun updateAssistant(
        id: String,
        transform: (ChatMessage.AssistantMessage) -> ChatMessage.AssistantMessage
    ) = _ui.update { state ->
        state.copy(
            messages = state.messages.map { msg ->
                if (msg is ChatMessage.AssistantMessage && msg.id == id) transform(msg) else msg
            }
        )
    }

    private companion object {
        const val MAX_IMAGES = 4
    }
}

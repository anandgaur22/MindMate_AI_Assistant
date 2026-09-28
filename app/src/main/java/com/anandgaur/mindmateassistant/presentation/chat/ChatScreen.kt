package com.anandgaur.mindmateassistant.presentation.chat

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anandgaur.mindmateassistant.domain.model.ChatMessage
import com.anandgaur.mindmateassistant.presentation.components.GlassCard
import com.anandgaur.mindmateassistant.ui.theme.BrandGradient

@Composable
fun ChatScreen(
    modifier: Modifier = Modifier,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val state by viewModel.ui.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    LaunchedEffect(state.messages.size, state.messages.lastOrNull()) {
        if (state.messages.isNotEmpty()) listState.animateScrollToItem(state.messages.lastIndex)
    }

    Column(modifier = modifier.fillMaxSize()) {
        if (state.messages.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = viewModel::onNewChat) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(" New chat")
                }
            }
        }

        if (state.messages.isEmpty()) {
            EmptyState(Modifier.weight(1f))
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.messages, key = { it.id }) { message ->
                    when (message) {
                        is ChatMessage.UserMessage -> UserBubble(message)
                        is ChatMessage.AssistantMessage -> AssistantBubble(
                            message = message,
                            activeTool = if (message.isStreaming) state.activeTool else null
                        )
                    }
                }
            }
        }

        ChatInputBar(
            input = state.input,
            attachedImages = state.attachedImages,
            canSend = state.canSend,
            onInputChange = viewModel::onInputChange,
            onImagesPicked = viewModel::onImagesPicked,
            onRemoveImage = viewModel::onRemoveImage,
            onSend = viewModel::onSend,
            viewModel = viewModel
        )
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .size(96.dp)
                    .shadow(20.dp, RoundedCornerShape(50), spotColor = MaterialTheme.colorScheme.primary)
                    .clip(RoundedCornerShape(50))
                    .background(BrandGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(44.dp)
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                "Meet MindMate",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Your personal AI. Ask anything — I can search the web, set reminders, take notes, and remember you.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SuggestionChip("Summarize this")
                SuggestionChip("Remind me at 9am")
            }
        }
    }
}

@Composable
private fun SuggestionChip(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Bolt,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(15.dp)
            )
            Text(
                "  $text",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun UserBubble(message: ChatMessage.UserMessage) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Column(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .shadow(10.dp, RoundedCornerShape(22.dp, 6.dp, 22.dp, 22.dp), spotColor = MaterialTheme.colorScheme.primary)
                .clip(RoundedCornerShape(22.dp, 6.dp, 22.dp, 22.dp))
                .background(BrandGradient)
                .padding(14.dp)
        ) {
            if (message.images.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    message.images.forEach { bmp -> ThumbnailImage(bmp, 84.dp) }
                }
            }
            if (message.text.isNotBlank()) {
                Text(
                    message.text,
                    color = Color.White,
                    modifier = Modifier.padding(top = if (message.images.isNotEmpty()) 8.dp else 0.dp)
                )
            }
        }
    }
}

@Composable
private fun AssistantBubble(message: ChatMessage.AssistantMessage, activeTool: String?) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        GlassCard(
            modifier = Modifier.widthIn(max = 320.dp),
            shape = RoundedCornerShape(6.dp, 22.dp, 22.dp, 22.dp)
        ) {
            Column(Modifier.padding(14.dp)) {
                if (activeTool != null) ToolChip(text = "Checking: $activeTool…", live = true)

                val display = when {
                    message.text.isNotBlank() -> message.text
                    message.isStreaming -> ""
                    else -> ""
                }
                if (display.isNotEmpty()) {
                    Text(
                        display,
                        color = if (message.isError) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
                if (message.isStreaming) TypingDots()

                if (!message.isStreaming && message.toolsUsed.isNotEmpty()) {
                    Row(
                        Modifier.padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        message.toolsUsed.forEach { ToolChip(text = it, live = false) }
                    }
                }
            }
        }
    }
}

@Composable
private fun TypingDots() {
    val transition = rememberInfiniteTransition(label = "typing")
    Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(3) { i ->
            val a by transition.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(600, delayMillis = i * 150), RepeatMode.Reverse),
                label = "d$i"
            )
            Box(
                Modifier
                    .padding(end = 5.dp)
                    .size(7.dp)
                    .alpha(a)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}

@Composable
private fun ToolChip(text: String, live: Boolean) {
    Surface(
        color = if (live) MaterialTheme.colorScheme.tertiaryContainer
        else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
        shape = RoundedCornerShape(50)
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Bolt,
                contentDescription = null,
                tint = if (live) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp)
            )
            Text(
                "  $text",
                style = MaterialTheme.typography.labelSmall,
                color = if (live) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun ThumbnailImage(bitmap: Bitmap, size: Dp) {
    Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = "Attached image",
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(size).clip(RoundedCornerShape(12.dp))
    )
}

@Composable
private fun ChatInputBar(
    input: String,
    attachedImages: List<Bitmap>,
    canSend: Boolean,
    onInputChange: (String) -> Unit,
    onImagesPicked: (List<android.net.Uri>) -> Unit,
    onRemoveImage: (Int) -> Unit,
    onSend: () -> Unit,
    viewModel: ChatViewModel
) {
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4)
    ) { uris -> onImagesPicked(uris) }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap -> if (bitmap != null) viewModel.onCameraBitmap(bitmap) }

    Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
        if (attachedImages.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 8.dp, start = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                attachedImages.forEachIndexed { index, bmp ->
                    Box {
                        ThumbnailImage(bmp, 60.dp)
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(2.dp)
                                .size(20.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable { onRemoveImage(index) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Close, "Remove", modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
            shadowElevation = 8.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                Modifier.padding(start = 4.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) {
                    Icon(
                        Icons.Filled.PhotoLibrary,
                        contentDescription = "Attach images",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = { cameraLauncher.launch(null) }) {
                    Icon(
                        Icons.Filled.PhotoCamera,
                        contentDescription = "Take photo",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                TextField(
                    value = input,
                    onValueChange = onInputChange,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Message MindMate") },
                    maxLines = 5,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    )
                )
                Spacer(Modifier.size(4.dp))
                // Gradient send button
                Box(
                    Modifier
                        .size(46.dp)
                        .shadow(if (canSend) 8.dp else 0.dp, RoundedCornerShape(50), spotColor = MaterialTheme.colorScheme.primary)
                        .clip(RoundedCornerShape(50))
                        .then(
                            if (canSend) Modifier.background(BrandGradient)
                            else Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                        )
                        .clickable(enabled = canSend) { onSend() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = if (canSend) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

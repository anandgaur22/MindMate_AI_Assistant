package com.anandgaur.mindmateassistant.data.ai

import android.content.Context
import android.graphics.Bitmap
import com.anandgaur.mindmateassistant.domain.engine.OnDeviceChatEngine
import com.anandgaur.mindmateassistant.domain.model.ChatEvent
import com.google.mlkit.genai.imagedescription.ImageDescriberOptions
import com.google.mlkit.genai.imagedescription.ImageDescription
import com.google.mlkit.genai.imagedescription.ImageDescriptionRequest
import com.google.mlkit.genai.proofreading.Proofreading
import com.google.mlkit.genai.proofreading.ProofreaderOptions
import com.google.mlkit.genai.proofreading.ProofreadingRequest
import com.google.mlkit.genai.summarization.Summarization
import com.google.mlkit.genai.summarization.SummarizationRequest
import com.google.mlkit.genai.summarization.SummarizerOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.guava.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * PILLAR 4 — the on-device brain (Gemini Nano via ML Kit GenAI), used when offline on a capable
 * device. It has no tools and no live knowledge. It routes to the capability that matches the
 * user's intent and, for anything else, gives an honest "I'm offline" message.
 *
 * NOTE: ML Kit GenAI APIs are beta; exact request/result class shapes may shift between versions.
 */
@Singleton
class GeminiNanoSession @Inject constructor(
    @ApplicationContext private val context: Context
) : OnDeviceChatEngine {

    override fun send(text: String, images: List<Bitmap>): Flow<ChatEvent> = flow {
        val output: String = when {
            images.isNotEmpty() -> describeImage(images.first())
            isSummarizeIntent(text) -> summarize(stripCommand(text))
            isProofreadIntent(text) -> proofread(stripCommand(text))
            else -> HONEST_FALLBACK
        }
        emitStreamed(output)
        emit(ChatEvent.Completed())
    }.flowOn(Dispatchers.IO)

    private suspend fun summarize(input: String): String = runCatching {
        val options = SummarizerOptions.builder(context)
            .setInputType(SummarizerOptions.InputType.ARTICLE)
            .setOutputType(SummarizerOptions.OutputType.ONE_BULLET)
            .setLanguage(SummarizerOptions.Language.ENGLISH)
            .build()
        val summarizer = Summarization.getClient(options)
        val request = SummarizationRequest.builder(input).build()
        summarizer.runInference(request).await().summary
    }.getOrElse { "I couldn't summarise that on-device. $HONEST_FALLBACK" }

    private suspend fun proofread(input: String): String = runCatching {
        val options = ProofreaderOptions.builder(context)
            .setInputType(ProofreaderOptions.InputType.KEYBOARD)
            .setLanguage(ProofreaderOptions.Language.ENGLISH)
            .build()
        val proofreader = Proofreading.getClient(options)
        val request = ProofreadingRequest.builder(input).build()
        proofreader.runInference(request).await().results.firstOrNull()?.text
            ?: "No suggestions — that looks fine."
    }.getOrElse { "I couldn't proofread that on-device. $HONEST_FALLBACK" }

    private suspend fun describeImage(bitmap: Bitmap): String = runCatching {
        val options = ImageDescriberOptions.builder(context).build()
        val describer = ImageDescription.getClient(options)
        val request = ImageDescriptionRequest.builder(bitmap).build()
        "Here's what I can see in the image (offline): " + describer.runInference(request).await().description
    }.getOrElse { "I couldn't describe that image on-device. $HONEST_FALLBACK" }

    /** Emit the result word-by-word so the on-device path also feels alive. */
    private suspend fun kotlinx.coroutines.flow.FlowCollector<ChatEvent>.emitStreamed(text: String) {
        val words = text.split(" ")
        words.forEachIndexed { i, w ->
            emit(ChatEvent.Token(if (i == 0) w else " $w"))
            delay(12)
        }
    }

    private fun isSummarizeIntent(t: String) =
        listOf("summarize", "summarise", "summary", "tldr", "tl;dr", "shorten").any { t.lowercase().contains(it) }

    private fun isProofreadIntent(t: String) =
        listOf("proofread", "grammar", "spell", "rewrite this", "fix this text").any { t.lowercase().contains(it) }

    private fun stripCommand(t: String): String =
        t.substringAfter(":", t).trim().ifBlank { t }

    private companion object {
        const val HONEST_FALLBACK =
            "I'm currently offline. I can help with summarising or proofreading text, or describing " +
                "an image. For other questions, please reconnect to the internet."
    }
}

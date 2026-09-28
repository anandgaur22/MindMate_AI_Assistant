package com.anandgaur.mindmateassistant.data.ai

import android.content.Context
import com.anandgaur.mindmateassistant.domain.engine.OnDeviceAvailability
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.summarization.Summarization
import com.google.mlkit.genai.summarization.SummarizerOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Checks whether this device can run Gemini Nano (ML Kit GenAI / AICore). Uses the summarization
 * feature's status as the capability probe. The result is cached so the router can read it
 * synchronously on the hot path.
 *
 * NOTE: ML Kit GenAI is in beta and only ships on a subset of devices (those with AICore). If the
 * dependency's classes are absent at runtime on unsupported hardware, we degrade to "not available"
 * rather than crashing.
 */
@Singleton
class GeminiNanoAvailabilityChecker @Inject constructor(
    @ApplicationContext private val context: Context
) : OnDeviceAvailability {

    private val cached = AtomicBoolean(false)

    override fun isAvailableNow(): Boolean = cached.get()

    override suspend fun refresh(): Boolean = withContext(Dispatchers.IO) {
        val available = runCatching {
            val options = SummarizerOptions.builder(context)
                .setInputType(SummarizerOptions.InputType.ARTICLE)
                .setOutputType(SummarizerOptions.OutputType.ONE_BULLET)
                .setLanguage(SummarizerOptions.Language.ENGLISH)
                .build()
            val summarizer = Summarization.getClient(options)
            val status = summarizer.checkFeatureStatus().await()
            // If the feature is downloadable, kick off a background download for later offline use.
            if (status == FeatureStatus.DOWNLOADABLE) {
                runCatching { summarizer.downloadFeature(NoopDownloadCallback) }
            }
            status == FeatureStatus.AVAILABLE
        }.getOrDefault(false)
        cached.set(available)
        available
    }
}

/** ML Kit requires a DownloadCallback; we only need best-effort prefetch, so this is a no-op. */
private object NoopDownloadCallback : com.google.mlkit.genai.common.DownloadCallback {
    override fun onDownloadStarted(bytesToDownload: Long) {}
    override fun onDownloadProgress(totalBytesDownloaded: Long) {}
    override fun onDownloadCompleted() {}
    override fun onDownloadFailed(e: com.google.mlkit.genai.common.GenAiException) {}
}

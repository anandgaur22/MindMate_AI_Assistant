package com.anandgaur.mindmateassistant.data.memory

import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt

/**
 * Produces a vector embedding for a piece of text and compares vectors by cosine similarity.
 * Used by [com.anandgaur.mindmateassistant.data.repository.MemoryRepositoryImpl] to skip near-
 * duplicate facts (cosine > 0.9).
 */
interface EmbeddingService {
    fun embed(text: String): FloatArray
    fun cosineSimilarity(a: FloatArray, b: FloatArray): Float
}

/**
 * A dependency-free, fully on-device embedding: a length-normalised hashed bag-of-words vector.
 * It is deterministic and works offline, which is enough for "is this basically the same fact?"
 * de-duplication.
 *
 * TODO: For higher-quality semantic matching, swap this for a real embedding model — e.g. the
 * Gemini text-embedding endpoint via Firebase AI Logic, or an on-device MediaPipe/TFLite embedder.
 * Only this class changes; the interface and callers stay identical.
 */
@Singleton
class LocalEmbeddingService @Inject constructor() : EmbeddingService {

    override fun embed(text: String): FloatArray {
        val vec = FloatArray(DIMENSIONS)
        val tokens = text.lowercase()
            .split(Regex("[^\\p{L}\\p{Nd}]+"))
            .filter { it.length > 1 }
        for (token in tokens) {
            val idx = (token.hashCode().toLong() and 0x7fffffff).toInt() % DIMENSIONS
            vec[idx] += 1f
        }
        // L2 normalise so cosine == dot product.
        val norm = sqrt(vec.fold(0f) { acc, v -> acc + v * v })
        if (norm > 0f) for (i in vec.indices) vec[i] /= norm
        return vec
    }

    override fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
        if (a.size != b.size) return 0f
        var dot = 0f
        for (i in a.indices) dot += a[i] * b[i]
        return dot // both are unit vectors
    }

    private companion object {
        const val DIMENSIONS = 256
    }
}

package com.anandgaur.mindmateassistant.data.ai

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * A tiny persisted cache of past online answers, keyed by a normalised question. Powers the
 * lowest-tier offline experience: if the user asks something they asked before while online, we can
 * still answer instead of just erroring (Pillar 4).
 */
@Singleton
class ResponseCache @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("mindmate_cache", Context.MODE_PRIVATE)

    fun put(question: String, answer: String) {
        val key = normalise(question)
        if (key.isBlank() || answer.isBlank()) return
        prefs.edit().putString(KEY_PREFIX + key.hashCode(), JSONObject().put("q", question).put("a", answer).toString())
            .apply()
    }

    fun get(question: String): String? {
        val key = normalise(question)
        if (key.isBlank()) return null
        return prefs.getString(KEY_PREFIX + key.hashCode(), null)
            ?.let { runCatching { JSONObject(it).optString("a") }.getOrNull() }
            ?.takeIf { it.isNotBlank() }
    }

    private fun normalise(text: String): String =
        text.lowercase().replace(Regex("[^a-z0-9 ]"), " ").replace(Regex("\\s+"), " ").trim()

    private companion object {
        const val KEY_PREFIX = "q_"
    }
}

package com.anandgaur.mindmateassistant.data.tool

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton

data class WebResult(val title: String, val snippet: String, val url: String)

interface WebSearchService {
    /** Returns the top few results for [query], or an empty list if search is not configured. */
    suspend fun search(query: String, limit: Int = 3): List<WebResult>
    fun isConfigured(): Boolean
}

/**
 * Web search backed by a JSON HTTP endpoint.
 *
 * TODO — REQUIRED TO ENABLE LIVE SEARCH:
 *   1. Pick a search provider (Tavily, Brave Search API, SerpApi, Google Programmable Search, ...).
 *   2. Put its key in local.properties as WEB_SEARCH_API_KEY=... and expose it via BuildConfig
 *      (see app/build.gradle.kts) OR paste it into [apiKey] below for a quick local test.
 *   3. Adjust [endpointFor] and [parse] to match your provider's request/response shape.
 *
 * The example below is written against Tavily's simple JSON API. Until a key is present,
 * [isConfigured] returns false and the assistant honestly tells the user search is unavailable
 * instead of hallucinating results.
 */
@Singleton
class HttpWebSearchService @Inject constructor() : WebSearchService {

    // TODO: inject from BuildConfig.WEB_SEARCH_API_KEY instead of hardcoding.
    private val apiKey: String = ""

    override fun isConfigured(): Boolean = apiKey.isNotBlank()

    override suspend fun search(query: String, limit: Int): List<WebResult> {
        if (!isConfigured()) return emptyList()
        return withContext(Dispatchers.IO) {
            runCatching {
                val connection = (URL(endpointFor(query, limit)).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 8_000
                    readTimeout = 8_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                }
                val body = JSONObject()
                    .put("api_key", apiKey)
                    .put("query", query)
                    .put("max_results", limit)
                    .toString()
                connection.outputStream.use { it.write(body.toByteArray()) }

                val response = connection.inputStream.bufferedReader().use { it.readText() }
                parse(response, limit)
            }.getOrDefault(emptyList())
        }
    }

    private fun endpointFor(query: String, limit: Int): String {
        // Tavily uses a single POST endpoint; query is sent in the body. Encoding kept for providers
        // that take query params instead.
        URLEncoder.encode(query, "UTF-8")
        return "https://api.tavily.com/search"
    }

    private fun parse(json: String, limit: Int): List<WebResult> {
        val results = JSONObject(json).optJSONArray("results") ?: return emptyList()
        return (0 until minOf(limit, results.length())).map { i ->
            val obj = results.getJSONObject(i)
            WebResult(
                title = obj.optString("title", "(untitled)"),
                snippet = obj.optString("content", obj.optString("snippet", "")),
                url = obj.optString("url", "")
            )
        }
    }
}

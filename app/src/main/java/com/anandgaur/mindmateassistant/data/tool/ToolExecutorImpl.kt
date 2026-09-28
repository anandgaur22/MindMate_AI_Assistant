package com.anandgaur.mindmateassistant.data.tool

import com.anandgaur.mindmateassistant.data.reminder.AlarmScheduler
import com.anandgaur.mindmateassistant.data.reminder.NaturalTimeParser
import com.anandgaur.mindmateassistant.domain.repository.NotesRepository
import com.anandgaur.mindmateassistant.domain.tool.ToolExecutor
import com.anandgaur.mindmateassistant.domain.tool.ToolName
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Executes the tool Gemini requested and returns a JSON payload that is fed back to the model as a
 * FunctionResponsePart. Every branch returns a well-formed object (including on error) so the
 * agentic loop can always continue.
 */
@Singleton
class ToolExecutorImpl @Inject constructor(
    private val webSearch: WebSearchService,
    private val alarmScheduler: AlarmScheduler,
    private val timeParser: NaturalTimeParser,
    private val notesRepository: NotesRepository
) : ToolExecutor {

    override suspend fun execute(name: String, args: JSONObject): JSONObject {
        return try {
            when (ToolName.fromId(name)) {
                ToolName.SEARCH_WEB -> searchWeb(args)
                ToolName.SET_REMINDER -> setReminder(args)
                ToolName.SAVE_NOTE -> saveNote(args)
                ToolName.READ_NOTES -> readNotes(args)
                null -> error(name, "Unknown tool")
            }
        } catch (e: Exception) {
            error(name, e.message ?: "Tool execution failed")
        }
    }

    private suspend fun searchWeb(args: JSONObject): JSONObject {
        val query = args.optString("query")
        if (query.isBlank()) return error("searchWeb", "Missing 'query'")
        if (!webSearch.isConfigured()) {
            return JSONObject()
                .put("status", "unavailable")
                .put("message", "Web search is not configured on this build. Tell the user you " +
                    "can't look that up online right now and answer from what you already know.")
        }
        val results = webSearch.search(query, limit = 3)
        val array = JSONArray()
        results.forEach { r ->
            array.put(
                JSONObject()
                    .put("title", r.title)
                    .put("snippet", r.snippet)
                    .put("url", r.url)
            )
        }
        return JSONObject()
            .put("status", "ok")
            .put("query", query)
            .put("results", array)
    }

    private fun setReminder(args: JSONObject): JSONObject {
        val title = args.optString("title").ifBlank { "Reminder" }
        val timeDescription = args.optString("timeDescription")
        if (timeDescription.isBlank()) return error("setReminder", "Missing 'timeDescription'")

        val parsed = timeParser.parse(timeDescription)
        val scheduled = alarmScheduler.schedule(title, parsed.triggerAtMillis)
        return JSONObject()
            .put("status", if (scheduled) "ok" else "failed")
            .put("title", title)
            .put("scheduledFor", parsed.humanReadable)
    }

    private suspend fun saveNote(args: JSONObject): JSONObject {
        val content = args.optString("content")
        if (content.isBlank()) return error("saveNote", "Missing 'content'")
        val title = args.optString("title").ifBlank { content.take(40) }
        val id = notesRepository.addNote(title, content)
        return JSONObject()
            .put("status", "ok")
            .put("noteId", id)
            .put("title", title)
    }

    private suspend fun readNotes(args: JSONObject): JSONObject {
        val query = args.optString("query")
        val notes = notesRepository.search(query)
        val array = JSONArray()
        notes.take(10).forEach { note ->
            array.put(
                JSONObject()
                    .put("title", note.title)
                    .put("content", note.content)
            )
        }
        return JSONObject()
            .put("status", "ok")
            .put("count", notes.size)
            .put("notes", array)
    }

    private fun error(tool: String, message: String) =
        JSONObject().put("status", "error").put("tool", tool).put("message", message)
}

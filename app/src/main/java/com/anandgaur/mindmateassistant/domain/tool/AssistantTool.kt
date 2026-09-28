package com.anandgaur.mindmateassistant.domain.tool

import org.json.JSONObject

/** The four agentic tools MindMate can call. Kept as an enum for exhaustive, typo-proof routing. */
enum class ToolName(val id: String) {
    SEARCH_WEB("searchWeb"),
    SET_REMINDER("setReminder"),
    SAVE_NOTE("saveNote"),
    READ_NOTES("readNotes");

    companion object {
        fun fromId(id: String): ToolName? = entries.firstOrNull { it.id == id }
    }
}

/**
 * Executes a single tool call requested by Gemini and returns a JSON payload to feed back as a
 * FunctionResponsePart. Lives behind an interface so the agentic loop (data layer) stays testable.
 */
interface ToolExecutor {
    suspend fun execute(name: String, args: JSONObject): JSONObject
}

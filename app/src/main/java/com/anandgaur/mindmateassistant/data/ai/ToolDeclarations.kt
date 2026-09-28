package com.anandgaur.mindmateassistant.data.ai

import com.google.firebase.ai.type.FunctionDeclaration
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.Tool

/**
 * The four tools exposed to Gemini, with descriptions written to make the model choose them
 * correctly — including explicit "when NOT to use" guidance to avoid needless tool calls.
 *
 * NOTE: These use the Firebase AI Logic SDK types (com.google.firebase.ai.type.*). If your SDK
 * version differs, the FunctionDeclaration / Schema factory shapes may need minor tweaks.
 */
object ToolDeclarations {

    private val searchWeb = FunctionDeclaration(
        name = "searchWeb",
        description = "Search the live web for current, changing, or verifiable information: news, " +
            "prices, weather, sports scores, recent events, or facts you are unsure about. " +
            "Do NOT use for general knowledge you already know, for opinions, for creative writing, " +
            "or for anything about the user's own saved notes (use readNotes for that).",
        parameters = mapOf(
            "query" to Schema.string("The search query, phrased as you would type it into a search engine.")
        )
    )

    private val setReminder = FunctionDeclaration(
        name = "setReminder",
        description = "Create a time-based reminder/alarm for the user. Use whenever the user asks " +
            "to be reminded of something at a time, or to set an alarm. Do NOT use to save " +
            "information for later recall without a time (use saveNote), and do NOT use for " +
            "questions about existing reminders.",
        parameters = mapOf(
            "title" to Schema.string("What to remind the user about, e.g. 'Call the dentist'."),
            "timeDescription" to Schema.string(
                "When to fire, in natural language, e.g. 'tomorrow at 9am', 'in 30 minutes', " +
                    "'next monday at 8pm'."
            )
        )
    )

    private val saveNote = FunctionDeclaration(
        name = "saveNote",
        description = "Save a note to the user's local notes for later recall. Use when the user " +
            "says to remember, note, jot down, or save some information that is NOT time-based. " +
            "Do NOT use for reminders with a time (use setReminder), and do NOT use to store " +
            "durable facts about who the user is — that memory is handled automatically.",
        parameters = mapOf(
            "content" to Schema.string("The note body to save."),
            "title" to Schema.string("A short title for the note.")
        ),
        optionalParameters = listOf("title")
    )

    private val readNotes = FunctionDeclaration(
        name = "readNotes",
        description = "Search and read back the user's saved notes. Use when the user asks what " +
            "they noted, saved, or asked you to remember, or to find a specific note. Do NOT use " +
            "for live web information (use searchWeb) or general knowledge.",
        parameters = mapOf(
            "query" to Schema.string(
                "Keywords to search notes for. Pass an empty string to list all recent notes."
            )
        ),
        optionalParameters = listOf("query")
    )

    /** All declarations, wrapped as a single Tool to hand to the generative model. */
    val tool: Tool = Tool.functionDeclarations(
        listOf(searchWeb, setReminder, saveNote, readNotes)
    )
}

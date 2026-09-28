package com.anandgaur.mindmateassistant.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/** The four top-level destinations shown in the bottom navigation bar. */
enum class Destination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    CHAT("chat", "Chat", Icons.AutoMirrored.Filled.Chat),
    MEMORY("memory", "Memory", Icons.Filled.Psychology),
    NOTES("notes", "Notes", Icons.AutoMirrored.Filled.Notes),
    SETTINGS("settings", "Settings", Icons.Filled.Settings);

    companion object {
        val start = CHAT
    }
}

package com.anandgaur.mindmateassistant.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.anandgaur.mindmateassistant.presentation.MainViewModel
import com.anandgaur.mindmateassistant.presentation.chat.ChatScreen
import com.anandgaur.mindmateassistant.presentation.components.MindMateBackground
import com.anandgaur.mindmateassistant.presentation.components.ModeIndicator
import com.anandgaur.mindmateassistant.presentation.memory.MemoryScreen
import com.anandgaur.mindmateassistant.presentation.notes.NotesScreen
import com.anandgaur.mindmateassistant.presentation.settings.SettingsScreen
import com.anandgaur.mindmateassistant.ui.theme.BrandGradient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MindMateApp(mainViewModel: MainViewModel = hiltViewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val mode by mainViewModel.mode.collectAsStateWithLifecycle()

    val current = Destination.entries.firstOrNull { it.route == currentRoute } ?: Destination.start

    MindMateBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    title = {
                        if (current == Destination.CHAT) {
                            // Gradient wordmark for the brand feel.
                            Text(
                                "MindMate AI",
                                style = MaterialTheme.typography.headlineMedium.copy(brush = BrandGradient)
                            )
                        } else {
                            Text(
                                current.label,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    },
                    actions = {
                        ModeIndicator(mode = mode, modifier = Modifier.padding(end = 14.dp))
                    }
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
                    tonalElevation = 0.dp
                ) {
                    Destination.entries.forEach { destination ->
                        val selected = backStackEntry?.destination?.hierarchy
                            ?.any { it.route == destination.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(destination.icon, contentDescription = destination.label) },
                            label = { Text(destination.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = Destination.start.route,
                modifier = Modifier.padding(padding)
            ) {
                composable(Destination.CHAT.route) { ChatScreen() }
                composable(Destination.MEMORY.route) { MemoryScreen() }
                composable(Destination.NOTES.route) { NotesScreen() }
                composable(Destination.SETTINGS.route) { SettingsScreen() }
            }
        }
    }
}

package com.example.ui.notes

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.notes.components.CloudSyncSettingsDialog
import com.example.ui.notes.components.ThemeSelectorDialog
import com.example.ui.theme.NoteAppTheme

@Composable
fun NotesApp(viewModel: NotesViewModel) {
    val navController = rememberNavController()

    // Observe global theme
    val currentTheme by viewModel.currentTheme.collectAsStateWithLifecycle()

    // Dialog overlays
    var isThemeSelectorOpen by remember { mutableStateOf(false) }
    var isSyncSettingsOpen by remember { mutableStateOf(false) }

    // Observe DB lists
    val folders by viewModel.foldersFlow.collectAsStateWithLifecycle()
    val notes by viewModel.notesDisplayFlow.collectAsStateWithLifecycle()

    NoteAppTheme(theme = currentTheme) {
        NavHost(
            navController = navController,
            startDestination = "folders"
        ) {
            // Screen 1: Folders Directory Dashboard
            composable("folders") {
                FolderListScreen(
                    viewModel = viewModel,
                    folders = folders,
                    notes = notes,
                    onFolderClick = { id, name ->
                        viewModel.selectFolder(id)
                        navController.navigate("notes/$id/$name")
                    },
                    onNavigateToEditor = { noteId ->
                        navController.navigate("editor/$noteId/Quick Notes")
                    },
                    onShowThemeSelector = { isThemeSelectorOpen = true },
                    onShowSyncSettings = { isSyncSettingsOpen = true }
                )
            }

            // Screen 2: Folder Note Listing
            composable(
                route = "notes/{folderId}/{folderName}",
                arguments = listOf(
                    navArgument("folderId") { type = NavType.StringType },
                    navArgument("folderName") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val folderId = backStackEntry.arguments?.getString("folderId") ?: "all_notes"
                val folderName = backStackEntry.arguments?.getString("folderName") ?: "Notes"

                NoteListScreen(
                    viewModel = viewModel,
                    folderId = folderId,
                    folderName = folderName,
                    notes = notes,
                    folders = folders,
                    onBackClick = {
                        viewModel.selectFolder("all_notes")
                        navController.popBackStack()
                    },
                    onNoteClick = { noteId ->
                        val note = notes.find { it.id == noteId }
                        if (note != null) {
                            viewModel.startEditingNote(note)
                            navController.navigate("editor/$noteId/$folderName")
                        }
                    },
                    onNavigateToEditor = { noteId ->
                        navController.navigate("editor/$noteId/$folderName")
                    }
                )
            }

            // Screen 3: Borderless Note Editor Canvas
            composable(
                route = "editor/{noteId}/{folderName}",
                arguments = listOf(
                    navArgument("noteId") { type = NavType.StringType },
                    navArgument("folderName") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val noteId = backStackEntry.arguments?.getString("noteId") ?: ""
                val folderName = backStackEntry.arguments?.getString("folderName") ?: "Notes"

                NoteEditorScreen(
                    viewModel = viewModel,
                    noteId = noteId,
                    folderName = folderName,
                    onBackClick = {
                        viewModel.stopEditingNote()
                        navController.popBackStack()
                    }
                )
            }
        }

        // Render Personalization Modals
        if (isThemeSelectorOpen) {
            ThemeSelectorDialog(
                currentTheme = currentTheme,
                onThemeSelect = { selectedTheme ->
                    viewModel.setTheme(selectedTheme)
                },
                onDismiss = { isThemeSelectorOpen = false }
            )
        }

        if (isSyncSettingsOpen) {
            CloudSyncSettingsDialog(
                viewModel = viewModel,
                onDismiss = {
                    viewModel.clearSyncStatus()
                    isSyncSettingsOpen = false
                }
            )
        }
    }
}

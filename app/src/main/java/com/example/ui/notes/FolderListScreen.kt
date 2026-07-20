package com.example.ui.notes

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FolderEntity
import com.example.data.local.NoteEntity
import com.example.ui.theme.NoteAppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolderListScreen(
    viewModel: NotesViewModel,
    folders: List<FolderEntity>,
    notes: List<NoteEntity>,
    onFolderClick: (String, String) -> Unit,
    onNavigateToEditor: (String) -> Unit,
    onShowThemeSelector: () -> Unit,
    onShowSyncSettings: () -> Unit
) {
    var isSearchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var isNewFolderDialogOpen by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }

    val currentTheme by viewModel.currentTheme.collectAsState()
    val isProfessionalPolish = currentTheme == NoteAppTheme.PROFESSIONAL_POLISH

    // Count notes
    val allNotesCount = notes.size
    val quickNotesFolder = folders.find { it.iconName == "bolt" }
    val quickNotesCount = if (quickNotesFolder != null) notes.count { it.folderId == quickNotesFolder.id } else 0

    Scaffold(
        topBar = {
            LargeTopAppBar(
                navigationIcon = {
                    if (isProfessionalPolish) {
                        Box(
                            modifier = Modifier
                                .padding(start = 16.dp)
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFCCE8E7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "JD",
                                color = Color(0xFF002020),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                },
                title = {
                    Text(
                        text = "Folders",
                        style = MaterialTheme.typography.displayLarge,
                        modifier = Modifier.padding(start = if (isProfessionalPolish) 4.dp else 8.dp)
                    )
                },
                actions = {
                    TextButton(
                        onClick = { isNewFolderDialogOpen = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("new_folder_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Add, contentDescription = "Add Folder", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Folder", fontWeight = FontWeight.SemiBold)
                        }
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            BottomAppBar(
                containerColor = if (isProfessionalPolish) Color(0xFFF2F4F4) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                contentPadding = PaddingValues(horizontal = 16.dp),
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Personalization (Theme Select)
                    IconButton(
                        onClick = onShowThemeSelector,
                        modifier = Modifier.testTag("theme_selector_button")
                    ) {
                        Icon(
                            Icons.Outlined.Palette,
                            contentDescription = "Themes",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    // Center: Sync Status with indicator
                    val syncState by viewModel.syncState.collectAsState()
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onShowSyncSettings() }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("sync_settings_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when (syncState) {
                                is SyncStatus.Syncing -> Icons.Default.Sync
                                is SyncStatus.Success -> Icons.Default.CloudQueue
                                is SyncStatus.Error -> Icons.Default.CloudOff
                                else -> Icons.Default.CloudQueue
                            },
                            contentDescription = "Cloud Status",
                            tint = when (syncState) {
                                is SyncStatus.Syncing -> MaterialTheme.colorScheme.primary
                                is SyncStatus.Success -> Color(0xFF4CAF50)
                                is SyncStatus.Error -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.secondary
                            },
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when (syncState) {
                                is SyncStatus.Syncing -> "Syncing..."
                                is SyncStatus.Success -> "Cloud Synced"
                                is SyncStatus.Error -> "Sync Error"
                                else -> "Local Offline"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                        )
                    }

                    // Right: New Note Pencil Icon (iOS Note yellow accent color)
                    IconButton(
                        onClick = {
                            val newNote = viewModel.createNote("all_notes")
                            onNavigateToEditor(newNote.id)
                        },
                        modifier = Modifier.testTag("new_note_button")
                    ) {
                        Icon(
                            Icons.Outlined.EditNote,
                            contentDescription = "New Note",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Search Bar Component
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        viewModel.setSearchQuery(it)
                    },
                    placeholder = { Text("Search Folders & Notes", color = if (isProfessionalPolish) Color(0xFF3F4948) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = if (isProfessionalPolish) Color(0xFF3F4948) else MaterialTheme.colorScheme.primary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = {
                                searchQuery = ""
                                viewModel.setSearchQuery("")
                            }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .testTag("search_field"),
                    shape = if (isProfessionalPolish) RoundedCornerShape(24.dp) else RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (isProfessionalPolish) Color.Transparent else MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = if (isProfessionalPolish) Color.Transparent else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                        focusedContainerColor = if (isProfessionalPolish) Color(0xFFE0E3E3) else MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = if (isProfessionalPolish) Color(0xFFE0E3E3) else MaterialTheme.colorScheme.surface,
                        focusedTextColor = if (isProfessionalPolish) Color(0xFF191C1C) else MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = if (isProfessionalPolish) Color(0xFF191C1C) else MaterialTheme.colorScheme.onBackground
                    )
                )
            }

            // Group 1: iCloud / Main Accounts Section
            item {
                Text(
                    text = "ICLOUD / LOCAL STORAGE",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isProfessionalPolish) Color(0xFF3F4948) else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(start = 8.dp, bottom = 6.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = if (isProfessionalPolish) RoundedCornerShape(28.dp) else RoundedCornerShape(16.dp),
                    border = if (isProfessionalPolish) BorderStroke(1.dp, Color(0xFFE0E3E3)) else null,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isProfessionalPolish) 0.dp else 2.dp)
                ) {
                    Column {
                        // Folder Row 1: All iCloud Notes
                        FolderRow(
                            title = "All Notes",
                            icon = Icons.Outlined.Folder,
                            count = allNotesCount,
                            onClick = { onFolderClick("all_notes", "All Notes") }
                        )

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        // Folder Row 2: Quick Notes
                        FolderRow(
                            title = "Quick Notes",
                            icon = Icons.Outlined.Bolt,
                            count = quickNotesCount,
                            onClick = {
                                if (quickNotesFolder != null) {
                                    onFolderClick(quickNotesFolder.id, "Quick Notes")
                                } else {
                                    onFolderClick("all_notes", "Quick Notes")
                                }
                            }
                        )
                    }
                }
            }

            // Group 2: Custom Folders Section
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FOLDERS",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isProfessionalPolish) Color(0xFF3F4948) else MaterialTheme.colorScheme.secondary
                    )
                }

                if (folders.filter { it.iconName != "bolt" }.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = if (isProfessionalPolish) RoundedCornerShape(28.dp) else RoundedCornerShape(16.dp),
                        border = if (isProfessionalPolish) BorderStroke(1.dp, Color(0xFFE0E3E3)) else null,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No Custom Folders. Tap 'New Folder' to add one.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                            )
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = if (isProfessionalPolish) RoundedCornerShape(28.dp) else RoundedCornerShape(16.dp),
                        border = if (isProfessionalPolish) BorderStroke(1.dp, Color(0xFFE0E3E3)) else null,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isProfessionalPolish) 0.dp else 2.dp)
                    ) {
                        Column {
                            val customFolders = folders.filter { it.iconName != "bolt" }
                            customFolders.forEachIndexed { index, folder ->
                                val folderNoteCount = notes.count { it.folderId == folder.id }
                                FolderRow(
                                    title = folder.name,
                                    icon = when (folder.iconName) {
                                        "work" -> Icons.Outlined.WorkOutline
                                        "person" -> Icons.Outlined.PersonOutline
                                        "bolt" -> Icons.Outlined.Bolt
                                        "star" -> Icons.Outlined.StarOutline
                                        else -> Icons.Outlined.Folder
                                    },
                                    count = folderNoteCount,
                                    canDelete = true,
                                    onDelete = { viewModel.deleteFolder(folder) },
                                    onClick = { onFolderClick(folder.id, folder.name) }
                                )

                                if (index < customFolders.size - 1) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // New Folder Dialog
    if (isNewFolderDialogOpen) {
        AlertDialog(
            onDismissRequest = {
                isNewFolderDialogOpen = false
                newFolderName = ""
            },
            title = { Text("New Folder", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Enter a name for this folder.", style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = newFolderName,
                        onValueChange = { newFolderName = it },
                        placeholder = { Text("Folder Name") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_folder_name_field"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newFolderName.isNotBlank()) {
                            viewModel.createFolder(newFolderName.trim(), "folder")
                            isNewFolderDialogOpen = false
                            newFolderName = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("confirm_create_folder")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        isNewFolderDialogOpen = false
                        newFolderName = ""
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun FolderRow(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Int,
    canDelete: Boolean = false,
    onDelete: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.SemiBold
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )

            if (canDelete && onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(24.dp)
                        .testTag("delete_folder_row")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

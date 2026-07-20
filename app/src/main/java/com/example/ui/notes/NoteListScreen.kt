package com.example.ui.notes

import android.text.format.DateUtils
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FolderEntity
import com.example.data.local.NoteEntity
import com.example.ui.theme.NoteAppTheme
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteListScreen(
    viewModel: NotesViewModel,
    folderId: String,
    folderName: String,
    notes: List<NoteEntity>,
    folders: List<FolderEntity>,
    onBackClick: () -> Unit,
    onNoteClick: (String) -> Unit,
    onNavigateToEditor: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedNoteForMove by remember { mutableStateOf<NoteEntity?>(null) }
    var isMoveFolderDialogOpen by remember { mutableStateOf(false) }

    val pinnedNotes = notes.filter { it.isPinned }
    val recentNotes = notes.filter { !it.isPinned }

    val currentTheme by viewModel.currentTheme.collectAsState()
    val isProfessionalPolish = currentTheme == NoteAppTheme.PROFESSIONAL_POLISH

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    Row(
                        modifier = Modifier
                            .clickable { onBackClick() }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Folders",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "Folders",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                actions = {
                    // Quick add note inside this specific folder
                    IconButton(
                        onClick = {
                            val newNote = viewModel.createNote(folderId)
                            onNavigateToEditor(newNote.id)
                        }
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "New Note",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        bottomBar = {
            BottomAppBar(
                containerColor = if (isProfessionalPolish) Color(0xFFF2F4F4) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                contentPadding = PaddingValues(horizontal = 16.dp),
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${notes.size} ${if (notes.size == 1) "Note" else "Notes"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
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
            // Screen header display name
            item {
                Text(
                    text = folderName,
                    style = MaterialTheme.typography.displayLarge,
                    modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)
                )
            }

            // Search text field
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        viewModel.setSearchQuery(it)
                    },
                    placeholder = { Text("Search Notes", color = if (isProfessionalPolish) Color(0xFF3F4948) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)) },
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
                        .testTag("notes_search_field"),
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

            // Pinned Notes Group
            if (pinnedNotes.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.padding(start = 8.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.PushPin,
                            contentDescription = "Pinned",
                            tint = if (isProfessionalPolish) Color(0xFF006A6A) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PINNED",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isProfessionalPolish) Color(0xFF3F4948) else MaterialTheme.colorScheme.secondary
                        )
                    }

                    if (isProfessionalPolish) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            pinnedNotes.forEach { note ->
                                NoteRowItem(
                                    note = note,
                                    folders = folders,
                                    onNoteClick = { onNoteClick(note.id) },
                                    onDelete = { viewModel.deleteNote(note) },
                                    onTogglePin = { viewModel.togglePinNote(note) },
                                    onMoveToFolder = {
                                        selectedNoteForMove = note
                                        isMoveFolderDialogOpen = true
                                    },
                                    isProfessionalPolish = true
                                )
                            }
                        }
                    } else {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column {
                                pinnedNotes.forEachIndexed { index, note ->
                                    NoteRowItem(
                                        note = note,
                                        folders = folders,
                                        onNoteClick = { onNoteClick(note.id) },
                                        onDelete = { viewModel.deleteNote(note) },
                                        onTogglePin = { viewModel.togglePinNote(note) },
                                        onMoveToFolder = {
                                            selectedNoteForMove = note
                                            isMoveFolderDialogOpen = true
                                        },
                                        isProfessionalPolish = false
                                    )

                                    if (index < pinnedNotes.size - 1) {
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

            // Recent/Unpinned Notes Group
            item {
                if (recentNotes.isNotEmpty() || pinnedNotes.isNotEmpty()) {
                    if (pinnedNotes.isNotEmpty() && recentNotes.isNotEmpty()) {
                        Text(
                            text = "NOTES",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isProfessionalPolish) Color(0xFF3F4948) else MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 6.dp)
                        )
                    }

                    if (recentNotes.isNotEmpty()) {
                        if (isProfessionalPolish) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                recentNotes.forEach { note ->
                                    NoteRowItem(
                                        note = note,
                                        folders = folders,
                                        onNoteClick = { onNoteClick(note.id) },
                                        onDelete = { viewModel.deleteNote(note) },
                                        onTogglePin = { viewModel.togglePinNote(note) },
                                        onMoveToFolder = {
                                            selectedNoteForMove = note
                                            isMoveFolderDialogOpen = true
                                        },
                                        isProfessionalPolish = true
                                    )
                                }
                            }
                        } else {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column {
                                    recentNotes.forEachIndexed { index, note ->
                                        NoteRowItem(
                                            note = note,
                                            folders = folders,
                                            onNoteClick = { onNoteClick(note.id) },
                                            onDelete = { viewModel.deleteNote(note) },
                                            onTogglePin = { viewModel.togglePinNote(note) },
                                            onMoveToFolder = {
                                                selectedNoteForMove = note
                                                isMoveFolderDialogOpen = true
                                            },
                                            isProfessionalPolish = false
                                        )

                                        if (index < recentNotes.size - 1) {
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
                } else {
                    // Empty list state
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Outlined.NoteAlt,
                                contentDescription = "No Notes",
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "No Notes in this Folder",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Tap + or write a new note to begin.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }

    // Move to Folder Dialog
    if (isMoveFolderDialogOpen && selectedNoteForMove != null) {
        val noteToMove = selectedNoteForMove!!
        AlertDialog(
            onDismissRequest = {
                isMoveFolderDialogOpen = false
                selectedNoteForMove = null
            },
            title = { Text("Move Note to Folder", style = MaterialTheme.typography.titleLarge) },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(folders) { folder ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    viewModel.moveNoteToFolder(noteToMove, folder.id)
                                    isMoveFolderDialogOpen = false
                                    selectedNoteForMove = null
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when (folder.iconName) {
                                    "bolt" -> Icons.Outlined.Bolt
                                    "work" -> Icons.Outlined.WorkOutline
                                    "person" -> Icons.Outlined.PersonOutline
                                    else -> Icons.Outlined.Folder
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = folder.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = {
                        isMoveFolderDialogOpen = false
                        selectedNoteForMove = null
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
fun NoteRowItem(
    note: NoteEntity,
    folders: List<FolderEntity>,
    onNoteClick: () -> Unit,
    onDelete: () -> Unit,
    onTogglePin: () -> Unit,
    onMoveToFolder: () -> Unit,
    isProfessionalPolish: Boolean = false
) {
    var isMenuExpanded by remember { mutableStateOf(false) }

    val formattedDate = remember(note.updatedAt) {
        getFormattedDateTime(note.updatedAt)
    }

    val displayTitle = if (note.title.trim().isEmpty()) "New Note" else note.title
    val snippetText = if (note.content.trim().isEmpty()) {
        "No additional text"
    } else {
        note.content.replace("\n", " ").trim()
    }

    val folderName = folders.find { it.id == note.folderId }?.name ?: ""

    if (isProfessionalPolish) {
        val cardBg = if (note.isSynced) Color(0xFFE6F3F2) else Color.White
        val cardBorderColor = if (note.isSynced) Color(0xFFCCE8E7) else Color(0xFFE0E3E3)
        val titleTextColor = if (note.isSynced) Color(0xFF002020) else Color(0xFF191C1C)

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNoteClick() },
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.dp, cardBorderColor),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (note.isPinned) {
                                Icon(
                                    Icons.Default.PushPin,
                                    contentDescription = "Pinned",
                                    tint = Color(0xFF006A6A),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = displayTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = titleTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Synced Badge on the right
                        if (note.isSynced) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(start = 8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF006A6A))
                                )
                                Text(
                                    text = "SYNCED",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF006A6A),
                                    fontSize = 10.sp,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        } else {
                            // Non-synced custom subtle label "Local" or "Offline Edit"
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(start = 8.dp)
                            ) {
                                Text(
                                    text = "LOCAL",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF3F4948).copy(alpha = 0.6f),
                                    fontSize = 10.sp,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = snippetText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF3F4948),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF3F4948).copy(alpha = 0.7f),
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        if (!note.isSynced) {
                            Text(
                                text = "• Offline Edit",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF006A6A),
                                fontWeight = FontWeight.Medium,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        } else {
                            Text(
                                text = "• Synced to Gist",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF3F4948).copy(alpha = 0.5f),
                                fontWeight = FontWeight.Medium
                            )
                        }

                        if (folderName.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "in $folderName",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF006A6A).copy(alpha = 0.7f),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Actions Button
                Box {
                    IconButton(
                        onClick = { isMenuExpanded = true },
                        modifier = Modifier.testTag("note_item_menu_dots")
                    ) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = "Actions",
                            tint = Color(0xFF006A6A),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = isMenuExpanded,
                        onDismissRequest = { isMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (note.isPinned) "Unpin Note" else "Pin Note") },
                            leadingIcon = { Icon(Icons.Default.PushPin, contentDescription = null) },
                            onClick = {
                                isMenuExpanded = false
                                onTogglePin()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Move to Folder") },
                            leadingIcon = { Icon(Icons.Default.Folder, contentDescription = null) },
                            onClick = {
                                isMenuExpanded = false
                                onMoveToFolder()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete Note", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                            onClick = {
                                isMenuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNoteClick() }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (note.isPinned) {
                        Icon(
                            Icons.Default.PushPin,
                            contentDescription = "Pinned",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = snippetText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (folderName.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Folder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = folderName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Action Menu dots
            Box {
                IconButton(
                    onClick = { isMenuExpanded = true },
                    modifier = Modifier.testTag("note_item_menu_dots")
                ) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "Actions",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                DropdownMenu(
                    expanded = isMenuExpanded,
                    onDismissRequest = { isMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(if (note.isPinned) "Unpin Note" else "Pin Note") },
                        leadingIcon = { Icon(Icons.Default.PushPin, contentDescription = null) },
                        onClick = {
                            isMenuExpanded = false
                            onTogglePin()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Move to Folder") },
                        leadingIcon = { Icon(Icons.Default.Folder, contentDescription = null) },
                        onClick = {
                            isMenuExpanded = false
                            onMoveToFolder()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete Note", color = MaterialTheme.colorScheme.error) },
                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                        onClick = {
                            isMenuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

// Format relative date and time like Apple's Notes app
fun getFormattedDateTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    return when {
        DateUtils.isToday(timestamp) -> {
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
        }
        DateUtils.isToday(timestamp + DateUtils.DAY_IN_MILLIS) -> {
            "Yesterday"
        }
        else -> {
            SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date(timestamp))
        }
    }
}

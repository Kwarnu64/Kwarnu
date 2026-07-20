package com.example.ui.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.NoteEntity
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    viewModel: NotesViewModel,
    noteId: String,
    folderName: String,
    onBackClick: () -> Unit
) {
    val noteState = viewModel.editingNote.collectAsState()
    val note = noteState.value ?: return

    // Manage title and body locally using TextFieldValue for cursor precision
    var titleValue by remember(note.id) { mutableStateOf(TextFieldValue(note.title)) }
    var bodyValue by remember(note.id) { mutableStateOf(TextFieldValue(note.content)) }

    // Sync status
    val syncState by viewModel.syncState.collectAsState()

    // Save changes when values change
    LaunchedEffect(titleValue.text, bodyValue.text) {
        if (titleValue.text != note.title || bodyValue.text != note.content) {
            viewModel.updateNoteContent(titleValue.text, bodyValue.text)
        }
    }

    // Helper to insert markdown or text at cursor
    val insertAtCursor = { marker: String ->
        val text = bodyValue.text
        val selection = bodyValue.selection
        val start = selection.start
        val end = selection.end

        val newText = text.substring(0, start) + marker + text.substring(end)
        val newSelectionRange = TextRange(start + marker.length)
        bodyValue = TextFieldValue(
            text = newText,
            selection = newSelectionRange
        )
    }

    val wrapSelection = { prefix: String, suffix: String ->
        val text = bodyValue.text
        val selection = bodyValue.selection
        val start = selection.start
        val end = selection.end

        if (start != end) {
            val selectedText = text.substring(start, end)
            val newText = text.substring(0, start) + prefix + selectedText + suffix + text.substring(end)
            bodyValue = TextFieldValue(
                text = newText,
                selection = TextRange(start + prefix.length + selectedText.length + suffix.length)
            )
        } else {
            insertAtCursor(prefix + suffix)
        }
    }

    // Calculate metadata
    val charCount = bodyValue.text.length
    val wordCount = if (bodyValue.text.isBlank()) 0 else bodyValue.text.trim().split("\\s+".toRegex()).size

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
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = folderName,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                actions = {
                    // Pin Button
                    IconButton(
                        onClick = { viewModel.togglePinNote(note) },
                        modifier = Modifier.testTag("pin_note_editor")
                    ) {
                        Icon(
                            imageVector = if (note.isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                            contentDescription = "Pin Note",
                            tint = if (note.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                        )
                    }

                    // Delete Button
                    IconButton(
                        onClick = {
                            viewModel.deleteNote(note)
                            onBackClick()
                        },
                        modifier = Modifier.testTag("delete_note_editor")
                    ) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = "Delete Note",
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        bottomBar = {
            // Premium rich-formatting toolbar above navigation bars
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f))
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                // Formatting Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { wrapSelection("**", "**") }) {
                        Icon(Icons.Default.FormatBold, contentDescription = "Bold", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { wrapSelection("*", "*") }) {
                        Icon(Icons.Default.FormatItalic, contentDescription = "Italic", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { insertAtCursor("\n# ") }) {
                        Icon(Icons.Default.Title, contentDescription = "Heading", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { insertAtCursor("\n• ") }) {
                        Icon(Icons.Default.FormatListBulleted, contentDescription = "Bulleted List", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { insertAtCursor("\n[ ] ") }) {
                        Icon(Icons.Outlined.CheckBox, contentDescription = "Checklist", tint = MaterialTheme.colorScheme.primary)
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))

                // Metadata Status Bar (Word count & Sync info)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$wordCount words  |  $charCount chars",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )

                    val syncText = when {
                        syncState is SyncStatus.Syncing -> "Syncing..."
                        note.isSynced -> "Synced to Gist"
                        else -> "Saved Offline"
                    }
                    val syncIcon = when {
                        syncState is SyncStatus.Syncing -> Icons.Default.Sync
                        note.isSynced -> Icons.Default.CloudQueue
                        else -> Icons.Default.CloudOff
                    }
                    val syncColor = when {
                        syncState is SyncStatus.Syncing -> MaterialTheme.colorScheme.primary
                        note.isSynced -> Color(0xFF4CAF50)
                        else -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = syncIcon,
                            contentDescription = null,
                            tint = syncColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = syncText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
        ) {
            // Date subtitle
            val formattedDate = remember(note.updatedAt) {
                SimpleDateFormat("MMMM d, yyyy 'at' h:mm a", Locale.getDefault()).format(Date(note.updatedAt))
            }
            Text(
                text = formattedDate,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Transparent borderless Title Text Field
            BasicTextField(
                value = titleValue,
                onValueChange = { titleValue = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_title_field"),
                textStyle = TextStyle(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = MaterialTheme.colorScheme.onBackground
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                decorationBox = { innerTextField ->
                    Box {
                        if (titleValue.text.isEmpty()) {
                            Text(
                                "Title",
                                style = TextStyle(
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 28.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.25f)
                                )
                            )
                        }
                        innerTextField()
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Transparent borderless Body Content Text Field
            BasicTextField(
                value = bodyValue,
                onValueChange = { bodyValue = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("note_body_field"),
                textStyle = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 17.sp,
                    lineHeight = 26.sp,
                    color = MaterialTheme.colorScheme.onBackground
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Default
                ),
                decorationBox = { innerTextField ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (bodyValue.text.isEmpty()) {
                            Text(
                                "Start writing...",
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 17.sp,
                                    lineHeight = 26.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.25f)
                                )
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }
    }
}

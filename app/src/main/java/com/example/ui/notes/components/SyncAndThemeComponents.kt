package com.example.ui.notes.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.ui.notes.NotesViewModel
import com.example.ui.notes.SyncStatus
import com.example.ui.theme.NoteAppTheme

@Composable
fun ThemeSelectorDialog(
    currentTheme: NoteAppTheme,
    onThemeSelect: (NoteAppTheme) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Palette,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text("Premium Personalization", style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Text(
                    "Choose a premium style to match your aesthetic preference.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ThemeOptionRow(
                        theme = NoteAppTheme.PROFESSIONAL_POLISH,
                        title = "Professional Polish",
                        description = "Elite corporate minty-teal scheme",
                        bgColor = Color(0xFFF7FAF9),
                        primaryColor = Color(0xFF006A6A),
                        textColor = Color(0xFF191C1C),
                        isSelected = currentTheme == NoteAppTheme.PROFESSIONAL_POLISH,
                        onSelect = { onThemeSelect(NoteAppTheme.PROFESSIONAL_POLISH) }
                    )

                    ThemeOptionRow(
                        theme = NoteAppTheme.WARM_PAPER,
                        title = "Warm Paper (iOS)",
                        description = "Light warm cream with classic yellow accents",
                        bgColor = Color(0xFFF9F7F2),
                        primaryColor = Color(0xFFD5A129),
                        textColor = Color(0xFF1C1C1E),
                        isSelected = currentTheme == NoteAppTheme.WARM_PAPER,
                        onSelect = { onThemeSelect(NoteAppTheme.WARM_PAPER) }
                    )

                    ThemeOptionRow(
                        theme = NoteAppTheme.SLATE_GRAPHITE,
                        title = "Slate Graphite",
                        description = "Premium deep charcoal dark scheme",
                        bgColor = Color(0xFF121214),
                        primaryColor = Color(0xFFE5B233),
                        textColor = Color(0xFFF2F2F7),
                        isSelected = currentTheme == NoteAppTheme.SLATE_GRAPHITE,
                        onSelect = { onThemeSelect(NoteAppTheme.SLATE_GRAPHITE) }
                    )

                    ThemeOptionRow(
                        theme = NoteAppTheme.MIDNIGHT_BLUE,
                        title = "Midnight Blue",
                        description = "Luxurious deep space-blue tones",
                        bgColor = Color(0xFF0F172A),
                        primaryColor = Color(0xFF38BDF8),
                        textColor = Color(0xFFF1F5F9),
                        isSelected = currentTheme == NoteAppTheme.MIDNIGHT_BLUE,
                        onSelect = { onThemeSelect(NoteAppTheme.MIDNIGHT_BLUE) }
                    )

                    ThemeOptionRow(
                        theme = NoteAppTheme.FOREST_MOSS,
                        title = "Forest Moss",
                        description = "Calming organic sage with deep green highlights",
                        bgColor = Color(0xFFF1F4F0),
                        primaryColor = Color(0xFF4A7C59),
                        textColor = Color(0xFF1A2E1F),
                        isSelected = currentTheme == NoteAppTheme.FOREST_MOSS,
                        onSelect = { onThemeSelect(NoteAppTheme.FOREST_MOSS) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Done", fontWeight = FontWeight.Bold)
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun ThemeOptionRow(
    theme: NoteAppTheme,
    title: String,
    description: String,
    bgColor: Color,
    primaryColor: Color,
    textColor: Color,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
    val borderWidth = if (isSelected) 2.dp else 1.dp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.5f))
            .border(borderWidth, borderColor, RoundedCornerShape(14.dp))
            .clickable { onSelect() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Small design system preview node
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(bgColor)
                .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(primaryColor)
            )
            Text("Aa", fontSize = 11.sp, color = textColor, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun CloudSyncSettingsDialog(
    viewModel: NotesViewModel,
    onDismiss: () -> Unit
) {
    var token by remember { mutableStateOf(viewModel.getGitHubToken()) }
    var gistId by remember { mutableStateOf(viewModel.getGistId()) }
    val syncState by viewModel.syncState.collectAsState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.CloudQueue,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text("Cloud Synchronization", style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    Text(
                        "Sync notes in real-time to a private, secure GitHub Gist. This lets you backup and access your notes across all your devices running iOS Notes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("How to Sync:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("1. Create a GitHub Personal Access Token (PAT) with 'gist' scope.", style = MaterialTheme.typography.bodySmall)
                            Text("2. Paste your PAT into the Token field below.", style = MaterialTheme.typography.bodySmall)
                            Text("3. Leave Gist ID empty to let the app auto-provision a new secure vault, or enter an existing one to sync from another device.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Personal Access Token (PAT)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = token,
                            onValueChange = { token = it },
                            placeholder = { Text("ghp_...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sync_token_field"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            )
                        )
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Gist Vault ID (Optional)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = gistId,
                            onValueChange = { gistId = it },
                            placeholder = { Text("Auto-generated if left empty") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sync_gist_id_field"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            )
                        )
                    }
                }

                // Sync status log/result
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = when (syncState) {
                                is SyncStatus.Syncing -> MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                is SyncStatus.Success -> Color(0xFF4CAF50).copy(alpha = 0.1f)
                                is SyncStatus.Error -> MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = when (syncState) {
                                    is SyncStatus.Syncing -> Icons.Default.Sync
                                    is SyncStatus.Success -> Icons.Default.CheckCircle
                                    is SyncStatus.Error -> Icons.Default.Error
                                    else -> Icons.Default.Info
                                },
                                contentDescription = null,
                                tint = when (syncState) {
                                    is SyncStatus.Syncing -> MaterialTheme.colorScheme.primary
                                    is SyncStatus.Success -> Color(0xFF4CAF50)
                                    is SyncStatus.Error -> MaterialTheme.colorScheme.error
                                    else -> MaterialTheme.colorScheme.secondary
                                }
                            )
                            Text(
                                text = when (syncState) {
                                    is SyncStatus.Syncing -> "Currently synchronizing notes..."
                                    is SyncStatus.Success -> "Synchronization successful! Database is up to date."
                                    is SyncStatus.Error -> (syncState as SyncStatus.Error).message
                                    else -> "Ready. Setup credentials to initiate sync."
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        token = ""
                        gistId = ""
                        viewModel.updateCloudSettings("", "")
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Clear Settings")
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = onDismiss,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            viewModel.updateCloudSettings(token.trim(), gistId.trim())
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("save_sync_settings")
                    ) {
                        Text("Sync & Save")
                    }
                }
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}

package com.example.ui.notes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.FolderEntity
import com.example.data.local.NoteEntity
import com.example.data.repository.NotesRepository
import com.example.ui.theme.NoteAppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class NotesViewModel(
    application: Application,
    private val repository: NotesRepository
) : AndroidViewModel(application) {

    // Theme Management
    private val _currentTheme = MutableStateFlow(NoteAppTheme.PROFESSIONAL_POLISH)
    val currentTheme: StateFlow<NoteAppTheme> = _currentTheme.asStateFlow()

    // Folder & Note selection states
    private val _selectedFolderId = MutableStateFlow("all_notes") // "all_notes" is virtual folder
    val selectedFolderId: StateFlow<String> = _selectedFolderId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Live Streams from Room
    val foldersFlow: StateFlow<List<FolderEntity>> = repository.allFoldersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _notesFlow = repository.allNotesFlow
    
    // Combined State for displaying filtered/searched notes
    val notesDisplayFlow: StateFlow<List<NoteEntity>> = combine(
        _notesFlow,
        _selectedFolderId,
        _searchQuery
    ) { notes, folderId, query ->
        var result = notes

        // Filter by folder
        if (folderId != "all_notes") {
            result = result.filter { it.folderId == folderId }
        }

        // Filter by search query
        if (query.isNotBlank()) {
            result = result.filter {
                it.title.contains(query, ignoreCase = true) ||
                it.content.contains(query, ignoreCase = true)
            }
        }

        // Sort: Pinned first, then by updatedAt descending
        result.sortedWith(compareByDescending<NoteEntity> { it.isPinned }.thenByDescending { it.updatedAt })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Currently selected note for Editing
    private val _editingNote = MutableStateFlow<NoteEntity?>(null)
    val editingNote: StateFlow<NoteEntity?> = _editingNote.asStateFlow()

    // Sync States
    private val _syncState = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    val syncState: StateFlow<SyncStatus> = _syncState.asStateFlow()

    init {
        // Load stored theme
        val savedThemeName = repository.getSelectedTheme()
        try {
            _currentTheme.value = NoteAppTheme.valueOf(savedThemeName)
        } catch (e: Exception) {
            _currentTheme.value = NoteAppTheme.PROFESSIONAL_POLISH
        }

        // Perform quiet sync on startup if token exists
        if (repository.getGitHubToken().isNotBlank()) {
            triggerCloudSync(isQuiet = true)
        }
    }

    // Theme selection
    fun setTheme(theme: NoteAppTheme) {
        _currentTheme.value = theme
        repository.saveSelectedTheme(theme.name)
    }

    // Navigation/Folder selection
    fun selectFolder(folderId: String) {
        _selectedFolderId.value = folderId
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // Notes Actions
    fun startEditingNote(note: NoteEntity) {
        _editingNote.value = note
    }

    fun stopEditingNote() {
        _editingNote.value = null
    }

    fun createNote(folderId: String): NoteEntity {
        val targetFolderId = if (folderId == "all_notes") {
            // Find a valid folder to put note in, or default to first folder, or "Quick Notes"
            foldersFlow.value.firstOrNull()?.id ?: "quick_notes"
        } else {
            folderId
        }

        val newNote = NoteEntity(
            title = "",
            content = "",
            folderId = targetFolderId
        )
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertNote(newNote)
        }
        _editingNote.value = newNote
        return newNote
    }

    fun updateNoteContent(title: String, content: String) {
        val currentNote = _editingNote.value ?: return
        val updatedNote = currentNote.copy(
            title = title,
            content = content,
            updatedAt = System.currentTimeMillis(),
            isSynced = false // Marked as unsynced
        )
        _editingNote.value = updatedNote
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertNote(updatedNote)
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteNote(note)
            if (_editingNote.value?.id == note.id) {
                _editingNote.value = null
            }
        }
    }

    fun togglePinNote(note: NoteEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = note.copy(isPinned = !note.isPinned, updatedAt = System.currentTimeMillis(), isSynced = false)
            repository.insertNote(updated)
            if (_editingNote.value?.id == note.id) {
                _editingNote.value = updated
            }
        }
    }

    fun moveNoteToFolder(note: NoteEntity, folderId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = note.copy(folderId = folderId, updatedAt = System.currentTimeMillis(), isSynced = false)
            repository.insertNote(updated)
            if (_editingNote.value?.id == note.id) {
                _editingNote.value = updated
            }
        }
    }

    // Folders Actions
    fun createFolder(name: String, iconName: String) {
        if (name.isBlank()) return
        val newFolder = FolderEntity(
            name = name,
            iconName = iconName
        )
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertFolder(newFolder)
        }
    }

    fun deleteFolder(folder: FolderEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteFolder(folder)
            if (_selectedFolderId.value == folder.id) {
                _selectedFolderId.value = "all_notes"
            }
        }
    }

    // Cloud Sync Configuration Accessors
    fun getGitHubToken() = repository.getGitHubToken()
    fun getGistId() = repository.getGistId()

    fun updateCloudSettings(token: String, gistId: String) {
        repository.saveGitHubToken(token)
        repository.saveGistId(gistId)
        // Auto trigger sync immediately
        triggerCloudSync()
    }

    // Synchronize Trigger
    fun triggerCloudSync(isQuiet: Boolean = false) {
        if (repository.getGitHubToken().isBlank()) {
            if (!isQuiet) {
                _syncState.value = SyncStatus.Error("GitHub token not set in Sync Settings.")
            }
            return
        }

        _syncState.value = SyncStatus.Syncing
        viewModelScope.launch {
            val result = repository.syncWithCloud()
            result.fold(
                onSuccess = {
                    _syncState.value = SyncStatus.Success
                },
                onFailure = { error ->
                    _syncState.value = SyncStatus.Error(error.localizedMessage ?: "Sync failed")
                }
            )
        }
    }

    fun clearSyncStatus() {
        _syncState.value = SyncStatus.Idle
    }

    // ViewModel Factory
    class Factory(
        private val application: Application,
        private val repository: NotesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(NotesViewModel::class.java)) {
                return NotesViewModel(application, repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

sealed interface SyncStatus {
    object Idle : SyncStatus
    object Syncing : SyncStatus
    object Success : SyncStatus
    data class Error(val message: String) : SyncStatus
}

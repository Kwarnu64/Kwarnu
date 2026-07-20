package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.data.local.AppDatabase
import com.example.data.local.FolderEntity
import com.example.data.local.NoteEntity
import com.example.data.remote.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.UUID

class NotesRepository(
    private val context: Context,
    private val database: AppDatabase
) {
    private val sharedPrefs: SharedPreferences = context.getSharedPreferences("ios_notes_prefs", Context.MODE_PRIVATE)
    private val noteDao = database.noteDao()
    private val folderDao = database.folderDao()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.github.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val gistService = retrofit.create(GitHubGistService::class.java)

    // Flow Getters
    val allNotesFlow: Flow<List<NoteEntity>> = noteDao.getAllNotesFlow()
    val allFoldersFlow: Flow<List<FolderEntity>> = folderDao.getAllFoldersFlow()

    fun getNotesInFolderFlow(folderId: String): Flow<List<NoteEntity>> {
        return noteDao.getNotesInFolderFlow(folderId)
    }

    // Direct local actions
    suspend fun getNoteById(id: String): NoteEntity? = noteDao.getNoteById(id)
    suspend fun insertNote(note: NoteEntity) = noteDao.insertNote(note)
    suspend fun deleteNote(note: NoteEntity) = noteDao.deleteNote(note)
    suspend fun deleteNoteById(id: String) = noteDao.deleteNoteById(id)
    suspend fun insertFolder(folder: FolderEntity) = folderDao.insertFolder(folder)
    suspend fun deleteFolder(folder: FolderEntity) {
        folderDao.deleteFolder(folder)
        // Delete all notes inside this folder to maintain DB integrity
        val notes = noteDao.getAllNotesDirect()
        notes.forEach {
            if (it.folderId == folder.id) {
                noteDao.deleteNote(it)
            }
        }
    }

    // Prefs Getters/Setters
    fun getGitHubToken(): String = sharedPrefs.getString("github_token", "") ?: ""
    fun saveGitHubToken(token: String) {
        sharedPrefs.edit().putString("github_token", token).apply()
    }

    fun getGistId(): String = sharedPrefs.getString("gist_id", "") ?: ""
    fun saveGistId(gistId: String) {
        sharedPrefs.edit().putString("gist_id", gistId).apply()
    }

    fun getSelectedTheme(): String = sharedPrefs.getString("app_theme", "WARM_PAPER") ?: "WARM_PAPER"
    fun saveSelectedTheme(theme: String) {
        sharedPrefs.edit().putString("app_theme", theme).apply()
    }

    // Cloud Synchronization Logic
    suspend fun syncWithCloud(): Result<Unit> {
        val rawToken = getGitHubToken().trim()
        if (rawToken.isEmpty()) {
            return Result.failure(Exception("GitHub Token is empty. Please set it in Settings."))
        }

        val authHeader = if (rawToken.startsWith("token ") || rawToken.startsWith("Bearer ")) {
            rawToken
        } else {
            "Bearer $rawToken"
        }

        try {
            val localFolders = folderDao.getAllFoldersDirect()
            val localNotes = noteDao.getAllNotesDirect()
            val gistId = getGistId().trim()

            if (gistId.isEmpty()) {
                // Scenario 1: Create a new Gist
                val backupData = GistBackupData(
                    folders = localFolders.map { BackupFolder(it.id, it.name, it.iconName, it.createdAt) },
                    notes = localNotes.map { BackupNote(it.id, it.title, it.content, it.folderId, it.createdAt, it.updatedAt, it.isPinned) },
                    updatedAt = System.currentTimeMillis()
                )
                val jsonString = moshi.adapter(GistBackupData::class.java).toJson(backupData)

                val request = GistRequest(
                    description = "iOS Notes Sync Data",
                    isPublic = false,
                    files = mapOf("notes_backup.json" to GistFileRequest(content = jsonString))
                )

                val response = gistService.createGist(authHeader, request)
                saveGistId(response.id)

                // Mark local notes as synced
                localNotes.forEach {
                    noteDao.insertNote(it.copy(isSynced = true, lastSyncedAt = System.currentTimeMillis()))
                }
            } else {
                // Scenario 2: Sync with existing Gist
                val gistResponse = try {
                    gistService.getGist(authHeader, gistId)
                } catch (e: Exception) {
                    if (e.message?.contains("404") == true) {
                        saveGistId("")
                        return syncWithCloud()
                    }
                    throw e
                }

                val backupFile = gistResponse.files["notes_backup.json"]
                val remoteData = if (backupFile != null && !backupFile.content.isNullOrEmpty()) {
                    try {
                        moshi.adapter(GistBackupData::class.java).fromJson(backupFile.content)
                    } catch (e: Exception) {
                        null
                    }
                } else {
                    null
                }

                if (remoteData != null) {
                    // Merge logic: Folders
                    val mergedFoldersMap = mutableMapOf<String, FolderEntity>()
                    localFolders.forEach { mergedFoldersMap[it.id] = it }
                    remoteData.folders.forEach { rf ->
                        if (!mergedFoldersMap.containsKey(rf.id)) {
                            mergedFoldersMap[rf.id] = FolderEntity(rf.id, rf.name, rf.iconName, rf.createdAt)
                        }
                    }

                    // Merge logic: Notes
                    val mergedNotesMap = mutableMapOf<String, NoteEntity>()
                    localNotes.forEach { mergedNotesMap[it.id] = it }
                    remoteData.notes.forEach { rn ->
                        val localNote = mergedNotesMap[rn.id]
                        if (localNote == null) {
                            mergedNotesMap[rn.id] = NoteEntity(
                                id = rn.id,
                                title = rn.title,
                                content = rn.content,
                                folderId = rn.folderId,
                                createdAt = rn.createdAt,
                                updatedAt = rn.updatedAt,
                                isPinned = rn.isPinned,
                                isSynced = true,
                                lastSyncedAt = System.currentTimeMillis()
                            )
                        } else {
                            if (rn.updatedAt > localNote.updatedAt) {
                                mergedNotesMap[rn.id] = localNote.copy(
                                    title = rn.title,
                                    content = rn.content,
                                    folderId = rn.folderId,
                                    updatedAt = rn.updatedAt,
                                    isPinned = rn.isPinned,
                                    isSynced = true,
                                    lastSyncedAt = System.currentTimeMillis()
                                )
                            }
                        }
                    }

                    // Update database
                    folderDao.deleteAllFolders()
                    folderDao.insertAllFolders(mergedFoldersMap.values.toList())

                    noteDao.deleteAllNotes()
                    noteDao.insertAllNotes(mergedNotesMap.values.toList())

                    // Re-serialize and upload back to Gist
                    val updatedFolders = mergedFoldersMap.values.map { BackupFolder(it.id, it.name, it.iconName, it.createdAt) }
                    val updatedNotes = mergedNotesMap.values.map { BackupNote(it.id, it.title, it.content, it.folderId, it.createdAt, it.updatedAt, it.isPinned) }
                    val newBackupData = GistBackupData(
                        folders = updatedFolders,
                        notes = updatedNotes,
                        updatedAt = System.currentTimeMillis()
                    )
                    val jsonString = moshi.adapter(GistBackupData::class.java).toJson(newBackupData)

                    val request = GistRequest(
                        description = "iOS Notes Sync Data",
                        isPublic = false,
                        files = mapOf("notes_backup.json" to GistFileRequest(content = jsonString))
                    )

                    gistService.updateGist(authHeader, gistId, request)
                } else {
                    val backupData = GistBackupData(
                        folders = localFolders.map { BackupFolder(it.id, it.name, it.iconName, it.createdAt) },
                        notes = localNotes.map { BackupNote(it.id, it.title, it.content, it.folderId, it.createdAt, it.updatedAt, it.isPinned) },
                        updatedAt = System.currentTimeMillis()
                    )
                    val jsonString = moshi.adapter(GistBackupData::class.java).toJson(backupData)

                    val request = GistRequest(
                        description = "iOS Notes Sync Data",
                        isPublic = false,
                        files = mapOf("notes_backup.json" to GistFileRequest(content = jsonString))
                    )

                    gistService.updateGist(authHeader, gistId, request)
                }
            }

            return Result.success(Unit)
        } catch (e: Exception) {
            Log.e("NotesRepository", "Sync failed", e)
            return Result.failure(e)
        }
    }
}

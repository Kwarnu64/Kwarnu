package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GistBackupData(
    val folders: List<BackupFolder>,
    val notes: List<BackupNote>,
    val updatedAt: Long
)

@JsonClass(generateAdapter = true)
data class BackupFolder(
    val id: String,
    val name: String,
    val iconName: String,
    val createdAt: Long
)

@JsonClass(generateAdapter = true)
data class BackupNote(
    val id: String,
    val title: String,
    val content: String,
    val folderId: String,
    val createdAt: Long,
    val updatedAt: Long,
    val isPinned: Boolean
)

// GitHub Gist API Models
@JsonClass(generateAdapter = true)
data class GistRequest(
    val description: String,
    @Json(name = "public") val isPublic: Boolean,
    val files: Map<String, GistFileRequest>
)

@JsonClass(generateAdapter = true)
data class GistFileRequest(
    val content: String
)

@JsonClass(generateAdapter = true)
data class GistResponse(
    val id: String,
    val description: String?,
    val files: Map<String, GistFileResponse>
)

@JsonClass(generateAdapter = true)
data class GistFileResponse(
    val filename: String,
    val content: String?,
    @Json(name = "raw_url") val rawUrl: String?
)

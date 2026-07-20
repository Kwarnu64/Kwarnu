package com.example.data.remote

import retrofit2.http.*

interface GitHubGistService {
    @GET("gists/{gistId}")
    suspend fun getGist(
        @Header("Authorization") token: String,
        @Path("gistId") gistId: String
    ): GistResponse

    @POST("gists")
    suspend fun createGist(
        @Header("Authorization") token: String,
        @Body request: GistRequest
    ): GistResponse

    @PATCH("gists/{gistId}")
    suspend fun updateGist(
        @Header("Authorization") token: String,
        @Path("gistId") gistId: String,
        @Body request: GistRequest
    ): GistResponse
}

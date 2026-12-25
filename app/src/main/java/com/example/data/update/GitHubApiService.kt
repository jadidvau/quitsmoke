package com.example.data.update

import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path

interface GitHubApiService {
    @Headers("Accept: application/vnd.github+json")
    @GET("repos/{owner}/{repo}/releases/latest")
    suspend fun getLatestRelease(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): GitHubReleaseResponse
}

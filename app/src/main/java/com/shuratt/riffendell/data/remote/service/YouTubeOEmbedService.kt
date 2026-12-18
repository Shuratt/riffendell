package com.shuratt.riffendell.data.remote.service

import com.shuratt.riffendell.data.remote.dto.OEmbedDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import javax.inject.Inject

class YouTubeOEmbedService @Inject constructor(
    private val httpClient: HttpClient,
) {
    suspend fun fetchMetadata(videoId: String): Result<OEmbedDto> = runCatching {
        httpClient.get("https://www.youtube.com/oembed") {
            parameter("url", "https://www.youtube.com/watch?v=$videoId")
            parameter("format", "json")
        }.body()
    }
}

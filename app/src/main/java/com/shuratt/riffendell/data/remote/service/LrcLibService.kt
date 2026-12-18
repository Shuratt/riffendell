package com.shuratt.riffendell.data.remote.service

import com.shuratt.riffendell.data.remote.dto.LrcLibDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.isSuccess
import javax.inject.Inject

class LrcLibService @Inject constructor(
    private val httpClient: HttpClient,
) {
    suspend fun fetchLyrics(artist: String, title: String): Result<String> = runCatching {
        if (artist.isNotBlank()) {
            val direct = httpClient.get("https://lrclib.net/api/get") {
                parameter("artist_name", artist)
                parameter("track_name", title)
            }
            if (direct.status.isSuccess()) {
                val dto = direct.body<LrcLibDto>()
                extractPlainLyrics(dto)?.let { return@runCatching it }
            }
        }

        val query = listOf(artist, title).filter { it.isNotBlank() }.joinToString(" ")
        val searchResults: List<LrcLibDto> = httpClient.get("https://lrclib.net/api/search") {
            parameter("q", query)
        }.body()

        searchResults.firstNotNullOfOrNull { extractPlainLyrics(it) }
            ?: error("Testo non trovato su LRCLIB per \"$query\"")
    }

    private fun extractPlainLyrics(dto: LrcLibDto): String? {
        val plain = dto.plainLyrics?.trim()
        if (!plain.isNullOrEmpty()) return plain
        val synced = dto.syncedLyrics?.trim() ?: return null
        return synced.lines()
            .map { it.replace(Regex("""^\[\d{2}:\d{2}\.\d{2,3}\]\s*"""), "").trim() }
            .filter { it.isNotEmpty() }
            .joinToString("\n")
            .takeIf { it.isNotEmpty() }
    }
}

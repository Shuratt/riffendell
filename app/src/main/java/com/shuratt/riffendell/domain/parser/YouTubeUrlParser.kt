package com.shuratt.riffendell.domain.parser

import java.net.URI

object YouTubeUrlParser {

    private val VIDEO_ID_REGEX = Regex("^[a-zA-Z0-9_-]{11}$")

    fun extractVideoId(rawInput: String): String? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return null
        if (VIDEO_ID_REGEX.matches(trimmed)) return trimmed

        val normalizedUrl = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }

        val uri = runCatching { URI(normalizedUrl) }.getOrNull() ?: return null
        val host = uri.host?.lowercase()?.removePrefix("www.")?.removePrefix("m.") ?: return null
        val path = uri.path.orEmpty().trim('/')

        val candidate = when {
            host == "youtu.be" -> path.substringBefore('/').takeIf { it.isNotEmpty() }
            host == "youtube.com" || host == "music.youtube.com" || host == "youtube-nocookie.com" -> {
                when {
                    path == "watch" -> parseQueryParam(uri.rawQuery, "v")
                    path.startsWith("shorts/") -> path.removePrefix("shorts/").substringBefore('/')
                    path.startsWith("embed/") -> path.removePrefix("embed/").substringBefore('/')
                    path.startsWith("live/") -> path.removePrefix("live/").substringBefore('/')
                    else -> parseQueryParam(uri.rawQuery, "v")
                }
            }
            else -> null
        }

        return candidate?.takeIf { VIDEO_ID_REGEX.matches(it) }
    }

    private fun parseQueryParam(rawQuery: String?, key: String): String? {
        if (rawQuery.isNullOrBlank()) return null
        return rawQuery.split('&')
            .asSequence()
            .map { it.split('=', limit = 2) }
            .firstOrNull { it[0] == key && it.size == 2 }
            ?.get(1)
            ?.substringBefore('&')
    }
}

package com.shuratt.riffendell.domain.parser

data class NormalizedTrack(
    val artist: String,
    val title: String,
)

object TitleNormalizer {

    private val BRACKET_TAG_REGEX = Regex(
        """\s*[\(\[]([^)\]]*(official|video|audio|lyric|lyrics|hd|4k|remaster|live|acoustic|mv|visualizer|explicit|clean)[^)\]]*)[\)\]]""",
        RegexOption.IGNORE_CASE,
    )
    private val FEAT_REGEX = Regex("""\s+(ft\.?|feat\.?|featuring)\s+.*$""", RegexOption.IGNORE_CASE)
    private val CHANNEL_SUFFIX_REGEX = Regex("""\s*-\s*(topic|vevo)$""", RegexOption.IGNORE_CASE)
    private val MULTI_SPACE_REGEX = Regex("""\s{2,}""")

    fun normalize(rawTitle: String, rawAuthor: String? = null): NormalizedTrack {
        var cleaned = rawTitle
            .replace(BRACKET_TAG_REGEX, "")
            .replace("|", "-")
            .replace("–", "-")
            .replace("—", "-")
            .replace(MULTI_SPACE_REGEX, " ")
            .trim()

        val parts = cleaned.split(" - ", limit = 2)
        val (artist, title) = if (parts.size == 2) {
            parts[0].trim() to parts[1].trim()
        } else {
            val fallbackArtist = rawAuthor.orEmpty()
                .replace(CHANNEL_SUFFIX_REGEX, "")
                .replace("VEVO", "", ignoreCase = true)
                .trim()
            fallbackArtist to cleaned
        }

        return NormalizedTrack(
            artist = cleanSegment(artist),
            title = cleanSegment(title),
        )
    }

    private fun cleanSegment(value: String): String =
        value
            .replace(FEAT_REGEX, "")
            .replace(MULTI_SPACE_REGEX, " ")
            .trim()
            .trim('"', '\'', '-')
            .trim()
}

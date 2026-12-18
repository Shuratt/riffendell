package com.shuratt.riffendell.domain.parser

import com.shuratt.riffendell.domain.model.ChordLyricSegment
import com.shuratt.riffendell.domain.model.SheetLine
import com.shuratt.riffendell.domain.model.SheetSection

data class ParsedChordPro(
    val title: String?,
    val artist: String?,
    val sections: List<SheetSection>,
    val uniqueChords: List<String>,
)

object ChordProParser {

    private val DIRECTIVE_REGEX = Regex("""^\{([^:}]+)(?::\s*(.*))?\}$""")
    private val CHORD_TOKEN_REGEX = Regex("""\[([^\]]+)\]""")

    fun parse(raw: String): ParsedChordPro {
        var title: String? = null
        var artist: String? = null
        val sections = mutableListOf<SheetSection>()
        var currentLabel: String? = null
        var currentLines = mutableListOf<SheetLine>()
        val uniqueChords = linkedSetOf<String>()

        fun flushSection() {
            if (currentLines.isNotEmpty()) {
                sections += SheetSection(label = currentLabel, lines = currentLines.toList())
                currentLines = mutableListOf()
            }
            currentLabel = null
        }

        raw.lines().forEach { rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) {
                if (currentLines.isNotEmpty()) {
                    flushSection()
                }
                return@forEach
            }

            val directiveMatch = DIRECTIVE_REGEX.matchEntire(trimmed)
            if (directiveMatch != null) {
                val name = directiveMatch.groupValues[1].trim().lowercase()
                val value = directiveMatch.groupValues[2].trim()
                when (name) {
                    "t", "title" -> if (value.isNotEmpty()) title = value
                    "st", "subtitle", "artist" -> if (value.isNotEmpty()) artist = value
                    "soc", "start_of_chorus" -> {
                        flushSection()
                        currentLabel = value.ifEmpty { "Chorus" }
                    }
                    "sov", "start_of_verse" -> {
                        flushSection()
                        currentLabel = value.ifEmpty { "Verse" }
                    }
                    "sob", "start_of_bridge" -> {
                        flushSection()
                        currentLabel = value.ifEmpty { "Bridge" }
                    }
                    "eoc", "end_of_chorus", "eov", "end_of_verse", "eob", "end_of_bridge" -> {
                        flushSection()
                    }
                    "c", "comment" -> {
                        if (value.isNotEmpty()) {
                            flushSection()
                            currentLabel = value
                        }
                    }
                }
                return@forEach
            }

            val segments = parseLineSegments(trimmed, uniqueChords)
            currentLines += SheetLine(segments = segments)
        }

        flushSection()

        return ParsedChordPro(
            title = title,
            artist = artist,
            sections = sections,
            uniqueChords = uniqueChords.toList(),
        )
    }

    private fun parseLineSegments(
        line: String,
        uniqueChords: MutableSet<String>,
    ): List<ChordLyricSegment> {
        val matches = CHORD_TOKEN_REGEX.findAll(line).toList()
        if (matches.isEmpty()) {
            return listOf(ChordLyricSegment(chord = null, lyric = line))
        }

        val segments = mutableListOf<ChordLyricSegment>()
        if (matches.first().range.first > 0) {
            segments += ChordLyricSegment(
                chord = null,
                lyric = line.substring(0, matches.first().range.first),
            )
        }

        matches.forEachIndexed { index, match ->
            val chord = match.groupValues[1].trim()
            if (chord.isNotEmpty()) {
                uniqueChords += chord
            }
            val lyricStart = match.range.last + 1
            val lyricEnd = matches.getOrNull(index + 1)?.range?.first ?: line.length
            val lyric = if (lyricStart < lyricEnd) line.substring(lyricStart, lyricEnd) else ""
            segments += ChordLyricSegment(
                chord = chord.ifEmpty { null },
                lyric = lyric,
            )
        }

        return segments
    }
}

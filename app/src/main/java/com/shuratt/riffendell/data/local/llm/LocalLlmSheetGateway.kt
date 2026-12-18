package com.shuratt.riffendell.data.local.llm

import com.shuratt.riffendell.domain.repository.SheetGeneratorGateway
import javax.inject.Inject

class LocalLlmSheetGateway @Inject constructor(
    private val modelManager: ModelManager,
    private val llmEngine: OnDeviceLlmEngine,
) : SheetGeneratorGateway {

    override suspend fun generateChordPro(
        title: String,
        artist: String,
        lyrics: String,
    ): Result<String> {
        val modelPath = modelManager.getReadyModelPath() ?: modelManager.ensureBundledModelExtracted()
        if (modelPath != null) {
            val chunks = chunkLyrics(lyrics, maxChunkChars = 450)
            val prompts = chunks.map { chunk -> buildChunkPrompt(title, artist, chunk) }
            val llmResult = llmEngine.generateChunks(modelPath, prompts)
            if (llmResult.isSuccess) {
                val combined = llmResult.getOrThrow()
                    .filter { it.isNotBlank() }
                    .joinToString("\n\n")
                if (combined.contains("[") && combined.contains("]")) {
                    return Result.success(ensureHeaders(combined, title, artist))
                }
            }
        }

        return Result.success(buildHeuristicDraft(title, artist, lyrics))
    }

    private fun chunkLyrics(lyrics: String, maxChunkChars: Int): List<String> {
        val stanzas = lyrics.trim().split(Regex("""\n\s*\n""")).filter { it.isNotBlank() }
        if (stanzas.isEmpty()) return listOf(lyrics.take(maxChunkChars))

        val chunks = mutableListOf<String>()
        val current = StringBuilder()
        for (stanza in stanzas) {
            if (current.isNotEmpty() && current.length + stanza.length + 2 > maxChunkChars) {
                chunks += current.toString().trim()
                current.clear()
            }
            if (stanza.length > maxChunkChars) {
                if (current.isNotEmpty()) {
                    chunks += current.toString().trim()
                    current.clear()
                }
                stanza.lines().chunked(4).forEach { group ->
                    chunks += group.joinToString("\n")
                }
            } else {
                if (current.isNotEmpty()) current.append("\n\n")
                current.append(stanza)
            }
        }
        if (current.isNotEmpty()) {
            chunks += current.toString().trim()
        }
        return chunks.take(8)
    }

    private fun buildChunkPrompt(title: String, artist: String, lyricsChunk: String): String = """
        Annotate these song lyrics with guitar chords in ChordPro format ([C], [G], [Am], [F], [D], [Em]).
        Song: "$title" by "$artist".
        Keep the exact lyrics and place [Chord] inline before words. Output ONLY the annotated lyrics.

        $lyricsChunk
    """.trimIndent()

    private fun ensureHeaders(raw: String, title: String, artist: String): String {
        val hasTitle = raw.contains("{title:", ignoreCase = true) || raw.contains("{t:", ignoreCase = true)
        val hasArtist = raw.contains("{artist:", ignoreCase = true) || raw.contains("{st:", ignoreCase = true)
        val prefix = buildString {
            if (!hasTitle) appendLine("{title: $title}")
            if (!hasArtist && artist.isNotBlank()) appendLine("{artist: $artist}")
        }
        return if (prefix.isNotEmpty()) "$prefix\n$raw" else raw
    }

    private fun buildHeuristicDraft(title: String, artist: String, lyrics: String): String {
        val progression = listOf("G", "D", "Em", "C")
        val sb = StringBuilder()
        sb.appendLine("{title: $title}")
        if (artist.isNotBlank()) sb.appendLine("{artist: $artist}")
        sb.appendLine("{c: Bozza (LLM non disponibile)}")
        sb.appendLine()

        var chordIndex = 0
        lyrics.lines().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty()) {
                sb.appendLine()
            } else {
                val chord = progression[chordIndex % progression.size]
                chordIndex++
                sb.appendLine("[$chord]$trimmed")
            }
        }
        return sb.toString().trim()
    }
}

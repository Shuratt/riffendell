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
            val prompt = buildPrompt(title, artist, lyrics)
            val llmResult = llmEngine.generate(modelPath, prompt)
            if (llmResult.isSuccess) {
                val raw = llmResult.getOrThrow()
                if (raw.contains("[") && raw.contains("]")) {
                    return Result.success(ensureHeaders(raw, title, artist))
                }
            }
        }

        // Fallback strutturale offline quando il modello .task non è ancora installato
        return Result.success(buildHeuristicDraft(title, artist, lyrics))
    }

    private fun buildPrompt(title: String, artist: String, lyrics: String): String = """
        You are a guitar chord annotator. Convert the following song lyrics into valid ChordPro format.
        Rules:
        - Include {title: $title} and {artist: $artist} at the top.
        - Place standard guitar chords in square brackets inline before the syllable where the chord changes, e.g. [G]Hello [D]world.
        - Use common guitar chords (C, G, D, Em, Am, F, Bm, A, E, Dm, Cadd9, Dsus4, etc.).
        - Keep all original lyrics intact. Output ONLY the ChordPro text.

        Lyrics:
        ${lyrics.take(2500)}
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
        sb.appendLine("{c: Bozza (installa modello LLM per accordi AI)}")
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

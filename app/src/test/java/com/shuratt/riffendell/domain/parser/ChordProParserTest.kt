package com.shuratt.riffendell.domain.parser

import org.junit.Assert.assertEquals
import org.junit.Test

class ChordProParserTest {

    @Test
    fun `parses metadata sections and unique chords`() {
        val raw = """
            {title: Wonderwall}
            {artist: Oasis}
            {sov: Verse 1}
            [Em7]Today is [G]gonna be the day
            {eov}
        """.trimIndent()

        val parsed = ChordProParser.parse(raw)
        assertEquals("Wonderwall", parsed.title)
        assertEquals("Oasis", parsed.artist)
        assertEquals(listOf("Em7", "G"), parsed.uniqueChords)
        assertEquals(1, parsed.sections.size)
        assertEquals("Verse 1", parsed.sections.first().label)
        assertEquals(2, parsed.sections.first().lines.first().segments.size)
    }
}

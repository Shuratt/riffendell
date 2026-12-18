package com.shuratt.riffendell.domain.parser

import org.junit.Assert.assertEquals
import org.junit.Test

class TitleNormalizerTest {

    @Test
    fun `splits artist and title and strips official video tag`() {
        val result = TitleNormalizer.normalize("Oasis - Wonderwall (Official Video) [HD]")
        assertEquals("Oasis", result.artist)
        assertEquals("Wonderwall", result.title)
    }

    @Test
    fun `uses channel author when title has no separator`() {
        val result = TitleNormalizer.normalize("Blackbird (Remastered 2009)", "The Beatles - Topic")
        assertEquals("The Beatles", result.artist)
        assertEquals("Blackbird", result.title)
    }
}

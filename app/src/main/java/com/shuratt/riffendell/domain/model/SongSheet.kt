package com.shuratt.riffendell.domain.model

import kotlinx.serialization.Serializable

data class SongSheet(
    val id: Long = 0L,
    val videoId: String,
    val title: String,
    val artist: String,
    val thumbnailUrl: String? = null,
    val chordProContent: String,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

data class SheetSection(
    val label: String?,
    val lines: List<SheetLine>,
)

data class SheetLine(
    val segments: List<ChordLyricSegment>,
    val isComment: Boolean = false,
)

data class ChordLyricSegment(
    val chord: String?,
    val lyric: String,
)

/**
 * Guitar chord voicing.
 * [frets] has 6 entries from low E (index 0) to high e (index 5): -1 = muted (x), 0 = open (o), >0 = fret.
 * [fingers] has 6 entries: 0 = none, 1..4 = index..pinky.
 */
@Serializable
data class ChordVoicing(
    val name: String,
    val frets: List<Int>,
    val fingers: List<Int> = List(6) { 0 },
    val baseFret: Int = 1,
    val barre: Int? = null,
)

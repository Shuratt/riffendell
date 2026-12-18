package com.shuratt.riffendell.domain.repository

import com.shuratt.riffendell.domain.model.ChordVoicing

interface ChordDictionaryRepository {
    suspend fun getVoicing(chordName: String): ChordVoicing?
    suspend fun getVoicings(chordNames: List<String>): Map<String, ChordVoicing>
}

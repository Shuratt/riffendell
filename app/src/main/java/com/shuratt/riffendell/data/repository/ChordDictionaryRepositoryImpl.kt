package com.shuratt.riffendell.data.repository

import com.shuratt.riffendell.data.local.assets.AssetChordDictionaryDataSource
import com.shuratt.riffendell.domain.model.ChordVoicing
import com.shuratt.riffendell.domain.repository.ChordDictionaryRepository
import javax.inject.Inject

class ChordDictionaryRepositoryImpl @Inject constructor(
    private val assetDataSource: AssetChordDictionaryDataSource,
) : ChordDictionaryRepository {

    override suspend fun getVoicing(chordName: String): ChordVoicing? =
        assetDataSource.getVoicing(chordName)

    override suspend fun getVoicings(chordNames: List<String>): Map<String, ChordVoicing> {
        val result = linkedMapOf<String, ChordVoicing>()
        chordNames.forEach { name ->
            assetDataSource.getVoicing(name)?.let { voicing ->
                result[name] = voicing
            }
        }
        return result
    }
}

package com.shuratt.riffendell.data.local.assets

import android.content.Context
import com.shuratt.riffendell.domain.model.ChordVoicing
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AssetChordDictionaryDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json,
) {
    private val mutex = Mutex()
    private var cache: Map<String, ChordVoicing>? = null

    suspend fun getVoicing(chordName: String): ChordVoicing? {
        val map = getOrLoad()
        return map[chordName] ?: map[normalizeChordKey(chordName)]
    }

    private suspend fun getOrLoad(): Map<String, ChordVoicing> {
        cache?.let { return it }
        return mutex.withLock {
            cache?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                val raw = context.assets.open("chords_guitar.json").bufferedReader().use { it.readText() }
                json.decodeFromString<Map<String, ChordVoicing>>(raw)
            }
            cache = loaded
            loaded
        }
    }

    private fun normalizeChordKey(chordName: String): String {
        val trimmed = chordName.trim()
        return when {
            trimmed.endsWith("maj", ignoreCase = true) && !trimmed.endsWith("maj7", ignoreCase = true) ->
                trimmed.dropLast(3)
            trimmed.endsWith("min", ignoreCase = true) ->
                trimmed.dropLast(3) + "m"
            else -> trimmed
        }
    }
}

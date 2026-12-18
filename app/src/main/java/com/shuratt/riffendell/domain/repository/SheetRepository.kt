package com.shuratt.riffendell.domain.repository

import com.shuratt.riffendell.domain.model.SongSheet
import kotlinx.coroutines.flow.Flow

interface SheetRepository {
    fun observeFavorites(): Flow<List<SongSheet>>
    fun observeAll(): Flow<List<SongSheet>>
    fun observeSheet(id: Long): Flow<SongSheet?>
    suspend fun getSheet(id: Long): SongSheet?
    suspend fun getByVideoId(videoId: String): SongSheet?
    suspend fun saveSheet(sheet: SongSheet): Long
    suspend fun toggleFavorite(id: Long)
    suspend fun deleteSheet(id: Long)
}

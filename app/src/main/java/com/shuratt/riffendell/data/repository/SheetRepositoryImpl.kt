package com.shuratt.riffendell.data.repository

import com.shuratt.riffendell.data.local.db.SongDao
import com.shuratt.riffendell.data.local.db.SongEntity
import com.shuratt.riffendell.domain.model.SongSheet
import com.shuratt.riffendell.domain.repository.SheetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SheetRepositoryImpl @Inject constructor(
    private val songDao: SongDao,
) : SheetRepository {

    override fun observeFavorites(): Flow<List<SongSheet>> =
        songDao.observeFavorites().map { list -> list.map { it.toDomain() } }

    override fun observeAll(): Flow<List<SongSheet>> =
        songDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeSheet(id: Long): Flow<SongSheet?> =
        songDao.observeById(id).map { it?.toDomain() }

    override suspend fun getSheet(id: Long): SongSheet? =
        songDao.getById(id)?.toDomain()

    override suspend fun getByVideoId(videoId: String): SongSheet? =
        songDao.getByVideoId(videoId)?.toDomain()

    override suspend fun saveSheet(sheet: SongSheet): Long =
        songDao.insert(SongEntity.fromDomain(sheet))

    override suspend fun toggleFavorite(id: Long) {
        songDao.toggleFavorite(id)
    }

    override suspend fun deleteSheet(id: Long) {
        songDao.deleteById(id)
    }
}

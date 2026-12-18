package com.shuratt.riffendell.data.local.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.shuratt.riffendell.domain.model.SongSheet

@Entity(
    tableName = "songs",
    indices = [Index(value = ["videoId"], unique = true)],
)
data class SongEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val videoId: String,
    val title: String,
    val artist: String,
    val thumbnailUrl: String?,
    val chordProContent: String,
    val isFavorite: Boolean,
    val createdAt: Long,
) {
    fun toDomain(): SongSheet = SongSheet(
        id = id,
        videoId = videoId,
        title = title,
        artist = artist,
        thumbnailUrl = thumbnailUrl,
        chordProContent = chordProContent,
        isFavorite = isFavorite,
        createdAt = createdAt,
    )

    companion object {
        fun fromDomain(sheet: SongSheet): SongEntity = SongEntity(
            id = sheet.id,
            videoId = sheet.videoId,
            title = sheet.title,
            artist = sheet.artist,
            thumbnailUrl = sheet.thumbnailUrl,
            chordProContent = sheet.chordProContent,
            isFavorite = sheet.isFavorite,
            createdAt = sheet.createdAt,
        )
    }
}

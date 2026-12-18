package com.shuratt.riffendell.domain.repository

interface SheetGeneratorGateway {
    suspend fun generateChordPro(
        title: String,
        artist: String,
        lyrics: String,
    ): Result<String>
}

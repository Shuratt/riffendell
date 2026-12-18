package com.shuratt.riffendell.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class LrcLibDto(
    val id: Long = 0L,
    val trackName: String = "",
    val artistName: String = "",
    val plainLyrics: String? = null,
    val syncedLyrics: String? = null,
    val instrumental: Boolean = false,
)

package com.shuratt.riffendell.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OEmbedDto(
    val title: String = "",
    @SerialName("author_name")
    val authorName: String = "",
    @SerialName("thumbnail_url")
    val thumbnailUrl: String? = null,
)

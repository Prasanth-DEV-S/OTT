package com.dealshot.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SavedVideoItemDto(
    @SerialName("_id")
    val savedItemId: String? = null,

    val userId: String? = null,

    val videoId: VideoDto? = null,

    val video: VideoDto? = null,

    val createdAt: String? = null,
    val updatedAt: String? = null
) {
    val effectiveVideo: VideoDto?
        get() = videoId ?: video
}
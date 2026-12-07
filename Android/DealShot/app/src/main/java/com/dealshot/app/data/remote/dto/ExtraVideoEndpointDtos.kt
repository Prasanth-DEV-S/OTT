package com.dealshot.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class SearchSuggestionsResponseDto(
    val success: Boolean = false,
    val data: SearchSuggestionsDataDto? = null,
    val suggestions: List<String>? = null
)

@Serializable
data class SearchSuggestionsDataDto(
    val suggestions: List<String> = emptyList(),
    val total: Int = 0
)

@Serializable
data class WatchHistoryResponseDto(
    val success: Boolean = false,
    val count: Int = 0,
    val data: List<VideoDto> = emptyList(),
    val pagination: PaginationDto? = null
)

@Serializable
data class ContinueWatchingResponseDto(
    val success: Boolean = false,
    val count: Int = 0,
    val data: List<VideoDto> = emptyList()
)

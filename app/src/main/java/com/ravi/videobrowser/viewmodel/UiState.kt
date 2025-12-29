package com.ravi.videobrowser.viewmodel

import com.ravi.videobrowser.model.VideoItem

/**
 * Sealed class representing different UI states for loading data
 */
sealed class UiState<out T> {
    object Idle : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

/**
 * UI state specifically for video list
 */
data class VideoListUiState(
    val isLoading: Boolean = false,
    val videos: List<VideoItem> = emptyList(),
    val error: String? = null,
    val isEmpty: Boolean = false
)

/**
 * UI state for video player
 */
data class PlayerUiState(
    val video: VideoItem? = null,
    val isPlaying: Boolean = false,
    val currentPosition: Long = 0L,
    val error: String? = null
)


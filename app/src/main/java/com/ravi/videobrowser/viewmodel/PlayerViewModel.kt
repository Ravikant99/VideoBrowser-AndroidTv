package com.ravi.videobrowser.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import com.ravi.videobrowser.model.VideoItem
import com.ravi.videobrowser.repository.VideoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel for PlayerFragment
 * Manages the state and business logic for video playback
 */
class PlayerViewModel(
    application: Application,
    private val repository: VideoRepository
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private val _playbackPosition = MutableStateFlow(0L)
    val playbackPosition: StateFlow<Long> = _playbackPosition.asStateFlow()

    /**
     * Load video by ID
     */
    fun loadVideo(videoId: Int) {
        val video = repository.getVideoById(videoId)
        if (video != null) {
            _uiState.value = PlayerUiState(
                video = video,
                isPlaying = false,
                currentPosition = _playbackPosition.value,
                error = null
            )
        } else {
            _uiState.value = PlayerUiState(
                video = null,
                isPlaying = false,
                currentPosition = 0L,
                error = "Video not found"
            )
        }
    }

    /**
     * Load video directly
     */
    fun loadVideo(video: VideoItem) {
        _uiState.value = PlayerUiState(
            video = video,
            isPlaying = false,
            currentPosition = _playbackPosition.value,
            error = null
        )
    }

    /**
     * Update playback state
     */
    fun updatePlaybackState(isPlaying: Boolean) {
        _uiState.value = _uiState.value.copy(isPlaying = isPlaying)
    }

    /**
     * Save current playback position
     */
    fun savePlaybackPosition(position: Long) {
        _playbackPosition.value = position
        _uiState.value = _uiState.value.copy(currentPosition = position)
    }

    /**
     * Reset playback position
     */
    fun resetPlaybackPosition() {
        _playbackPosition.value = 0L
        _uiState.value = _uiState.value.copy(currentPosition = 0L)
    }

    /**
     * Handle playback error
     */
    fun handleError(error: String) {
        _uiState.value = _uiState.value.copy(error = error)
    }

    /**
     * Clear error state
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}


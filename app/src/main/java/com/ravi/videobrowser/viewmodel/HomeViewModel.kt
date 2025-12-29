package com.ravi.videobrowser.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ravi.videobrowser.model.VideoItem
import com.ravi.videobrowser.repository.VideoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for HomeFragment
 * Manages the state and business logic for the home screen
 */
class HomeViewModel(
    application: Application,
    private val repository: VideoRepository
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(VideoListUiState(isLoading = true))
    val uiState: StateFlow<VideoListUiState> = _uiState.asStateFlow()

    private val _selectedVideo = MutableStateFlow<VideoItem?>(null)
//    val selectedVideo: StateFlow<VideoItem?> = _selectedVideo.asStateFlow()

    init {
        loadVideos()
    }

    /**
     * Load videos from repository
     */
    fun loadVideos() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                // Add small delay for better UX (shows loader)
                kotlinx.coroutines.delay(500)
                
                val videos = repository.getVideos()
                _uiState.value = VideoListUiState(
                    isLoading = false,
                    videos = videos,
                    isEmpty = videos.isEmpty(),
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = VideoListUiState(
                    isLoading = false,
                    videos = emptyList(),
                    isEmpty = true,
                    error = e.message ?: "Failed to load videos"
                )
            }
        }
    }

    /**
     * Select a video for playback
     */
    fun selectVideo(video: VideoItem) {
        _selectedVideo.value = video
    }

//    /**
//     * Clear selected video
//     */
//    fun clearSelectedVideo() {
//        _selectedVideo.value = null
//    }

    /**
     * Retry loading videos in case of error
     */
    fun retry() {
        loadVideos()
    }
}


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
 * Shared ViewModel for the entire app
 * Can be used across multiple fragments to share state
 * This is useful for maintaining state during fragment transitions
 */
class VideoViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = VideoRepository(application)
    
    private val _videos = MutableStateFlow<List<VideoItem>>(emptyList())
    val videos: StateFlow<List<VideoItem>> = _videos.asStateFlow()
    
    private val _selectedVideo = MutableStateFlow<VideoItem?>(null)
    val selectedVideo: StateFlow<VideoItem?> = _selectedVideo.asStateFlow()
    
    private val _lastPlayedVideoId = MutableStateFlow<Int?>(null)
    val lastPlayedVideoId: StateFlow<Int?> = _lastPlayedVideoId.asStateFlow()
    
    init {
        loadVideos()
    }
    
    /**
     * Load videos from repository
     */
    private fun loadVideos() {
        viewModelScope.launch {
            val videoList = repository.getVideos()
            _videos.value = videoList
        }
    }
    
    /**
     * Select a video and mark it as last played
     */
    fun selectVideo(video: VideoItem) {
        _selectedVideo.value = video
        _lastPlayedVideoId.value = video.id
    }
    
    /**
     * Clear selected video
     */
    fun clearSelectedVideo() {
        _selectedVideo.value = null
    }
    
    /**
     * Get video by ID from repository
     */
    fun getVideoById(id: Int): VideoItem? {
        return repository.getVideoById(id)
    }
    
    /**
     * Refresh videos list
     */
    fun refreshVideos() {
        loadVideos()
    }
}


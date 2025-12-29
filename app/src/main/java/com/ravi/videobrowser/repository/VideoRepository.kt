package com.ravi.videobrowser.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ravi.videobrowser.R
import com.ravi.videobrowser.model.VideoItem
import java.io.InputStreamReader

/**
 * VideoRepository - Data layer for video content
 * Handles data fetching and caching
 * Follows Repository pattern for clean architecture
 */
class VideoRepository(private val context: Context) {
    
    private var cachedVideos: List<VideoItem>? = null
    private val playbackStateManager = PlaybackStateManager(context)
    
    /**
     * Get list of videos from JSON file with watch progress
     * Returns cached data if available
     */
    fun getVideos(): List<VideoItem> {
        // Return cached videos if available
        if (cachedVideos != null) {
            return enrichVideosWithProgress(cachedVideos!!)
        }
        
        return try {
            val inputStream = context.resources.openRawResource(R.raw.dummy_videos_list)
            val reader = InputStreamReader(inputStream)
            val videoListType = object : TypeToken<List<VideoItem>>() {}.type
            val videos: List<VideoItem> = Gson().fromJson(reader, videoListType)
            reader.close()
            
            // Cache the videos
            cachedVideos = videos
            enrichVideosWithProgress(videos)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
    
    /**
     * Enrich videos with watch progress from PlaybackStateManager
     */
    private fun enrichVideosWithProgress(videos: List<VideoItem>): List<VideoItem> {
        val progressMap = playbackStateManager.getAllProgress()
        return videos.map { video ->
            video.copy(watchProgress = progressMap[video.id] ?: 0)
        }
    }
    
    /**
     * Get a specific video by ID with progress
     * @param id Video ID to search for
     * @return VideoItem if found, null otherwise
     */
    fun getVideoById(id: Int): VideoItem? {
        return getVideos().find { it.id == id }
    }
    
    /**
     * Save playback position for a video
     */
    fun savePlaybackPosition(videoId: Int, position: Long, duration: Long) {
        playbackStateManager.savePlaybackPosition(videoId, position, duration)
    }
    
    /**
     * Get saved playback position for a video
     */
    fun getPlaybackPosition(videoId: Int): Long {
        return playbackStateManager.getPlaybackPosition(videoId)
    }
    
    /**
     * Clear playback state for a video
     */
    fun clearPlaybackState(videoId: Int) {
        playbackStateManager.clearPlaybackState(videoId)
    }
}


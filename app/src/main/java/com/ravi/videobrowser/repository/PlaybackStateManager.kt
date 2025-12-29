package com.ravi.videobrowser.repository

import android.content.Context
import android.content.SharedPreferences

/**
 * This file manages the PlaybackState - Manages video playback state (position, progress)
 * And Persists playback position using SharedPreferences
 */
class PlaybackStateManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        "video_playback_state",
        Context.MODE_PRIVATE
    )


    // Saving playback position for a video
    fun savePlaybackPosition(videoId: Int, position: Long, duration: Long) {
        val progress = if (duration > 0) {
            ((position.toFloat() / duration.toFloat()) * 100).toInt().coerceIn(0, 100)
        } else {
            0
        }
        
        prefs.edit().apply {
            putLong("position_$videoId", position)
            putLong("duration_$videoId", duration)
            putInt("progress_$videoId", progress)
            apply()
        }
    }

    // Get Playback position of saved video item
    fun getPlaybackPosition(videoId: Int): Long {
        return prefs.getLong("position_$videoId", 0L)
    }


    // Get watch progress percentage for a video
    fun getWatchProgress(videoId: Int): Int {
        return prefs.getInt("progress_$videoId", 0)
    }

    // clear playback state for fully watched video
    fun clearPlaybackState(videoId: Int) {
        prefs.edit().apply {
            remove("position_$videoId")
            remove("duration_$videoId")
            remove("progress_$videoId")
            apply()
        }
    }

    /**
     * Getting all video IDs with saved playback state
     * and returning Map of videoId to progress percentage on HomeScreen
     */
    fun getAllProgress(): Map<Int, Int> {
        val progressMap = mutableMapOf<Int, Int>()
        prefs.all.forEach { (key, value) ->
            if (key.startsWith("progress_") && value is Int) {
                val videoId = key.removePrefix("progress_").toIntOrNull()
                if (videoId != null) {
                    progressMap[videoId] = value
                }
            }
        }
        return progressMap
    }

    // Clear all playback states
    fun clearAllStates() {
        prefs.edit().clear().apply()
    }
}


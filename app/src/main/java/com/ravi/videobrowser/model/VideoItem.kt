package com.ravi.videobrowser.model

data class VideoItem(
    val id: Int,
    val title: String,
    val description: String,
    val duration: String,
    val size: String,
    val genre: String,
    val thumbnailUrl: String,
    val videoUrl: String,
    val isLocalFile: Boolean = false,
    val watchProgress: Int = 0  // Progress percentage (0-100)
)

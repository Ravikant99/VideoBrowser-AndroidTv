package com.ravi.videobrowser.adapter

import com.ravi.videobrowser.R
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.ravi.videobrowser.model.VideoItem

class VideoAdapter(
    private val videos: List<VideoItem>,
    private val onVideoClick: (VideoItem) -> Unit
) : RecyclerView.Adapter<VideoAdapter.VideoViewHolder>() {

    inner class VideoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val containerView: View = itemView.findViewById(R.id.clVideoItem)
        private val ivThumbnail: ImageView = itemView.findViewById(R.id.ivThumbnail)
        private val itemTitle: TextView = itemView.findViewById(R.id.itemTitle)
        private val itemDescription: TextView = itemView.findViewById(R.id.itemDescription)
        private val itemDuration: TextView = itemView.findViewById(R.id.itemDuration)
        private val itemSize: TextView = itemView.findViewById(R.id.itemSize)
        private val itemGenre: TextView = itemView.findViewById(R.id.itemGenre)
        private val progressWatched: android.widget.ProgressBar =
            itemView.findViewById(R.id.progressWatched)

        init {
            containerView.setOnFocusChangeListener { _, hasFocus ->
                updateFocusUI(hasFocus)
            }

            containerView.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onVideoClick(videos[position])
                }
            }
        }

        fun bind(video: VideoItem) {
            ivThumbnail.load(video.thumbnailUrl) {
                crossfade(true)
                placeholder(R.drawable.app_logo)
                error(R.drawable.app_logo)
            }

            itemTitle.text = video.title
            itemDescription.text = video.description
            itemDuration.text = video.duration
            itemSize.text = video.size
            itemGenre.text = video.genre
            progressWatched.progress = video.watchProgress
        }

        private fun updateFocusUI(hasFocus: Boolean) {
            if (hasFocus) {
                containerView.setBackgroundResource(R.drawable.focused_item_background)
                itemTitle.setTypeface(null, Typeface.BOLD)

            } else {
                containerView.background = null
                itemTitle.setTypeface(null, Typeface.NORMAL)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.video_item, parent, false)
        return VideoViewHolder(view)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        holder.bind(videos[position])
    }

    override fun getItemCount(): Int = videos.size
}


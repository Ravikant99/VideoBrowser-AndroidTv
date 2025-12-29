package com.ravi.videobrowser.ui.screen

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.ravi.videobrowser.MainActivity
import com.ravi.videobrowser.adapter.VideoAdapter
import com.ravi.videobrowser.databinding.LayoutHomeFragmentBinding
import com.ravi.videobrowser.model.VideoItem
import com.ravi.videobrowser.repository.VideoRepository
import com.ravi.videobrowser.viewmodel.HomeViewModel
import com.ravi.videobrowser.viewmodel.ViewModelFactory
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: LayoutHomeFragmentBinding? = null
    private val binding get() = _binding!!

    // Safe ViewModel factory
    private val viewModel: HomeViewModel by viewModels {
        ViewModelFactory(
            requireActivity().application,
            VideoRepository(requireContext())
        )
    }

    private lateinit var videoAdapter: VideoAdapter
    private var lastPlayedVideoId: Int? = null // Track last played video
    private var currentVideos: List<VideoItem> = emptyList() // Current video list

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = LayoutHomeFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        collectUiState()
    }

    // RecyclerView VideoItemList setup
    private fun setupRecyclerView() {
        videoAdapter = VideoAdapter(emptyList()) { video ->
            openPlayback(video)
        }

        binding.rvVideos.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = videoAdapter
            setHasFixedSize(true)
        }
    }

    // StateFlow observer to observe the state of video files loading or giving error

    private fun collectUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->

                    binding.progressBar.visibility =
                        if (state.isLoading) View.VISIBLE else View.GONE

                    binding.tvLoading.visibility =
                        if (state.isLoading) View.VISIBLE else View.GONE

                    if (state.error != null) {
                        Toast.makeText(requireContext(), state.error, Toast.LENGTH_LONG).show()
                    }

                    if (!state.isLoading && state.videos.isNotEmpty()) {
                        updateVideoList(state.videos)
                    }
                }
            }
        }
    }

    // ------------------------ Update Adapter ------------------------

    private fun updateVideoList(videos: List<VideoItem>) {
        currentVideos = videos
        
        // Created new adapter with updated videos
        videoAdapter = VideoAdapter(videos) { video ->
            openPlayback(video)
        }
        binding.rvVideos.adapter = videoAdapter

        // Focus should be first item when list loads initially
        if (lastPlayedVideoId == null) {
            binding.rvVideos.post {
                binding.rvVideos.findViewHolderForAdapterPosition(0)?.itemView?.requestFocus()
            }
        }
    }
    
    // Updated only progress bars without recreating adapter
    private fun refreshProgressOnly() {
        val repository = VideoRepository(requireContext())
        val freshVideos = repository.getVideos()
        
        // Update current videos with new progress values
        val updatedVideos = currentVideos.map { video ->
            val freshVideo = freshVideos.find { it.id == video.id }
            freshVideo?.let { video.copy(watchProgress = it.watchProgress) } ?: video
        }
        
        currentVideos = updatedVideos
        videoAdapter = VideoAdapter(updatedVideos) { video ->
            openPlayback(video)
        }
        
        binding.rvVideos.adapter = videoAdapter
    }

    // Handling Navigation from HomeScreen to Player Screen
    private fun openPlayback(video: VideoItem) {
        viewModel.selectVideo(video)
        
        // Store which video was played
        lastPlayedVideoId = video.id


        val fragment = PlayerFragment.newInstance(
            videoId = video.id,
            videoTitle = video.title,
            videoUrl = video.videoUrl,
            videoDuration = video.duration,
            videoGenre = video.genre
        )

        (activity as? MainActivity)?.loadFragment(fragment)
    }

    override fun onResume() {
        super.onResume()
        if (lastPlayedVideoId != null && currentVideos.isNotEmpty()) {
            refreshProgressOnly()
            
            // Restore focus to the video that was played
            val playedVideoPosition = currentVideos.indexOfFirst { it.id == lastPlayedVideoId }
            if (playedVideoPosition >= 0) {
                binding.rvVideos.post {
                    binding.rvVideos.findViewHolderForAdapterPosition(playedVideoPosition)?.itemView?.requestFocus()
                    
                    // Scroll to position if needed
                    binding.rvVideos.smoothScrollToPosition(playedVideoPosition)
                }
            }
            
            // Reset the flag
            lastPlayedVideoId = null
        } else {
            // First time or no video played - just ensure RecyclerView has focus
            binding.rvVideos.post {
                if (!binding.rvVideos.hasFocus()) {
                    binding.rvVideos.requestFocus()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

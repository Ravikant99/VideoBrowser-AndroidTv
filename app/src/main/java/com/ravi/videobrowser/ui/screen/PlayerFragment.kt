package com.ravi.videobrowser.ui.screen

import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.ravi.videobrowser.databinding.LayoutPlayerFragmentBinding
import com.ravi.videobrowser.model.VideoItem
import com.ravi.videobrowser.repository.VideoRepository
import com.ravi.videobrowser.viewmodel.PlayerViewModel
import com.ravi.videobrowser.viewmodel.ViewModelFactory
import kotlinx.coroutines.launch

class PlayerFragment : Fragment() {

    private var _binding: LayoutPlayerFragmentBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: VideoRepository
    private var exoPlayer: ExoPlayer? = null

    // Safe ViewModel factory – prevents R8 crash
    private val viewModel: PlayerViewModel by viewModels {
        ViewModelFactory(
            requireActivity().application,
            repository
        )
    }

    private var videoId = 0
    private var videoTitle = ""
    private var videoUrl = ""
    private var videoDuration = ""
    private var videoGenre = ""

    companion object {
        fun newInstance(
            videoId: Int,
            videoTitle: String,
            videoUrl: String,
            videoDuration: String,
            videoGenre: String
        ): PlayerFragment {
            return PlayerFragment().apply {
                arguments = Bundle().apply {
                    putInt("video_id", videoId)
                    putString("video_title", videoTitle)
                    putString("video_url", videoUrl)
                    putString("video_duration", videoDuration)
                    putString("video_genre", videoGenre)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = VideoRepository(requireContext())

        arguments?.let {
            videoId = it.getInt("video_id")
            videoTitle = it.getString("video_title") ?: ""
            videoUrl = it.getString("video_url") ?: ""
            videoDuration = it.getString("video_duration") ?: ""
            videoGenre = it.getString("video_genre") ?: ""
        }

        viewModel.loadVideo(
            VideoItem(
                id = videoId,
                title = videoTitle,
                description = "",
                duration = videoDuration,
                size = "",
                genre = videoGenre,
                thumbnailUrl = "",
                videoUrl = videoUrl
            )
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = LayoutPlayerFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        observeUiState()
        handleKeys()
    }

    // ----------------------------- UI SETUP ------------------------------

    @OptIn(UnstableApi::class)
    private fun setupUI() {
        binding.tvVideoTitle.text = videoTitle
        binding.tvVideoInfo.text = "$videoDuration | $videoGenre"

        binding.playerView.apply {
            controllerShowTimeoutMs = 3000

            // Fix: Avoid overload ambiguity by specifying listener type
            setControllerVisibilityListener(
                PlayerView.ControllerVisibilityListener { visibility ->
                    binding.llPlayerTitle.visibility = visibility
                }
            )
        }
    }


    // ----------------------------- STATE FLOW OBSERVER ------------------------------

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->

                    state.video?.let {
                        initializePlayer(it.videoUrl, state.currentPosition)
                    }

                    state.error?.let { showError(it) }
                }
            }
        }
    }

    // ----------------------------- EXOPLAYER SETUP ------------------------------

    private fun initializePlayer(url: String, startPosition: Long) {
        if (exoPlayer != null) return
        // Safety check
        if (_binding == null) return
        val savedPos = repository.getPlaybackPosition(videoId)
        val resumePosition = if (savedPos > 0) savedPos else startPosition

        exoPlayer = ExoPlayer.Builder(requireContext()).build().apply {
            _binding?.playerView?.player = this

            setMediaItem(MediaItem.fromUri(url))
            prepare()
            playWhenReady = true
            seekTo(resumePosition)

            addListener(object : Player.Listener {

                @OptIn(UnstableApi::class)
                override fun onPlaybackStateChanged(state: Int) {
                    when (state) {
                        Player.STATE_READY -> {
                            startPositionSaver()
                            _binding?.playerView?.postDelayed({
                                _binding?.playerView?.hideController()
                            }, 2000)
                        }

                        Player.STATE_ENDED -> {
                            stopPositionSaver()
                            repository.clearPlaybackState(videoId)
                            _binding?.playerView?.showController()
                        }
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    showError(error.message ?: "Playback Error")
                }
            })
        }
    }

    // ----------------------------- SAVE POSITION PERIODICALLY ------------------------------

    private var positionUpdateHandler: android.os.Handler? = null
    private var positionUpdateRunnable: Runnable? = null

    private fun startPositionSaver() {
        // Stop any existing updates first
        stopPositionSaver()

        positionUpdateHandler = android.os.Handler(android.os.Looper.getMainLooper())
        positionUpdateRunnable = object : Runnable {
            override fun run() {
                // Only continue if fragment is still active
                if (_binding == null || exoPlayer == null) {
                    stopPositionSaver()
                    return
                }

                exoPlayer?.let { player ->
                    if (player.isPlaying) {
                        repository.savePlaybackPosition(
                            videoId,
                            player.currentPosition,
                            player.duration
                        )
                    }
                }
                positionUpdateHandler?.postDelayed(this, 2000)
            }
        }
        positionUpdateHandler?.postDelayed(positionUpdateRunnable!!, 2000)
    }

    private fun stopPositionSaver() {
        positionUpdateRunnable?.let {
            positionUpdateHandler?.removeCallbacks(it)
        }
        positionUpdateHandler = null
        positionUpdateRunnable = null
    }

    private fun savePlaybackPosition() {
        exoPlayer?.let { player ->
            repository.savePlaybackPosition(
                videoId,
                player.currentPosition,
                player.duration
            )
        }
    }

    // ----------------------------- KEY HANDLING ------------------------------

    @OptIn(UnstableApi::class)
    private fun handleKeys() {
        binding.root.isFocusableInTouchMode = true
        binding.root.requestFocus()

        binding.root.setOnKeyListener { _, keyCode, event ->
            // Safety check - ensure binding is not null
            if (_binding == null) return@setOnKeyListener false

            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false

            when (keyCode) {
                KeyEvent.KEYCODE_BACK -> {
                    savePlaybackPosition()
                    // Let MainActivity's back handler handle the navigation
                    // Don't manually pop here to avoid double-pop
                    return@setOnKeyListener false
                }

                KeyEvent.KEYCODE_DPAD_UP,
                KeyEvent.KEYCODE_DPAD_DOWN,
                KeyEvent.KEYCODE_DPAD_LEFT,
                KeyEvent.KEYCODE_DPAD_RIGHT -> {
                    // Safe access with null check
                    _binding?.let { binding ->
                        try {
                            // Show controller when navigating
                            binding.playerView.showController()
                            // Also show title bar to sync
                            binding.llPlayerTitle.visibility = View.VISIBLE
                        } catch (e: Exception) {
                            Log.e("PlayerFragment", "Error showing controls: ${e.message}")
                        }
                    }
                    return@setOnKeyListener false  // Let PlayerView handle navigation
                }

                // ⏯ DPAD center → toggle play/pause
                KeyEvent.KEYCODE_DPAD_CENTER,
                KeyEvent.KEYCODE_ENTER -> {
                    togglePlayPause()
                    return@setOnKeyListener true
                }
            }

            false
        }
    }


    private fun togglePlayPause() {
        // Safety check for binding and player
        if (_binding == null) return

        exoPlayer?.let { player ->
            if (player.isPlaying) {
                player.pause()
            } else {
                player.play()
            }
        }
    }

    // ----------------------------- CLEANUP ------------------------------

    override fun onPause() {
        super.onPause()
        savePlaybackPosition()
    }

    override fun onStop() {
        super.onStop()
        stopPositionSaver()
        releasePlayer()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        stopPositionSaver()
        releasePlayer()
        _binding = null
    }

    private fun releasePlayer() {
        exoPlayer?.release()
        exoPlayer = null
    }

    private fun showError(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
    }
}

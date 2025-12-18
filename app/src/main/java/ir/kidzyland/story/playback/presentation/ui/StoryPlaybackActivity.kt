package ir.kidzyland.story.playback.presentation.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.Window
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.OptIn
import androidx.core.graphics.drawable.toDrawable
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.media3.common.C.TRACK_TYPE_TEXT
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.common.Player.EVENT_MEDIA_ITEM_TRANSITION
import androidx.media3.common.Player.EVENT_MEDIA_METADATA_CHANGED
import androidx.media3.common.Player.EVENT_TIMELINE_CHANGED
import androidx.media3.common.Player.EVENT_TRACKS_CHANGED
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityStoryPlaybackBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.playback.presentation.service.StoryPlaybackService
import ir.kidzyland.story.view.activity.BaseActivity
import ir.kidzyland.story.view.activity.HomeActivity
import ir.kidzyland.story.view.utils.extension.changeState
import ir.kidzyland.story.view.utils.extension.createImageUrlFromHash
import ir.kidzyland.story.view.utils.extension.loadImageBitmap
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.launch

@AndroidEntryPoint
class StoryPlaybackActivity : BaseActivity() {
    private lateinit var binding: ActivityStoryPlaybackBinding
    private lateinit var controllerFuture: ListenableFuture<MediaController>
    private lateinit var controller: MediaController
    private val viewModel: StoryPlaybackViewModel by viewModels()


    override fun activityName(): String = this.javaClass.simpleName


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIntentData()

        binding = ActivityStoryPlaybackBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                try {
                    initializeController()
                    initObservers()
                    awaitCancellation()
                } finally {
                    binding.playerView.player = null
                    releaseController()
                }
            }
        }

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    handleBackPressed()
                }
            }
        )

    }

    fun handleBackPressed() {
        if (isTaskRoot) {
            startActivity(Intent(this, HomeActivity::class.java))
        }
        finish()
    }

    @OptIn(UnstableApi::class)
    private fun initObservers() {
        viewModel.loading.observe(this) { isLoading ->
            binding.loadingRoot.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.loading.changeState(isLoading)
            if (!isLoading) removeSystemUi(window)
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            messageEvent.showToast(this)
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

        viewModel.storyModel.observe(this) {
            viewModel.loadHlsLink(it.entityId)
            binding.storyTitle.text = it.persianName
            loadImageBitmap(context = applicationContext, hash = it.previewImage) { bitmap ->
                binding.playerView.defaultArtwork = bitmap.toDrawable(resources = resources)
            }
        }
        viewModel.hlsLink.observe(this) {
            preparePlayer(it)
        }
    }


    private fun handleIntentData() {
        intent?.extras?.apply {
            if (containsKey(STORY_MODEL)) {
                (getParcelable(STORY_MODEL) as? StoryModel)?.let {
                    viewModel.setStoryModel(it)
                }

            } else if (containsKey(STORY_ID)) {
                getLong(STORY_ID).let {
                    viewModel.setStoryId(it)
                }
            }
        }
    }

    private suspend fun initializeController() {
        try {
            val sessionToken = SessionToken(
                this,
                ComponentName(this, StoryPlaybackService::class.java)
            )
            controllerFuture = MediaController.Builder(this, sessionToken).buildAsync()
        } catch (e: Throwable) {
            Log.d(TAG, "initializeController: $e")
        }
        setController()
    }

    private fun releaseController() {
        MediaController.releaseFuture(controllerFuture)
    }

    @OptIn(UnstableApi::class)
    private fun preparePlayer(hlsLink: String) {
        if (controller.isPlaying && viewModel.hlsPlaybackStartTime != 0L) {
            viewModel.sendPlayStoryScreenTimeEvent()
        }
        val mediaItem = MediaItem.Builder()
            .setUri(hlsLink)
            .setMediaId(hlsLink.hashCode().toString())
            .setMimeType(MimeTypes.APPLICATION_M3U8) // optional but recommended
            .build()

        controller.apply {
            val isSameItem = controller.currentMediaItem?.mediaId != hlsLink.hashCode().toString()
            if (isPlaying.not() || isSameItem.not()) {
                setMediaItem(mediaItem)
                prepare()
                play()
            }
        }
    }

    @OptIn(UnstableApi::class) // PlayerView.setShowSubtitleButton
    private suspend fun setController() {
        try {
            controller = controllerFuture.await()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to connect to MediaController", t)
            return
        }
        binding.playerView.player = controller

//        updateCurrentPlaylistUI()
//        updateMediaMetadataUI()
        binding.playerView.setShowSubtitleButton(
            controller.currentTracks.isTypeSupported(
                TRACK_TYPE_TEXT
            )
        )

        controller.addListener(
            object : Player.Listener {
                override fun onEvents(player: Player, events: Player.Events) {
                    if (events.contains(EVENT_TRACKS_CHANGED)) {
//                        playerView.setShowSubtitleButton(player.currentTracks.isTypeSupported(TRACK_TYPE_TEXT))
                        Log.d(TAG, "onEvents: EVENT_TRACKS_CHANGED")
                    }
                    if (events.contains(EVENT_TIMELINE_CHANGED)) {
//                        updateCurrentPlaylistUI()
                        Log.d(TAG, "onEvents: EVENT_TIMELINE_CHANGED")
                    }
                    if (events.contains(EVENT_MEDIA_METADATA_CHANGED)) {
                        Log.d(TAG, "onEvents: EVENT_MEDIA_METADATA_CHANGED")
//                        updateMediaMetadataUI()
                    }
                    if (events.contains(EVENT_MEDIA_ITEM_TRANSITION)) {
                        // Trigger adapter update to change highlight of current item.
//                        mediaItemListAdapter.notifyDataSetChanged()
                        Log.d(TAG, "onEvents: EVENT_MEDIA_ITEM_TRANSITION")
                    }
                }
            }
        )
    }

    /**
     * screen ui
     */
    fun removeSystemUi(window: Window) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }


    companion object {
        const val TAG = "StoryPlaybackActivity"
        private const val STORY_MODEL = "story_extra"
        private const val STORY_ID = "story_extra_id"

        fun playStory(context: Context?, story: StoryModel) {
            context?.let {
                val intent = Intent(context, StoryPlaybackActivity::class.java)
                intent.putExtra(STORY_MODEL, story)
                it.startActivity(intent)
            }
        }

        fun playStory(context: Context?, entityId: Long) {
            context?.let {
                val intent = Intent(context, StoryPlaybackActivity::class.java)

                intent.putExtra(STORY_ID, 47203813L)
                it.startActivity(intent)
            }
        }
    }
}

package ir.kidzyland.story.playback.presentation.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.annotation.OptIn
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.media3.common.C.TRACK_TYPE_TEXT
import androidx.media3.common.MediaItem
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
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityStoryPlaybackBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.playback.presentation.service.StoryPlaybackService
import ir.kidzyland.story.view.activity.BaseActivity
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.launch

class StoryPlaybackActivity : BaseActivity() {
    private lateinit var binding: ActivityStoryPlaybackBinding
    private lateinit var controllerFuture: ListenableFuture<MediaController>
    private lateinit var controller: MediaController
    override fun activityName(): String = this.javaClass.simpleName


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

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
                    awaitCancellation()
                } finally {
                    binding.playerView.player = null
                    releaseController()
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


//        updateMediaMetadataUI()
        setController()
    }

    private fun releaseController() {
        MediaController.releaseFuture(controllerFuture)
    }

    private fun updateMediaMetadataUI() {
        if (!::controller.isInitialized || controller.mediaItemCount == 0) {
            findViewById<TextView>(R.id.media_title).text = "waiting_for_metadata"
            findViewById<TextView>(R.id.media_artist).text = ""
            return
        }

        val mediaMetadata = controller.mediaMetadata
        val title: CharSequence = mediaMetadata.title ?: ""

        findViewById<TextView>(R.id.media_title).text = title
        findViewById<TextView>(R.id.media_artist).text = mediaMetadata.artist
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

        val mediaItem = MediaItem.Builder()
            .setUri("https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8")
            .setMimeType(MimeTypes.APPLICATION_M3U8) // optional but recommended
            .build()

        controller.apply {
            setMediaItem(mediaItem)
            prepare()
            play()
        }

//        updateCurrentPlaylistUI()
        updateMediaMetadataUI()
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
                    }
                    if (events.contains(EVENT_TIMELINE_CHANGED)) {
//                        updateCurrentPlaylistUI()
                    }
                    if (events.contains(EVENT_MEDIA_METADATA_CHANGED)) {
                        updateMediaMetadataUI()
                    }
                    if (events.contains(EVENT_MEDIA_ITEM_TRANSITION)) {
                        // Trigger adapter update to change highlight of current item.
//                        mediaItemListAdapter.notifyDataSetChanged()
                    }
                }
            }
        )
    }


    companion object {
        const val TAG = "StoryPlaybackActivity"
        private const val EXTRA_STORY = "story_extra"
        private const val EXTRA_STORY_ID = "story_extra_id"

        fun playStory(context: Context?, story: StoryModel) {
            context?.let {
                val intent = Intent(context, StoryPlaybackActivity::class.java)
                intent.putExtra(EXTRA_STORY, story)
                Log.d(TAG, "playStory: $story")
                it.startActivity(intent)
            }
        }

        fun playStory(context: Context?, entityId: Long) {
            context?.let {
                val intent = Intent(context, StoryPlaybackActivity::class.java)
                intent.putExtra(EXTRA_STORY_ID, entityId)
                it.startActivity(intent)
            }
        }
    }
}

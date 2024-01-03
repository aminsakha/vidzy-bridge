package ir.kidzyland.story.view.activity

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.support.v4.media.MediaBrowserCompat
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaControllerCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import android.text.TextUtils
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewOutlineProvider
import android.view.Window
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DefaultItemAnimator
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.google.android.exoplayer2.ui.TimeBar
import dagger.hilt.android.AndroidEntryPoint
import eightbitlab.com.blurview.RenderScriptBlur
import ir.kidzy.logger.Logger
import ir.kidzygame.slider.model.Slide
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivitySingleStoryBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.util.downloader.DownloadConstants
import ir.kidzyland.story.util.downloader.DownloadForegroundService
import ir.kidzyland.story.util.downloader.TitleDownloadManager
import ir.kidzyland.story.util.messageHandler.MessageEvent
import ir.kidzyland.story.util.services.MediaPlaybackConstants
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_COMMAND_KEY_DOWNLOADED_STORY
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_COMMAND_KEY_ONLINE_STORY
import ir.kidzyland.story.util.services.MediaPlaybackService
import ir.kidzyland.story.view.activity.SingleStoryActivity.TextType.STORY_INFO
import ir.kidzyland.story.view.activity.SingleStoryActivity.TextType.STORY_TEXT
import ir.kidzyland.story.view.adapter.SuggestedStoryAdapter
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.utils.RtlGridLayoutManager
import ir.kidzyland.story.view.utils.extension.createImageUrlFromHash
import ir.kidzyland.story.view.utils.extension.disableKeepScreenOn
import ir.kidzyland.story.view.utils.extension.fade
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.hide
import ir.kidzyland.story.view.utils.extension.htmlToString
import ir.kidzyland.story.view.utils.extension.isFade
import ir.kidzyland.story.view.utils.extension.isMyServiceRunning
import ir.kidzyland.story.view.utils.extension.isVisible
import ir.kidzyland.story.view.utils.extension.keepScreenOn
import ir.kidzyland.story.view.utils.extension.loadStoryImage
import ir.kidzyland.story.view.utils.extension.millisToTimeString
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.utils.extension.start
import ir.kidzyland.story.view.utils.extension.stop
import ir.kidzyland.story.view.utils.extension.unFade
import ir.kidzyland.story.view.widget.Toaster
import ir.kidzyland.story.viewmodel.SingleStoryViewModel
import kotlinx.android.synthetic.main.activity_single_story.btnDownload
import kotlinx.android.synthetic.main.activity_single_story.retryBlurView
import kotlinx.android.synthetic.main.activity_single_story.storiesSlider
import kotlinx.android.synthetic.main.activity_single_story.suggestedStoriesList
import kotlinx.android.synthetic.main.player_control_view.exo_duration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.io.File
import java.util.Timer


@AndroidEntryPoint
class SingleStoryActivity : BaseActivity() {

    private var isPermitToRunTimer: Boolean = true
    private lateinit var binding: ActivitySingleStoryBinding

    companion object {
        private const val EXTRA_STORY = "story_extra"
        private const val EXTRA_STORY_ID = "story_extra_id"
        private const val EXTRA_GUEST_MODE = "story_extra_guest"

        fun playStory(context: Context?, story: StoryModel, guestMode: Boolean = false) {
            context?.let {
                val intent = Intent(context, SingleStoryActivity::class.java)
                intent.putExtra(EXTRA_STORY, story)
                intent.putExtra(EXTRA_GUEST_MODE, guestMode)
                it.startActivity(intent)
            }
        }

        fun playStory(context: Context?, entityId: Long, guestMode: Boolean = false) {
            context?.let {
                val intent = Intent(context, SingleStoryActivity::class.java)
                intent.putExtra(EXTRA_STORY_ID, entityId)
                intent.putExtra(EXTRA_GUEST_MODE, guestMode)
                it.startActivity(intent)
            }
        }
    }


    private val viewModel: SingleStoryViewModel by viewModels()
    private var backedOnce = false
    private var storyHasText = false
    private var storyHasInfo = false
    private var guestMode = false

    var viewTimer = Timer()
    var sliderJob: Job? = null
    var timerJob: Job? = null

    var isPermitToChangePage = true
    var isShowingState = true
    var pageTimer = Timer()
    private val INTERVAL_HIDING_SLIDER: Long = 10000
    private val INTERVAL_UPDATING_SEEKBAR: Long = 5000

    private val mediaBrowserConnectionCallback = MediaBrowserConnectionCallback(this)
    private lateinit var mediaBrowser: MediaBrowserCompat

    private lateinit var mediaController: MediaControllerCompat

    private inner class MediaBrowserConnectionCallback(private val context: Context) :
        MediaBrowserCompat.ConnectionCallback() {
        /**
         * Invoked after [MediaBrowserCompat.connect] when the request has successfully
         * completed.
         */
        override fun onConnected() {
            // Get a MediaController for the MediaSession.
            Log.d("PLAY_BACK", "onConnected method called")
            mediaController = MediaControllerCompat(context, mediaBrowser.sessionToken).apply {
                registerCallback(MediaControllerCallback())
            }
            resetPlayer()
            viewModel.downloadStoryModel.value?.let {
                mediaController.transportControls.playFromMediaId(it.audioFile.toString(), null)
            }
            startTimer()
        }

        /**
         * Invoked when the client is disconnected from the media browser.
         */
        override fun onConnectionSuspended() {
            Log.d("PLAY_BACK", "onConnectionSuspended method called")
        }

        /**
         * Invoked when the connection to the media browser failed.
         */
        override fun onConnectionFailed() {
            Log.d("PLAY_BACK", "onConnectionFailed method called")
        }
    }

    private inner class MediaControllerCallback : MediaControllerCompat.Callback() {

        override fun onPlaybackStateChanged(state: PlaybackStateCompat?) {
            Log.d("PLAY_BACK", "onPlaybackStateChanged method called ----------------> $state")

            binding.exoPlay.setOnClickListener {
                // Since this is a play/pause button, you'll need to test the current state
                // and choose the action accordingly
                if (state?.state == PlaybackStateCompat.STATE_PLAYING) {
                    mediaController.transportControls.pause()
                } else {
                    mediaController.transportControls.play()
                }
            }

            when (state?.state) {
                PlaybackStateCompat.STATE_PLAYING -> {
                    // Update your UI to reflect the new state
                    binding.exoPlay.setImageResource(R.drawable.ic_pause_story)
                    viewModel.storyIsLoading.value = false
                }

                PlaybackStateCompat.STATE_PAUSED -> {
                    // Update your UI to reflect the new state
                    binding.exoPlay.setImageResource(R.drawable.ic_play_button)

                }

                PlaybackStateCompat.STATE_STOPPED -> {
                    // Update your UI to reflect the new state
                    binding.exoPlay.setImageResource(R.drawable.ic_play_button)
                }

                PlaybackStateCompat.STATE_BUFFERING -> {
                    binding.exoPlay.setImageResource(R.drawable.ic_play_music)
                }
//
//                PlaybackStateCompat.STATE_CONNECTING -> {
//                    TODO()
//                }
//
//                PlaybackStateCompat.STATE_ERROR -> {
//                    TODO()
//                }
//
//                PlaybackStateCompat.STATE_FAST_FORWARDING -> {
//                    TODO()
//                }
//
//                PlaybackStateCompat.STATE_NONE -> {
//                    TODO()
//                }
//
//                PlaybackStateCompat.STATE_REWINDING -> {
//                    TODO()
//                }
//
//                PlaybackStateCompat.STATE_SKIPPING_TO_NEXT -> {
//                    TODO()
//                }
//
//                PlaybackStateCompat.STATE_SKIPPING_TO_PREVIOUS -> {
//                    TODO()
//                }
//
//                PlaybackStateCompat.STATE_SKIPPING_TO_QUEUE_ITEM -> {
//                    TODO()
//                }
            }

        }

        override fun onMetadataChanged(metadata: MediaMetadataCompat?) {
            // When ExoPlayer stops we will receive a callback with "empty" metadata. This is a
            // metadata object which has been instantiated with default values. The default value
            // for media ID is null so we assume that if this value is null we are not playing
            // anything.
//            nowPlaying.postValue(
//                if (metadata?.id == null) {
//                    NOTHING_PLAYING
//                } else {
//                    metadata
//                }
//            )
            Log.d("PLAY_BACK", "onMetadataChanged method called")

        }

        override fun onQueueChanged(queue: MutableList<MediaSessionCompat.QueueItem>?) {
            Log.d("PLAY_BACK", "onQueueChanged method called")
        }

        override fun onSessionEvent(event: String?, extras: Bundle?) {
            super.onSessionEvent(event, extras)
            when (event) {
//                NETWORK_FAILURE -> networkFailure.postValue(true)
            }
            Log.d("PLAY_BACK", "onSessionEvent method called $event ----  ${extras.toString()}")

        }

        /**
         * Normally if a [MediaBrowserServiceCompat] drops its connection the callback comes via
         * [MediaControllerCompat.Callback] (here). But since other connection status events
         * are sent to [MediaBrowserCompat.ConnectionCallback], we catch the disconnect here and
         * send it on to the other callback.
         */
        override fun onSessionDestroyed() {
            mediaBrowserConnectionCallback.onConnectionSuspended()
            Log.d("PLAY_BACK", "onSessionDestroyed method called")

        }
    }

    // Create the timer flow
    val timer = (0..Int.MAX_VALUE)
        .asSequence()
        .asFlow()
        .onEach { delay(1_000) } // specify delay

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        canPlayStory()
        binding = ActivitySingleStoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        mediaBrowser = MediaBrowserCompat(
            this,
            ComponentName(this, MediaPlaybackService::class.java),
            mediaBrowserConnectionCallback, null
        ).apply {
            connect()
        }

        handleIntentData()
        initObservers()
    }

    override fun onBackPressed() {
        if (binding.storyTextParent.isVisible())
            animateStoryTextParent()
        else
            if (!backedOnce && viewModel.isSuggestedStoriesLoaded()) {
                viewModel.showSuggested()
                Toaster.message(this, getString(R.string.play_story_exit_description))
                backedOnce = true
            } else {
                showMainActivity()
            }
    }

    private fun canPlayStory() {
        if (!viewModel.canPlayStory()) {
            showLoginActivity(true, finish = true)
        }
    }

    private fun handleIntentData() {
        // get story data from intent
        intent?.extras?.apply {
            if (containsKey(EXTRA_GUEST_MODE))
                guestMode = getBoolean(EXTRA_GUEST_MODE)

            if (containsKey(EXTRA_STORY)) {
                viewModel.setStory(getParcelable(EXTRA_STORY)!!)
            } else if (containsKey(EXTRA_STORY_ID)) {
                viewModel.getOneStory(getLong(EXTRA_STORY_ID))
            }
        }
    }

    private fun resetPlayer(isSuggestedStory: Boolean) {

        if (mediaBrowser.isConnected) {

            if (isSuggestedStory) {
                reset()
            } else {
                mediaController.metadata?.let { metadata ->
                    metadata.description?.let { description ->
                        description.title?.let { title ->
                            if (title != viewModel.story.value!!.persianName) {
                                reset()
                            } else {
                                durationIsSet = false
                                viewModel.storyDuration.value = 0
                            }
                        }
                    }
                }
            }
        }
    }

    private fun reset() {
        mediaController.transportControls.seekTo(0)
        mediaController.transportControls.stop()
        binding.exoDuration.text = "00:00"
        binding.exoPosition.text = "00:00"
        durationIsSet = false
        viewModel.storyDuration.value = 0
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)

    }


    private fun initViews() {

        binding.apply {
            blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
            blurView.clipToOutline = true
            blurView.setupWith(playerParent)
                .setBlurAlgorithm(RenderScriptBlur(this@SingleStoryActivity))
                .setBlurRadius(20f)
                .setBlurAutoUpdate(true)

            retryBlurView.outlineProvider = ViewOutlineProvider.BACKGROUND
            retryBlurView.clipToOutline = true
            retryBlurView.setupWith(retryBlurView)
                .setBlurAlgorithm(RenderScriptBlur(this@SingleStoryActivity))
                .setBlurRadius(20f)
                .setBlurAutoUpdate(true)

            blurView.setOnClickListener() {
                toggleShowingPlayMode(!isShowingState)
                if (isShowingState) {
                    createDelayForHidingSlider()
                }
            }

            storyTextParent.setOnClickListener() {
                toggleShowingPlayMode(true)
                createDelayForHidingSlider()
            }
            storyText.setOnClickListener() {
                toggleShowingPlayMode(true)
                createDelayForHidingSlider()
            }


            // set image to background
            val picture = viewModel.storyModel.previewImage
            if (!picture.isNullOrEmpty()) {
                binding.storyImage.loadStoryImage(createImageUrlFromHash(picture))
            }

            val displayWidth = resources.displayMetrics.widthPixels
            val paddingPix = (displayWidth / 3)
            storiesSlider.setSlidePadding(paddingPix / 2)

            val width = resources.displayMetrics.widthPixels - paddingPix
            val height = (width / 18) * 9

            val params = storiesSlider.layoutParams
            params.height = height
            storiesSlider.layoutParams = params

            storyTitle.text = viewModel.getStoryTitle()

            btnStoryText.setStoryClickListener {
                showTextLayer(STORY_TEXT)
            }

            btnStoryInfo.setStoryClickListener {
                showTextLayer(STORY_INFO)
            }

            storyText.movementMethod = ScrollingMovementMethod()

            btnBack.setStoryClickListener {
                onBackPressed()
            }

            btnDownload.setStoryClickListener {
                Log.d("DOWNLOAD", "download btn clicked ")
                val isServiceRunning = applicationContext.isMyServiceRunning(
                    DownloadForegroundService::class.java
                )
                viewModel.downloadStory(isServiceRunning)
            }

            storiesSlider.setOnPageChanged {

                if (viewModel.isUserSlides)
                    viewModel.updateUserSliderTimerWaitingCount()
                else
                    viewModel.isUserSlides = true

                viewModel.calculateNextSlideTime(currentPlayerPosition)
            }

            if (!guestMode) {
                val rowCount = 5
                val layoutManager = RtlGridLayoutManager(this@SingleStoryActivity, rowCount)
                suggestedStoriesList.layoutManager = layoutManager
                suggestedStoriesList.itemAnimator = DefaultItemAnimator()
                suggestedStoriesList.setHasFixedSize(true)
                val itemWidth =
                    (windowManager.defaultDisplay.width - rowCount * 2 * resources.getDimensionPixelSize(
                        R.dimen.margin_padding_small
                    ) - resources.getDimensionPixelOffset(
                        R.dimen.margin_padding_xxxLarge
                    ) - resources.getDimensionPixelOffset(
                        R.dimen.margin_padding_xxLarge
                    )) / rowCount
                suggestedStoriesList.adapter =
                    SuggestedStoryAdapter(itemWidth, arrayListOf(), onClick = { story ->
                        resetPlayer(true)
                        hideSuggestedStories()
                        toggleShowingPlayMode(true)
                        removeSystemUi(window)
                        viewModel.clickOnSuggestedStoryEvent(
                            story.entityId,
                            story.persianName.toString()
                        )
                        viewModel.sendUserStoryInfo(exo_duration.text.toString())
                        viewModel.setStory(story)
                        viewModel.getStory()
                    })
            }

            storiesSlider.setItemClickListener { adapterView, view, i, l ->
                toggleShowingPlayMode(!isShowingState)
                if (isShowingState) {
                    createDelayForHidingSlider()
                }
            }

            storiesSlider.setOnViewPagerClicked {
                toggleShowingPlayMode(!isShowingState)
                if (isShowingState) {
                    createDelayForHidingSlider()
                }
            }
        }

        binding.exoProgress.addListener(object : TimeBar.OnScrubListener {
            override fun onScrubMove(timeBar: TimeBar, position: Long) {
                // User is changing the seek position
            }

            override fun onScrubStart(timeBar: TimeBar, position: Long) {
                // User has started seeking
                updatePlayerPosition(position)
            }

            override fun onScrubStop(timeBar: TimeBar, position: Long, canceled: Boolean) {
                // User has finished seeking
                updatePlayerPosition(position)
            }
        })
    }

    var selecTedType: TextType? = null
    private fun showTextLayer(textType: TextType) {

        checkAlignment(textType)

        if (binding.storyTextParent.isVisible() && selecTedType == textType) {
            animateStoryTextParent()
            toggleShowingPlayMode(true)
            createDelayForHidingSlider()

            selecTedType = null

        } else if (binding.storyTextParent.isVisible()) {
            when (textType) {
                STORY_INFO -> {
                    if (!TextUtils.isEmpty(viewModel.getStoryInfo())) {

                        Log.d("INFO_TEXT", viewModel.getStoryInfo())

                        viewModel.getStoryInfo().let { info ->
                            binding.storyText.text = info
                        }
                    }
                }

                STORY_TEXT -> {
                    if (!TextUtils.isEmpty(viewModel.getStoryText())) {
                        viewModel.getStoryText()?.let { text ->
                            binding.storyText.text = text.htmlToString()
                        }
                    }
                }
            }

            selecTedType = textType

        } else {
            animateStoryTextParent()
            toggleShowingPlayMode(true)
            createDelayForHidingSlider()

            when (textType) {
                STORY_INFO -> {
                    if (!TextUtils.isEmpty(viewModel.getStoryInfo())) {
                        viewModel.getStoryInfo().let { info ->
                            binding.storyText.text = info
                        }
                    }
                }

                STORY_TEXT -> {
                    if (!TextUtils.isEmpty(viewModel.getStoryText())) {
                        viewModel.getStoryText()?.let { text ->
                            binding.storyText.text = text.htmlToString()
                        }
                    }
                }
            }
            selecTedType = textType
        }
    }

    private fun downloadAndSaveStory() {

        viewModel.saveStoryModel()

        val downloadIntent =
            Intent(
                this@SingleStoryActivity,
                DownloadForegroundService::class.java
            )

        downloadIntent.putExtra(
            DownloadConstants.DOWNLOAD_COMMAND_KEY,
            DownloadConstants.DOWNLOAD_COMMAND_START
        )
        downloadIntent.putExtra(
            DownloadConstants.DOWNLOAD_STORY_MODEL_KEY,
            viewModel.storyModel
        )

        downloadIntent.putExtra(
            DownloadConstants.DOWNLOAD_STORY_MODEL_DOWNLOAD_SIZE,
            viewModel.downloadSize
        )
        downloadIntent.putExtra(
            DownloadConstants.DOWNLOAD_STORY_MODEL_download_Link,
            viewModel.downloadLinkLiveData.value
        )
        downloadIntent.putExtra(
            DownloadConstants.DOWNLOAD_STORY_MODEL_DOWNLOADED_BYTES,
            0L
        )

        ContextCompat.startForegroundService(
            this@SingleStoryActivity,
            downloadIntent
        )
    }

    private fun playStoryInBackground(
        storyType: String,
        entityId: Long,
        link: String,
        size: Long
    ) {
        resetPlayer(false)

        viewModel.sendPlayStoryEvent()
        viewModel.sendPlayStoryPerSSOIDEvent()

        val playStoryInBackgroundIntent =
            Intent(
                this@SingleStoryActivity,
                MediaPlaybackService::class.java
            )
        playStoryInBackgroundIntent.putExtra(
            MediaPlaybackConstants.PLAYBACK_COMMAND_KEY,
            storyType
        )
        playStoryInBackgroundIntent.putExtra(
            MediaPlaybackConstants.PLAYBACK_STORY_ENTITY_ID,
            entityId
        )
        playStoryInBackgroundIntent.putExtra(
            MediaPlaybackConstants.PLAYBACK_STORY_MODEL_SIZE,
            size
        )
        playStoryInBackgroundIntent.putExtra(
            MediaPlaybackConstants.PLAYBACK_STORY_MODEL_Link,
            link
        )

        playStoryInBackgroundIntent.putExtra(
            MediaPlaybackConstants.PLAYBACK_STORY_NAME,
            viewModel.story.value?.persianName
        )
        playStoryInBackgroundIntent.putExtra(
            MediaPlaybackConstants.PLAYBACK_STORY_NARRATOR,
            viewModel.story.value?.narrators
        )

        playStoryInBackgroundIntent.putExtra(
            MediaPlaybackConstants.PLAYBACK_STORY_COVER_IMAGE_URL,
            BuildConfig.IMAGE_BASE_URL + viewModel.getStoryImage()
        )

        ContextCompat.startForegroundService(
            this@SingleStoryActivity,
            playStoryInBackgroundIntent
        )
    }

    private fun animateStoryTextParent() {
        if (binding.storyTextParent.isFade()) {
            binding.storyTextParent.show()
            binding.storiesSlider.fade()
            suggestedStoriesList.gone()
            YoYo.with(Techniques.FadeInUp).duration(500).playOn(binding.storyTextParent)
        } else {
            YoYo.with(Techniques.FadeOutDown).duration(500).playOn(binding.storyTextParent)
            binding.storyTextParent.gone()
            if (!viewModel.suggestedIsShow)
                binding.storiesSlider.unFade()
            else
                binding.suggestedStoriesList.show()
        }
    }

    private fun hideStoryTextParent() {
        if (binding.storyTextParent.isVisible()) {
            YoYo.with(Techniques.FadeOutDown).duration(500).playOn(binding.storyTextParent)
            binding.storyTextParent.gone()
        }
    }

    private fun setStory(story: StoryModel?) {
        story?.let {
            createDelayForHidingSlider()
            backedOnce = false
            viewModel.updateStory(it)
            binding.storyTitle.text = viewModel.getStoryTitle()

            // set image to background
            val picture = viewModel.storyModel.previewImage
            if (!picture.isNullOrEmpty()) {
                binding.storyImage.loadStoryImage(createImageUrlFromHash(picture))
            }

            if (!viewModel.getStorySlides().isNullOrEmpty()) {
                viewModel.getStorySlides()?.let { slides ->
                    binding.storiesSlider.removeAllViews()
                    binding.storiesSlider.addSlides(slides.map { imageHash ->
                        Slide(createImageUrlFromHash(imageHash))
                    })

                    YoYo.with(Techniques.ZoomIn).duration(1000).delay(0)
                        .playOn(binding.storiesSlider)
                    binding.storiesSlider.unFade()
                }

                if (storiesSlider.slideCount > 1) {
                    viewModel.hasSliderMoreThanOneSlide = true

                } else {
                    viewModel.hasSliderMoreThanOneSlide = false
                    return@let
                }

                if (viewModel.getStorySlidersTime() != null && !viewModel.getStorySlidersTime()!![0].isNullOrEmpty()) {                 // check slider Images have time

                    viewModel.getStorySlidersTime()?.let { times ->

                        viewModel.sliderItemsStartTimes = times.map { timeMillis ->
                            try {
                                timeMillis.toInt()
                            } catch (e: java.lang.Exception) {
                                0
                            }
                        }.sorted().toMutableList()

                        viewModel.sliderItemsStartTimes!![0] = 0
                    }
                    return@let
                }

            } else
            // slider has no slide and use cover image
                viewModel.getStoryImage()?.let { image ->
                    val imageList = listOf(image)
                    binding.storiesSlider.removeAllViews()
                    binding.storiesSlider.addSlides(imageList.map {
                        Slide(createImageUrlFromHash(image))
                    })
                    YoYo.with(Techniques.ZoomIn).duration(1000).delay(0)
                        .playOn(binding.storiesSlider)
                    binding.storiesSlider.unFade()
                }
        }
        removeSystemUi(window)
    }

    private fun evaluateSlidesStartTimes(duration: Int, slideCount: Int): ArrayList<Int> {
        val list = arrayListOf<Int>()
        val chunk = duration / slideCount
        for (c in 0 until slideCount) {
            list.add(c * chunk)
        }
        return list
    }

    /**
     * find that text is persian or english
     * will check title first char
     */
    private fun checkAlignment(textType: TextType) {

        if (viewModel.getStoryTitle().isNotEmpty()
            && ((viewModel.getStoryTitle()[0].toInt() in 65..90)
                    || (viewModel.getStoryTitle()[0].toInt() in 97..122))
            && textType == STORY_TEXT
        )
            binding.storyText.gravity = Gravity.LEFT
        else
            binding.storyText.gravity = Gravity.RIGHT
    }

    private fun hideSystemUi() {
//        binding.storyView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LOW_PROFILE
//                or View.SYSTEM_UI_FLAG_FULLSCREEN
//                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
//                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
//                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
//                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION)
    }

    /**
     * Observers
     */
    private fun initObservers() {

        viewModel.showDownloadDialog.observe(this) { show ->
            if (show) {
                DialogManager.showConfirmationDialogNewDesign(
                    this@SingleStoryActivity,
                    resources.getString(R.string.want_to_download_story),
                    onPositive = {

                        viewModel.startDownloadEvent()

                        val titleDownloadManager =
                            TitleDownloadManager(this@SingleStoryActivity)
                        val audioUrl: String =
                            BuildConfig.STORY_BASE_URL + viewModel.getStoryAudioTitle()
                        titleDownloadManager.downloadTitle(audioUrl,
                            viewModel.getStoryAudioTitle(),
                            object : TitleDownloadManager.DownloadListener {
                                override fun onDownloadComplete(file: File) {
                                    Log.d("DOWNLOAD", "Title download completed")
                                    downloadAndSaveStory()
                                }

                                override fun onDownloadFailed(errorMessage: String?) {
                                    Log.d("DOWNLOAD", "File download failed")

                                }
                            })
                    },
                    onNegative = {},
                    true
                )
            }
        }

        viewModel.showDownloadLimitToast.observe(this) { freeDownloadLimitCount ->
            viewModel.messageEvent.value = MessageEvent(
                getString(
                    R.string.more_than_allowed_download_count,
                    freeDownloadLimitCount.toString()
                )
            )
        }

        viewModel.downloadStoryModel.observe(this) {
            it?.let {
                playStoryInBackground(
                    PLAYBACK_COMMAND_KEY_DOWNLOADED_STORY,
                    it.entityId,
                    it.audioFile!!,
                    0
                )
            }
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

        viewModel.registerError.observe(this) { registerError ->
            if (registerError) {
                retryBlurView.setOnClickListener {
                    viewModel.registerStory(
                        entityId = viewModel.storyModel.entityId,
                        viewModel.resetPlayer
                    )
                }
                retryBlurView.show()
            } else {
                retryBlurView.gone()
            }
        }

        viewModel.getStoryError.observe(this) { registerError ->
            if (registerError) {
                retryBlurView.setOnClickListener {
                    viewModel.getStory()
                }
                retryBlurView.show()
            } else {
                retryBlurView.gone()
            }
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            messageEvent.showToast(this)
        }

        viewModel.storyIsLoading.observe(this) { isLoading ->
            Logger.d("Story is Loading")
            if (isLoading)
                binding.loading.start()
            else {
                binding.loading.stop()
                removeSystemUi(window)
            }
        }

        viewModel.slideIsLoading.observe(this) { isLoading ->
            if (isLoading)
                binding.loading.start()
            else {
                binding.loading.stop()
                removeSystemUi(window)
            }
        }

        viewModel.loading.observe(this) { isLoading ->
            if (isLoading)
                binding.loading.start()
            else {
                binding.loading.stop()
                removeSystemUi(window)
            }
        }

        viewModel.showSuggestedView.observe(this) { isShow ->
            if (isShow && !guestMode) {
                binding.suggestedStoriesList.adapter?.let {
                    if (viewModel.isSuggestedStoriesLoaded()) {
                        (it as SuggestedStoryAdapter).clear()
                        it.addAll(viewModel.suggestedStories)
                    }
                }
                hideStoryTextParent()
                showSuggestedStories()
            }
        }

        viewModel.storyIsPlaying.observe(this) { isPlaying ->
            Logger.d("Story is Playing : $isPlaying")
            if (isPlaying) {
                if (!guestMode)
                    hideSuggestedStories()
                keepScreenOn()
                createDelayForHidingSlider()
            } else {
                disableKeepScreenOn()
            }
        }

        viewModel.story.observe(this) {
            initViews()
            setStory(it)
        }

        viewModel.storyDuration.observe(this) {
            if (it > 0 && storiesSlider.slideCount > 1 && viewModel.sliderItemsStartTimes == null) {
                viewModel.sliderItemsStartTimes =
                    evaluateSlidesStartTimes((it / 1000).toInt(), storiesSlider.slideCount)
                viewModel.calculateNextSlideTime(0)
            }
        }

        viewModel.downloadLinkLiveData.observe(this) {
            if (it.isNullOrEmpty()) btnDownload.hide()
            else if (!guestMode) btnDownload.show()
        }

        viewModel.downloadSizeLiveData.observe(this) {
            playStoryInBackground(
                PLAYBACK_COMMAND_KEY_ONLINE_STORY,
                viewModel.storyModel.entityId,
                viewModel.downloadLinkLiveData.value!!,
                it
            )
        }

        viewModel.showTextIcon.observe(this) { showTextIcon ->
            storyHasText = showTextIcon
            if (showTextIcon) binding.btnStoryText.show() else binding.btnStoryText.hide()
        }

        viewModel.showInfoIcon.observe(this) { showInfoIcon ->
            storyHasInfo = showInfoIcon
            if (showInfoIcon) binding.btnStoryInfo.show() else binding.btnStoryInfo.gone()
        }
    }

    private fun showSuggestedStories() {
        viewModel.suggestedIsShow = true
        try {
            if (binding.suggestedStoriesList.isFade() && !binding.suggestedStoriesList.isVisible() && viewModel.isSuggestedStoriesLoaded()) {
                binding.suggestedStoriesList.show()
                binding.storiesSlider.fade()
                YoYo.with(Techniques.FadeInUp).duration(500).playOn(binding.suggestedStoriesList)
            }
        } catch (e: Exception) {
        }
        removeSystemUi(window)
    }

    private fun hideSuggestedStories() {
        viewModel.suggestedIsShow = false
        try {
            if (binding.suggestedStoriesList.isVisible()) {
                YoYo.with(Techniques.FadeOutDown).duration(500).playOn(binding.suggestedStoriesList)
                binding.suggestedStoriesList.gone()
                binding.storiesSlider.unFade()
            }
        } catch (e: Exception) {
        }
    }

    override fun onStart() {
        super.onStart()
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            delay(100)
            MusicManager.getInstance().pauseMusic()
        }
        hideSystemUi()
        if (viewModel.storyModelIsInitialized() && !viewModel.storyIsInitialized()) {
            viewModel.getStory()
        }
        if (mediaBrowser.isConnected)
            startTimer()
    }

    override fun onPause() {
        super.onPause()
        timerJob?.cancel()
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaBrowser.disconnect()
    }

    private fun initializeSliderItemsStartTimes(duration: Long) {
        if (duration > 0 && storiesSlider.slideCount > 1 && viewModel.sliderItemsStartTimes == null) {
            viewModel.sliderItemsStartTimes =
                evaluateSlidesStartTimes((duration / 1000).toInt(), storiesSlider.slideCount)
            viewModel.calculateNextSlideTime(0)
            Log.d("SLIDERR", "initializeSliderItemsStartTimes ------>duration: $duration ")

        }
    }


    private var lastPlayerPosition = 0
    private var currentPlayerPosition = 0
    private var durationIsSet = false

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = CoroutineScope(Dispatchers.Main).launch {
            timer.collect {

                if (mediaBrowser.isConnected) {

                    currentPlayerPosition = (mediaController.playbackState.position / 1000).toInt()
                    Log.d("PLAYS_TATE", "currentPlayerPosition: $currentPlayerPosition ")

                    if (!durationIsSet) {
                        Log.d("PLAYS_TATE", "duration: $durationIsSet ")

                        mediaController.metadata?.let {
                            it.getLong(
                                MediaMetadataCompat.METADATA_KEY_DURATION
                            ).let { duration ->
                                Log.d("PLAYS_TATE", "duration: $duration ")

                                if (duration > 0) {
                                    binding.exoDuration.text = duration.millisToTimeString()
                                    binding.exoProgress.setDuration(duration)
                                    viewModel.storyDuration.value = duration
                                    durationIsSet = true
                                    initializeSliderItemsStartTimes(duration)
                                }
                            }
                        }

                    } else {
                        binding.exoPosition.text =
                            mediaController.playbackState.position.millisToTimeString()
                        binding.exoProgress.setBufferedPosition(mediaController.playbackState.bufferedPosition)
                        binding.exoProgress.setPosition(mediaController.playbackState.position)

                        if (!viewModel.getStorySlides()
                                .isNullOrEmpty() && viewModel.getStorySlides()?.size!! > 1
                        ) {
                            // check if seekbar changed mannualy
                            if (Math.abs(currentPlayerPosition - lastPlayerPosition) > 3) {
                                viewModel.calculateNextSlideTime(currentPlayerPosition)
                                viewModel.userSlideChangeTimer = 0
                            }

                            lastPlayerPosition = currentPlayerPosition

                            if (viewModel.userSlideChangeTimer > 0) {
                                if (viewModel.userSlideChangeTimer == 1) {
                                    viewModel.sendUserChangedStorySliderEvent()
                                    viewModel.calculateNextSlideTime(currentPlayerPosition)
                                }
                                viewModel.userSlideChangeTimer--
                                return@collect
                            }

                            if (storiesSlider.getCurrentPosition() != viewModel.currentCalculatedPageNumber) {

                                viewModel.isUserSlides = false
                                storiesSlider.slide(viewModel.currentCalculatedPageNumber)
                                return@collect
                            }

                            if (lastPlayerPosition >= (viewModel.nextSlideTime)) {
                                viewModel.isUserSlides = false
                                viewModel.currentCalculatedPageNumber =
                                    viewModel.nextCalculatedPageNumber
                                storiesSlider.slide(viewModel.nextCalculatedPageNumber)
                            }
                        }
                    }

                } else {
                    lastPlayerPosition = 0
                    currentPlayerPosition = 0
                }
            }
        }
    }


    private fun updatePlayerPosition(position: Long) {
        if (durationIsSet) {
            mediaController.transportControls.seekTo(position)
            viewModel.userSlideChangeTimer = 0
        }
    }

    fun toggleShowingPlayMode(show: Boolean) {
        resizeSlider(binding.storiesSlider, show)
        if (show) {
            isShowingState = true
            binding.btnBack.show()
            binding.controlLayout.show()
            binding.storyTitle.show()
            binding.backGroundBottom.show()
            binding.backGroundTop.show()
            if (storyHasText) {
                binding.btnStoryText.show()
            }
            if (storyHasInfo) {
                binding.btnStoryInfo.show()
            }
            if (viewModel.isDownloadReady() && !guestMode) {
                binding.btnDownload.show()
            }
        } else {
            isShowingState = false
            binding.btnBack.gone()
            binding.controlLayout.gone()
            binding.storyTitle.gone()
            binding.backGroundBottom.gone()
            binding.backGroundTop.gone()
            if (viewModel.isDownloadReady() && !guestMode) {
                binding.btnDownload.gone()
            }
            if (storyHasText) {
                binding.btnStoryText.hide()
            }

            if (storyHasInfo) {
                binding.btnStoryInfo.gone()
            }
        }
        removeSystemUi(window)
    }

    fun removeSystemUi(window: Window) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    // resize slider view
    private fun resizeSlider(view: View, showState: Boolean) {
        var scaleX = 1.2f
        var scaleY = 1.2f
        if (showState) {
            scaleX = 1f
            scaleY = 1f
        }
        // Set the pivot point to the center of the view
        view.pivotX = view.width / 2f
        view.pivotY = view.height / 2f
        view.animate().scaleX(scaleX).scaleY(scaleY)
    }

    //preventing player seekbar from lagging after INTERVAL_UPDATING_SEEKBAR seconds
//    private fun updateSeekBarPlayer() {
//        lifecycleScope.launch() {
//            delay(INTERVAL_UPDATING_SEEKBAR)
//
////            binding.storyView.setShowMultiWindowTimeBar(false)
//            updateSeekBarPlayer()
//        }
//    }

    // create delay for hiding slider after INTERVAL_HIDING_SLIDER seconds
    private fun createDelayForHidingSlider() {
        if (isPermitToRunTimer) {
            isPermitToRunTimer = false
            sliderJob = lifecycleScope.launch {
                delay(INTERVAL_HIDING_SLIDER)
                isPermitToRunTimer = true
                // do your work
                toggleShowingPlayMode(false)
            }
        } else {
            sliderJob?.cancel()
            isPermitToRunTimer = true
            createDelayForHidingSlider()
        }
    }

    private inner class MediaBrowserConnectionCallback(private val context: Context) :
        MediaBrowserCompat.ConnectionCallback() {
        /**
         * Invoked after [MediaBrowserCompat.connect] when the request has successfully
         * completed.
         */
        override fun onConnected() {
            // Get a MediaController for the MediaSession.
            Log.d("PLAY_BACK", "onConnected method called")
            mediaController = MediaControllerCompat(context, mediaBrowser.sessionToken).apply {
                registerCallback(MediaControllerCallback())
            }
            viewModel.downloadStoryModel.value?.let {
                mediaController.transportControls.playFromMediaId(it.audioFile.toString(), null)
            }
            startTimer()
        }

        /**
         * Invoked when the client is disconnected from the media browser.
         */
        override fun onConnectionSuspended() {
            Log.d("PLAY_BACK", "onConnectionSuspended method called")
        }

        /**
         * Invoked when the connection to the media browser failed.
         */
        override fun onConnectionFailed() {
            Log.d("PLAY_BACK", "onConnectionFailed method called")
        }
    }

    private inner class MediaControllerCallback : MediaControllerCompat.Callback() {

        override fun onPlaybackStateChanged(state: PlaybackStateCompat?) {
            Log.d("PLAY_BACK", "onPlaybackStateChanged method called ----------------> $state")

            binding.exoPlay.setOnClickListener {
                // Since this is a play/pause button, you'll need to test the current state
                // and choose the action accordingly
                if (state?.state == PlaybackStateCompat.STATE_PLAYING) {
                    mediaController.transportControls.pause()
                } else {
                    mediaController.transportControls.play()
                }
            }

            when (state?.state) {
                PlaybackStateCompat.STATE_PLAYING -> {
                    // Update your UI to reflect the new state
                    binding.exoPlay.setImageResource(R.drawable.ic_pause_story)
                    viewModel.storyIsLoading.value = false
                }

                PlaybackStateCompat.STATE_PAUSED -> {
                    // Update your UI to reflect the new state
                    binding.exoPlay.setImageResource(R.drawable.ic_play_button)

                }

                PlaybackStateCompat.STATE_STOPPED -> {
                    // Update your UI to reflect the new state
                    binding.exoPlay.setImageResource(R.drawable.ic_play_button)
                }

                PlaybackStateCompat.STATE_BUFFERING -> {
                    binding.exoPlay.setImageResource(R.drawable.ic_pause_story)
                }
            }

        }

        override fun onMetadataChanged(metadata: MediaMetadataCompat?) {
            // When ExoPlayer stops we will receive a callback with "empty" metadata. This is a
            // metadata object which has been instantiated with default values. The default value
            // for media ID is null so we assume that if this value is null we are not playing
            // anything.
//            nowPlaying.postValue(
//                if (metadata?.id == null) {
//                    NOTHING_PLAYING
//                } else {
//                    metadata
//                }
//            )
            Log.d("PLAY_BACK", "onMetadataChanged method called")

        }

        override fun onQueueChanged(queue: MutableList<MediaSessionCompat.QueueItem>?) {
            Log.d("PLAY_BACK", "onQueueChanged method called")
        }

        override fun onSessionEvent(event: String?, extras: Bundle?) {
            super.onSessionEvent(event, extras)
            when (event) {
//                NETWORK_FAILURE -> networkFailure.postValue(true)
            }
            Log.d("PLAY_BACK", "onSessionEvent method called $event ----  ${extras.toString()}")

        }

        /**
         * Normally if a [MediaBrowserServiceCompat] drops its connection the callback comes via
         * [MediaControllerCompat.Callback] (here). But since other connection status events
         * are sent to [MediaBrowserCompat.ConnectionCallback], we catch the disconnect here and
         * send it on to the other callback.
         */
        override fun onSessionDestroyed() {
            mediaBrowserConnectionCallback.onConnectionSuspended()
            Log.d("PLAY_BACK", "onSessionDestroyed method called")

        }
    }

    enum class TextType {
        STORY_INFO,
        STORY_TEXT
    }
}
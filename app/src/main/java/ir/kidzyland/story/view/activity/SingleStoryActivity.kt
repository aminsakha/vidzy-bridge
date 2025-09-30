package ir.kidzyland.story.view.activity

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.support.v4.media.MediaBrowserCompat
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaControllerCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.View
import android.view.Window
import android.view.WindowManager
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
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
import ir.kidzy.logger.Logger
import ir.kidzygame.slider.model.Slide
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivitySingleStoryBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.util.downloader.DownloadConstants
import ir.kidzyland.story.util.downloader.DownloadForegroundService
import ir.kidzyland.story.util.services.MediaPlaybackConstants.EXTRA_ENTITY_ID
import ir.kidzyland.story.util.services.MediaPlaybackConstants.META_DATA_KEY
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_COMMAND_KEY
import ir.kidzyland.story.util.services.MediaPlaybackService
import ir.kidzyland.story.util.services.StoryType
import ir.kidzyland.story.view.activity.SingleStoryActivity.TextType.STORY_INFO
import ir.kidzyland.story.view.activity.SingleStoryActivity.TextType.STORY_TEXT
import ir.kidzyland.story.view.adapter.SuggestedStoryAdapter
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.utils.RtlGridLayoutManager
import ir.kidzyland.story.view.utils.extension.applyBlur
import ir.kidzyland.story.view.utils.extension.changeState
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
import ir.kidzyland.story.view.utils.extension.unFade
import ir.kidzyland.story.view.widget.Toaster
import ir.kidzyland.story.viewmodel.SingleStoryViewModel
import ir.kidzyland.story.viewmodel.SingleStoryViewModel.Companion.downloadStartTime
import ir.kidzyland.story.viewmodel.SingleStoryViewModel.Companion.storyRegisterStartTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SingleStoryActivity : BaseActivity() {
    override fun activityName(): String = "SingleStoryActivity"

    private var isPermitToRunTimer: Boolean = true
    private lateinit var binding: ActivitySingleStoryBinding

    companion object {
        private const val EXTRA_STORY = "story_extra"
        private const val EXTRA_STORY_ID = "story_extra_id"

        var isFirstPlay = true

        fun playStory(context: Context?, story: StoryModel) {
            context?.let {
                val intent = Intent(context, SingleStoryActivity::class.java)
                intent.putExtra(EXTRA_STORY, story)
                it.startActivity(intent)
            }
        }

        fun playStory(context: Context?, entityId: Long) {
            context?.let {
                val intent = Intent(context, SingleStoryActivity::class.java)
                intent.putExtra(EXTRA_STORY_ID, entityId)
                it.startActivity(intent)
            }
        }
    }

    private val viewModel: SingleStoryViewModel by viewModels()
    private var storyHasText = false
    private var storyHasInfo = false

    private var sliderJob: Job? = null
    private var playerTimerJob: Job? = null

    private var isShowingState = true
    private val INTERVAL_HIDING_SLIDER: Long = 10000

    private val mediaBrowserConnectionCallback = MediaBrowserConnectionCallback(this)
    private lateinit var mediaBrowser: MediaBrowserCompat
    private lateinit var mediaControllerCompat: MediaControllerCompat

    private val INTERVAL_FORWARD_BACKWARD = 10000

    enum class TextType {
        STORY_INFO,
        STORY_TEXT
    }


    // Create the timer flow
    val playerTimer = (0..Int.MAX_VALUE)
        .asSequence()
        .asFlow()
        .onEach { delay(1_000) } // specify delay

    // متغیر برای ذخیره موقعیت هنگام خطا
    private var retryPosition: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySingleStoryBinding.inflate(layoutInflater)
        setContentView(binding.root)


        initMediaBrowserCompat()
        handleIntentData()
        initObservers()

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    handleBackPressed()
                }
            }
        )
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

        viewModel.handleOnResumeStory()


        if (mediaBrowser.isConnected) {
            startPlayerTimerJob()
        }

        viewModel.sendScreenViewEvent(activityName())
    }

    override fun onPause() {
        super.onPause()
        playerTimerJob?.cancel()
        viewModel.sendPlayerWentBackgroundEvent()
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaBrowser.disconnect()
    }

    private fun initViews() = with(binding) {

        blurView.applyBlur(this@SingleStoryActivity, root)
        retryBlurView.applyBlur(this@SingleStoryActivity, retryBlurView)

        blurView.setOnClickListener {
            toggleShowingPlayMode(!isShowingState)
            if (isShowingState) {
                createDelayForHidingSlider()
            }
        }

        storyText.setOnClickListener {
            toggleShowingPlayMode(true)
            createDelayForHidingSlider()
        }

        // set image to background
        val picture = viewModel.storyModel.previewImage
        if (!picture.isNullOrEmpty()) {
            binding.storyImage.loadStoryImage(createImageUrlFromHash(picture))
        }

        storyTitle.text = viewModel.getStoryTitle()

        btnStoryText.setStoryClickListener {
            showTextLayer(STORY_TEXT)
            viewModel.sendShowStoryTextEvent()
        }

        btnStoryInfo.setStoryClickListener {
            showTextLayer(STORY_INFO)
            viewModel.sendShowStoryInfoEvent()
        }

        closeSuggestedStoriesButton.setStoryClickListener {
            finish()
        }

        storyText.movementMethod = ScrollingMovementMethod()

        btnBack.setStoryClickListener {
            onBackPressed()
        }

        btnDownload.setStoryClickListener {
            handleClickOnDownload()
        }

        storiesSlider.setOnPageChanged {
            viewModel.handleSliderPageChanged(currentPlayerPosition)
        }

        //init suggested story list
        initSuggestedStoryList()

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


        exoProgress.addListener(object : TimeBar.OnScrubListener {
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

    private fun initSuggestedStoryList() = with(binding) {
        val rowCount = resources.getInteger(R.integer.suggested_story_row_count)
        val layoutManager = RtlGridLayoutManager(this@SingleStoryActivity, rowCount)
        suggestedStoriesList.layoutManager = layoutManager
        suggestedStoriesList.itemAnimator = DefaultItemAnimator()
        suggestedStoriesList.setHasFixedSize(true)
        suggestedStoriesList.adapter =
            SuggestedStoryAdapter(arrayListOf(), onClick = { story ->
                playSuggestedStory(story)
            })
    }

    private fun handleClickOnDownload() {
        if (viewModel.isLoading()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            startDownloadWithServiceCheck()
        }
    }


    private fun initObservers() {
        viewModel.showDownloadDialog.observe(this) { show ->
            if (show) {
                showConfirmationDialog()
            }
        }

        viewModel.showDownloadLimitToast.observe(this) { freeDownloadLimitCount ->
            Toaster.message(
                this, message = getString(
                    R.string.more_than_allowed_download_count,
                    freeDownloadLimitCount.toString()
                )
            )
        }

        viewModel.playMode.observe(this) { playMode ->
            handleStoryModelPlayMode(
                playMode.data,
                isOnline = playMode is SingleStoryViewModel.PlayMode.PlayOnline
            )
        }


        viewModel.storyEnded.observe(this) {
            if (it) {
                reset()
                DialogManager.cancelRatingDialog(this@SingleStoryActivity)
            }
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

        viewModel.emptyHLSLinkError.observe(this) { emptyHLSLinkError ->
            handleEmptyHlsLinkError(emptyHLSLinkError)
        }

        viewModel.getStoryError.observe(this) { getStoryError ->
            Log.d("NEW_TEST", "getStoryError.observe -> $getStoryError")

            handleGettingStoryError(getStoryError)
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            messageEvent.showToast(this)
        }

        viewModel.loading.observe(this) { isLoading ->
            Log.d("LOADINGGGG", "loading $isLoading")

            binding.loading.changeState(isLoading)

            if (!isLoading) removeSystemUi(window)
        }

        viewModel.showSuggestedView.observe(this) { isShow ->
            if (isShow) {
                setDataToSuggestedView()
            }
        }

        viewModel.storyIsPlaying.observe(this) { isPlaying ->
            Logger.d("Story is Playing : $isPlaying")
            if (isPlaying) {
                hideSuggestedStories()
                keepScreenOn()
                createDelayForHidingSlider()
            } else {
                disableKeepScreenOn()
            }
        }

        viewModel.story.observe(this) {
            setStory(it)
            initViews()
        }

        viewModel.storyDuration.observe(this) { duration ->
            viewModel.handleSliderItemsStartTimes(duration, binding.storiesSlider.slideCount)
        }

        viewModel.showDownloadIcon.observe(this) { showIcon ->
            if (showIcon) binding.btnDownload.show() else binding.btnDownload.hide()
        }

        viewModel.showTextIcon.observe(this) { showTextIcon ->
            storyHasText = showTextIcon
            if (showTextIcon) binding.btnStoryText.show() else binding.btnStoryText.hide()
        }

        viewModel.showInfoIcon.observe(this) { showInfoIcon ->
            storyHasInfo = showInfoIcon
            if (showInfoIcon) binding.btnStoryInfo.show() else binding.btnStoryInfo.gone()
        }

        viewModel.isDownloading.observe(this) {
            if (it)
                showConfirmationDialogForPausing()
        }

        viewModel.isPausedDownload.observe(this) {
            if (it)
                showConfirmationDialogForDownloading()
        }
    }

    private fun handleClickOnDownloadStory() {
        viewModel.startDownloadEvent()
        downloadStartTime = System.currentTimeMillis()

        downloadAndSaveStory()

    }


    private fun showConfirmationDialogForDownloading() {
        DialogManager.showConfirmationDialogNewDesign(
            this,
            getString(R.string.single_activity_is_downloading_description),
            onPositive = {
                downloadAndSaveStory()
            },
            onNegative = {},
            true,
            nightMode = isNightMode()
        )
    }

    private fun showConfirmationDialogForPausing() {
        DialogManager.showConfirmationDialogNewDesign(
            this,
            getString(R.string.single_activity_is_paused_description),
            onPositive = {
                viewModel.storyModel.let {
                    DownloadForegroundService.pauseStoryDownloading(this, it)
                }
            },
            onNegative = {},
            true,
            nightMode = isNightMode()
        )
    }

    private fun setDataToSuggestedView() {
        binding.suggestedStoriesList.adapter?.let {
            if (viewModel.isSuggestedStoriesLoaded()) {
                (it as SuggestedStoryAdapter).clear()
                it.addAll(viewModel.suggestedStories)
            }
        }

        hideStoryTextParent()
        toggleShowingPlayMode(false)
        showSuggestedStories()
    }

    private fun handleGettingStoryError(hasError: Boolean) {
        if (hasError) {
            binding.retryBlurView.setOnClickListener {
                viewModel.getStory()
                Log.d("NEW_TEST", "getStoryError.observe -> get story call")
            }
            binding.retryBlurView.show()
            Log.d("NEW_TEST", "getStoryError.observe -> retryBlurView.show")
            return
        }

        if (viewModel.emptyHLSLinkError.value != true) {
            binding.retryBlurView.gone()

            Log.d(
                "NEW_TEST",
                "getStoryError.observe -> emptyHLSLinkError === ${viewModel.emptyHLSLinkError.value}"
            )
        }
    }

    private fun handleEmptyHlsLinkError(hasError: Boolean) {
        Log.d("NEW_TEST", "emptyHLSLinkError.observe -> $hasError")

        if (!hasError) {
            binding.retryBlurView.gone()
            return
        }

        listOf(binding.retryBlurView, binding.exoPlay).forEach { view ->
            view.setOnClickListener {
                retryPlaying()
            }
        }
        binding.retryBlurView.show()

    }

    private fun handleBackPressed() {
        if (binding.storyText.isVisible()) {
            animateStoryTextParent()
        } else {
            showHomeActivity()
        }
    }

    private fun handleIntentData() {
        // get story data from intent
        intent?.extras?.apply {

            if (containsKey(EXTRA_STORY)) {
                viewModel.setStory(getParcelable(EXTRA_STORY)!!)
            } else if (containsKey(EXTRA_STORY_ID)) {
                viewModel.getOneStory(getLong(EXTRA_STORY_ID))
            }
        }
    }

    /**
     * background player classes
     */
    private fun initMediaBrowserCompat() {

        /**
         * Browse media items
         * Subscribe to changes
         * Retrieve metadata
         * Control playback via a MediaControllerCompat
         */

        mediaBrowser = MediaBrowserCompat(
            this,
            ComponentName(this, MediaPlaybackService::class.java),
            mediaBrowserConnectionCallback, null
        ).apply {
            connect()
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
            mediaControllerCompat =
                MediaControllerCompat(context, mediaBrowser.sessionToken).apply {
                    registerCallback(MediaControllerCallback())
                }

            initMediaControllerButtons()

            viewModel.downloadStoryModel.value?.let {
                mediaControllerCompat.transportControls.playFromMediaId(
                    it.audioFile.toString(),
                    null
                )
            }

            //it will observe playing state to keep screen On
            mediaControllerCompat.playbackState?.let { playbackState ->
                val isPlaying = playbackState.state == PlaybackStateCompat.STATE_PLAYING
                updateKeepScreenOn(isPlaying)
            }

            startPlayerTimerJob()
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
            // Called when playback state changes (playing, paused, buffering, etc.)
            Log.d(
                "PLAY_BACK",
                "onPlaybackStateChanged method called ----------------> ${state?.state}"
            )
            initPlaybackStateChanged(state)
        }

        override fun onMetadataChanged(metadata: MediaMetadataCompat?) {
            // When ExoPlayer stops we will receive a callback with "empty" metadata. This is a
            // metadata object which has been instantiated with default values. The default value
            // for media ID is null so we assume that if this value is null we are not playing
            // anything.

            // Called when the current media item’s metadata changes (title, artist, artwork, etc.)
            Log.d(
                "PLAY_BACK",
                "onMetadataChanged method called"
            )

        }

        override fun onQueueChanged(queue: MutableList<MediaSessionCompat.QueueItem>?) {
            Log.d("PLAY_BACK", "onQueueChanged method called")
        }

        override fun onSessionEvent(event: String?, extras: Bundle?) {
            super.onSessionEvent(event, extras)
            Log.d(
                "PLAY_BACK",
                "onMetadataChanged method called , value : ${
                    extras?.getLong(META_DATA_KEY, 0)?.toInt()
                }"
            )

            viewModel.handleOnSessionEvent(event, extras)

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


        private fun initPlaybackStateChanged(state: PlaybackStateCompat?) {

            binding.exoPlay.setOnClickListener {
                // Since this is a play/pause button, you'll need to test the current state
                // and choose the action accordingly
                if (state?.state == PlaybackStateCompat.STATE_PLAYING) {
                    mediaControllerCompat.transportControls.pause()
                } else {
                    mediaControllerCompat.transportControls.play()
                }
            }

            binding.repeatBackground.setOnClickListener {
                if (state?.state != PlaybackStateCompat.STATE_PLAYING) {
                    hideSuggestedStories()
                    retryPlaying()
                }
            }

            viewModel.handlePlaybackStateCompat(state)

            when (state?.state) {
                PlaybackStateCompat.STATE_PLAYING -> {
                    // Update your UI to reflect the new state
                    binding.exoPlay.setImageResource(R.drawable.ic_pause)
                    Log.d("LOADING", "Story is Loading false STATE_PLAYING")

                    retryPosition = 0
                    binding.retryBlurView.gone()
                }

                PlaybackStateCompat.STATE_PAUSED -> {
                    // Update your UI to reflect the new state
                    binding.exoPlay.setImageResource(R.drawable.ic_play)
                }

                PlaybackStateCompat.STATE_STOPPED -> {
                    // Update your UI to reflect the new state
                    binding.exoPlay.setImageResource(R.drawable.ic_play)
                }

                PlaybackStateCompat.STATE_BUFFERING -> {
                    binding.exoPlay.setImageResource(R.drawable.ic_pause)
                }

                PlaybackStateCompat.STATE_ERROR -> {
                    Log.e("PLAY_BACK", "Activity - onPlaybackStateChanged : STATE_ERROR")

                    configForPlayerError()
                }

                PlaybackStateCompat.STATE_NONE -> {
                    Log.e(
                        "PLAY_BACK",
                        "Activity - onPlaybackStateChanged : STATE_NONE  -->>  onplay"
                    )
                    configAfterRemoveNotification()
                }

                else -> {
                    Log.e("PLAY_BACK", "state ==== - onPlaybackStateChanged : ${state?.state}")

                }
            }

        }

    }


    /**
     * player
     */
    private fun resetPlayer(isSuggestedStory: Boolean) {
        if (!mediaBrowser.isConnected) return

        if (isSuggestedStory) {
            reset()
            return
        }

        val currentTitle = mediaControllerCompat.metadata?.description?.title ?: return
        val storyTitle = viewModel.story.value?.persianName ?: return

        if (currentTitle != storyTitle) {
            reset()
            return
        }

        durationIsSet = false
        viewModel.resetStoryDuration()
    }


    private fun reset() = with(binding) {
        mediaControllerCompat.transportControls.seekTo(0)
        mediaControllerCompat.transportControls.stop()
        exoProgress.setPosition(0)
        exoDuration.text = getString(R.string.activity_single_zero_position)
        exoPosition.text = getString(R.string.activity_single_zero_position)
        durationIsSet = false
        viewModel.resetStoryDuration()
        exoPlay.setImageResource(R.drawable.ic_play)
    }

    private fun playSuggestedStory(story: StoryModel) {
        resetPlayer(true)
        hideSuggestedStories()
        toggleShowingPlayMode(true)
        removeSystemUi(window)
        viewModel.sendPlayStoryByStationEvent(
            story.persianName.toString(),
            EventManager.StoryStationType.FROM_PLAYER_ACTIVITY_SUGGESTED_LIST
        )
        viewModel.setStory(story)
        viewModel.getStory()
    }

    private fun isSameMusicPlaying(story: StoryModel): Boolean {
        if (!mediaBrowser.isConnected) return false
        if (!::mediaControllerCompat.isInitialized) return false

        val metadata = mediaControllerCompat.metadata ?: return false
        val storyType = metadata.getString(PLAYBACK_COMMAND_KEY)?.let { StoryType.valueOf(it) }
        if (storyType != StoryType.ONLINE) return false

        val entityId = metadata.getLong(EXTRA_ENTITY_ID)
        if (story.entityId != entityId) return false

        val isPlaying =
            mediaControllerCompat.playbackState.state == PlaybackStateCompat.STATE_PLAYING
        if (!isPlaying) return false

        return true
    }


    private fun playStoryInBackground(
        storyType: StoryType,
        storyRegisterStartTime: Long,
        storyModel: StoryModel
    ) {
        resetPlayer(false)

        viewModel.sendPlayStoryEvent()
        if (isFirstPlay) {
            viewModel.sendFromEnterToFirstPlayDurationEvent()
            isFirstPlay = false
        }

        MediaPlaybackService.playStoryInBackground(
            this,
            storyType,
            storyModel = storyModel
        )
    }

    private var lastPlayerPosition = 0
    private var currentPlayerPosition = 0
    private var durationIsSet = false

    private fun startPlayerTimerJob() {
        playerTimerJob?.cancel()
        playerTimerJob = CoroutineScope(Dispatchers.Main).launch {
            playerTimer.collect {
                if (!mediaBrowser.isConnected) {
                    resetPlayerPositions()
                    return@collect
                }

                updateCurrentPosition()
                logPlayerState()
                updateMetadataAndDuration()
                updateUiIfDurationIsSet()
            }
        }
    }

    private fun resetPlayerPositions() {
        lastPlayerPosition = 0
        currentPlayerPosition = 0
    }

    private fun updateCurrentPosition() {
        val state = mediaControllerCompat.playbackState
        currentPlayerPosition = (state.position / 1000).toInt()
    }

    private fun logPlayerState() {
        val state = mediaControllerCompat.playbackState
        Log.d("PLAYER_STATE", "currentPlayerPosition: $currentPlayerPosition")
        Log.d("PLAYER_STATE", "playbackState: $state")
    }

    private fun updateMetadataAndDuration() {
        val metadata = mediaControllerCompat.metadata ?: return
        val duration = metadata.getLong(MediaMetadataCompat.METADATA_KEY_DURATION)

        val isValidDuration = duration > 0
        val isNewDuration = duration != viewModel.storyDuration.value

        if (!isValidDuration || !isNewDuration) return

        // Update UI
        binding.exoDuration.text = duration.millisToTimeString()
        binding.exoProgress.setDuration(duration)

        // Update ViewModel state
        viewModel.storyDuration.value = duration
        durationIsSet = true


        // Prepare slider items
        initializeSliderItemsStartTimes(duration)
    }


    private fun updateUiIfDurationIsSet() {
        if (!durationIsSet) return

        val state = mediaControllerCompat.playbackState

        calculateShowingRatingDialogTime()

        binding.exoPosition.text = state.position.millisToTimeString()
        binding.exoProgress.setBufferedPosition(state.bufferedPosition)
        binding.exoProgress.setPosition(state.position)

        initStorySlidesParameters()
    }


    private fun updatePlayerPosition(position: Long) {
        if (durationIsSet) {
            mediaControllerCompat.transportControls.seekTo(position)
            viewModel.userSlideChangeTimer = 0
        }
    }

    private fun toggleShowingPlayMode(show: Boolean) = with(binding) {
        resizeSlider(storiesSlider, show)
        if (show) {
            isShowingState = true
            btnBack.show()
            controlLayout.show()
            storyTitle.show()
            backGroundBottom.show()
            backGroundTop.show()
            if (storyHasText) {
                btnStoryText.show()
            }
            if (storyHasInfo) {
                btnStoryInfo.show()
            }
            if (viewModel.isDownloadReady()) {
                btnDownload.show()
            }
        } else {
            isShowingState = false
            btnBack.gone()
            controlLayout.gone()
            storyTitle.gone()
            backGroundBottom.gone()
            backGroundTop.gone()
            if (viewModel.isDownloadReady()) {
                btnDownload.gone()
            }
            if (storyHasText) {
                btnStoryText.hide()
            }

            if (storyHasInfo) {
                btnStoryInfo.gone()
            }
        }
        removeSystemUi(window)
    }

    private fun setStory(story: StoryModel?) {

        if (story == null) return

        createDelayForHidingSlider()
        viewModel.updateStory(story)
        binding.storyTitle.text = story.persianName

        // set image to background
        val picture = story.previewImage
        if (!picture.isNullOrEmpty()) {
            binding.storyImage.loadStoryImage(createImageUrlFromHash(picture))
        }

        if (story.imagesGallery.isNullOrEmpty()) {
            // slider has no slide and use cover image
            story.coverImage?.let { image ->
                val imageList = listOf(image)
                binding.storiesSlider.removeAllViews()
                binding.storiesSlider.addSlides(
                    imageList.map {
                        Slide(createImageUrlFromHash(image))
                    }
                )
                YoYo.with(Techniques.ZoomIn).duration(1000).delay(0)
                    .playOn(binding.storiesSlider)
                binding.storiesSlider.unFade()
            }

            return
        }


        story.imagesGallery.let { slides ->
            binding.storiesSlider.removeAllViews()
            binding.storiesSlider.addSlides(
                slides.map { imageHash ->
                    Slide(createImageUrlFromHash(imageHash))
                }
            )
            try {
                YoYo.with(Techniques.ZoomIn).duration(1000).delay(0)
                    .playOn(binding.storiesSlider)
            } catch (e: Exception) {
            }
            binding.storiesSlider.unFade()
        }

        removeSystemUi(window)
    }

    private fun configForPlayerError() {
        retryPosition = mediaControllerCompat.playbackState.position
        Log.e(
            "PLAY_BACK",
            "configForPlayerError ------------>>>   retryPosition = ${retryPosition}"
        )

        binding.exoPlay.setImageResource(R.drawable.ic_play)
        binding.retryBlurView.show()
        binding.retryBlurView.setOnClickListener {
            retryPlaying()
        }

    }

    private fun retryPlaying() {

        // ارسال موقعیت ذخیره شده به سرویس
        Log.e("PLAY_BACK", "retryPlaying() ->> retryPosition = ${retryPosition}")
        mediaControllerCompat.transportControls.seekTo(retryPosition)
        mediaControllerCompat.transportControls.play()

        // یا اگر نیاز به راه اندازی مجدد سرویس است:
        viewModel.onlineStoryModel.value?.let { story ->
            MediaPlaybackService.replayStoryInBackground(
                context = this,
                storyType = StoryType.ONLINE,
                story,
                retryPosition
            )
        }
    }

    private fun initMediaControllerButtons() = with(binding) {

        viewModel.handlePlaybackStateCompat(mediaControllerCompat.playbackState)

        if (mediaControllerCompat.playbackState.state == PlaybackStateCompat.STATE_PLAYING) {
            // Update your UI to reflect the new state
            exoPlay.setImageResource(R.drawable.ic_pause)
            exoPlay.setOnClickListener {
                mediaControllerCompat.transportControls.pause()
            }
        } else {
            exoPlay.setImageResource(R.drawable.ic_play)
            exoPlay.setOnClickListener {
                mediaControllerCompat.transportControls.play()
            }
        }

        exoForwardButton.setOnClickListener {
            val currentPosition = mediaControllerCompat.playbackState.position
            mediaControllerCompat.transportControls.seekTo(currentPosition + INTERVAL_FORWARD_BACKWARD)
        }

        exoBackwardButton.setOnClickListener {
            val currentPosition = mediaControllerCompat.playbackState.position
            mediaControllerCompat.transportControls.seekTo(currentPosition - INTERVAL_FORWARD_BACKWARD)
        }
    }

    private fun handleStoryModelPlayMode(storyModel: StoryModel, isOnline: Boolean) {
        if (storyModel.audioFile == null) return

        val storyType =
            if (isOnline) StoryType.ONLINE else StoryType.DOWNLOADED

        if (!isSameMusicPlaying(storyModel)) {
            playStoryInBackground(
                storyType,
                storyRegisterStartTime = storyRegisterStartTime,
                storyModel = storyModel
            )
        }
    }

    /**
     * download story
     */
    private fun handleClickOnStartDownload() {
        viewModel.startDownloadEvent()
        downloadStartTime = System.currentTimeMillis()

        downloadAndSaveStory()
    }

    private fun downloadAndSaveStory() {
        //todo , move download event to download service
        viewModel.saveStoryModel()

        //todo  , start download initialization as a static func in download service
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
            viewModel.downloadSizeLiveData
        )
        downloadIntent.putExtra(
            DownloadConstants.DOWNLOAD_STORY_MODEL_DOWNLOAD_LINK,
            viewModel.downloadLinkLiveData
        )
        downloadIntent.putExtra(
            DownloadConstants.DOWNLOAD_STORY_MODEL_DOWNLOADED_BYTES,
            0L
        )

        // Specify the service type for android 14
        downloadIntent.putExtra("service_type", "generic")

        ContextCompat.startForegroundService(
            this@SingleStoryActivity,
            downloadIntent
        )
    }

    private fun showConfirmationDialog() {
        DialogManager.showConfirmationDialogNewDesign(
            this@SingleStoryActivity,
            resources.getString(R.string.want_to_download_story),
            onPositive = {
                handleClickOnStartDownload()
            },
            onNegative = {},
            true,
            nightMode = isNightMode()
        )
    }

    private fun startDownloadWithServiceCheck() {
        val isServiceRunning = applicationContext.isMyServiceRunning(
            DownloadForegroundService::class.java
        )
        viewModel.downloadStory(isServiceRunning)
    }

    /**
     * story text
     */
    private var selectedType: TextType? = null
    private fun showTextLayer(textType: TextType) {

        val isVisible = binding.storyText.isVisible()
        val isSameType = selectedType == textType

        if (isVisible && isSameType) {
            // Hide if already showing same type
            animateStoryTextParent()
            toggleShowingPlayMode(true)
            createDelayForHidingSlider()
            selectedType = null
            return
        }

        // Show or update text
        if (!setStoryText(textType)) return

        if (!isVisible) {
            animateStoryTextParent()
            toggleShowingPlayMode(true)
            createDelayForHidingSlider()
        }

        selectedType = textType
    }

    private fun setStoryText(textType: TextType): Boolean {
        return when (textType) {
            STORY_INFO -> {
                val info = getStoryInfo(viewModel.fetchStoryModel())
                if (info.isEmpty()) return false

                Log.d("INFO_TEXT", info)
                binding.storyText.text = info
                true
            }

            STORY_TEXT -> {
                val text = viewModel.getStoryText()
                if (text.isNullOrEmpty()) return false

                binding.storyText.text = text.htmlToString()
                true
            }
        }
    }

    private fun getStoryInfo(storyModel: StoryModel): String {
        var info = ""

        info += checkAndAddInfo(getString(R.string.single_activity_author_name), storyModel.author)
        info += checkAndAddInfo(getString(R.string.single_activity_editor_name), storyModel.editor)
        info += checkAndAddInfo(
            getString(R.string.single_activity_translator_name),
            storyModel.translator
        )
        info += checkAndAddInfo(
            getString(R.string.single_activity_illustrator),
            storyModel.illustrator
        )
        info += checkAndAddInfo(
            getString(R.string.single_activity_soundDesigner),
            storyModel.soundDesigner
        )
        info += checkAndAddInfo(getString(R.string.single_activity_narrators), storyModel.narrators)
        info += checkAndAddInfo(
            getString(R.string.single_activity_about_story),
            storyModel.aboutStory
        )

        return info
    }

    private fun checkAndAddInfo(title: String, component: String?): String {
        return if (!component.isNullOrEmpty()) {
            "$title$component\n"
        } else ""
    }


    private fun animateStoryTextParent() = with(binding) {
        if (storyText.isFade()) {
            storyText.show()
            storiesSlider.fade()
            suggestedStoryHolder.gone()

            YoYo.with(Techniques.FadeInUp)
                .duration(500)
                .playOn(storyText)

            return@with
        }

        YoYo.with(Techniques.FadeOutDown)
            .duration(500)
            .playOn(storyText)

        storyText.gone()

        if (viewModel.suggestedIsShow) {
            suggestedStoryHolder.show()
        } else {
            storiesSlider.unFade()
        }
    }


    private fun hideStoryTextParent() = with(binding) {
        if (storyText.isVisible()) {
            YoYo.with(Techniques.FadeOutDown).duration(500).playOn(storyText)
            storyText.gone()
        }
    }


    /**
     * slider
     */
    private fun initStorySlidesParameters() {
        // TODO: make it more efficient , move it to viewModel
        val slides = viewModel.getStorySlides()
        if (slides.isNullOrEmpty() || slides.size <= 1) return

        val seekThreshold = 3

        // Detect manual seek
        if (kotlin.math.abs(currentPlayerPosition - lastPlayerPosition) > seekThreshold) {
            viewModel.calculateNextSlideTime(currentPlayerPosition)
            viewModel.userSlideChangeTimer = 0
        }
        lastPlayerPosition = currentPlayerPosition

        // Handle user slide change timer
        if (viewModel.userSlideChangeTimer > 0) {
            viewModel.handleStorySlideTimer(currentPlayerPosition)
            return
        }

        // Sync slider with calculated page
        if (binding.storiesSlider.getCurrentPosition() != viewModel.currentCalculatedPageNumber) {
            viewModel.isUserSlides = false
            binding.storiesSlider.slide(viewModel.currentCalculatedPageNumber)
            return
        }

        // Move to next slide if time reached
        if (lastPlayerPosition >= viewModel.nextSlideTime) {
            viewModel.isUserSlides = false
            viewModel.currentCalculatedPageNumber = viewModel.nextCalculatedPageNumber
            binding.storiesSlider.slide(viewModel.nextCalculatedPageNumber)
        }
    }

    private fun initializeSliderItemsStartTimes(duration: Long) {
        val slideCount = binding.storiesSlider.slideCount
        viewModel.handleSliderItemsStartTimes(duration, slideCount)
        Log.d("SLIDERR", "Initialized start times | duration: $duration")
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

    // create delay for hiding slider after INTERVAL_HIDING_SLIDER seconds
    private fun createDelayForHidingSlider() {

        if (!isPermitToRunTimer) {
            sliderJob?.cancel()
            isPermitToRunTimer = true
            createDelayForHidingSlider()
            return
        }


        isPermitToRunTimer = false
        sliderJob = lifecycleScope.launch {
            delay(INTERVAL_HIDING_SLIDER)
            isPermitToRunTimer = true
            // do your work
            toggleShowingPlayMode(false)
        }
    }

    /**
     * suggested story
     */
    private fun showSuggestedStories() {
        viewModel.suggestedIsShow = true

        if (viewModel.isSuggestedStoriesLoaded()) {
            binding.suggestedStoryGroup.show()
            try {
                YoYo.with(Techniques.FadeInUp).duration(500)
                    .playOn(binding.suggestedStoryGroup)
            } catch (e: Exception) {
            }
        }

        removeSystemUi(window)
    }

    private fun hideSuggestedStories() {
        viewModel.suggestedIsShow = false
        if (binding.suggestedStoryGroup.isVisible()) {
            binding.suggestedStoryGroup.gone()
            binding.storiesSlider.unFade()
            try {
                YoYo.with(Techniques.FadeOutDown).duration(500)
                    .playOn(binding.suggestedStoryGroup)
            } catch (e: Exception) {
            }
        }

    }

    /**
     * rating
     */
    private fun calculateShowingRatingDialogTime() {
        val story = viewModel.story.value ?: return
        val duration = viewModel.storyDuration.value ?: return

        val isLoggedIn = viewModel.isLoggedIn()
        val isNotDownloaded = !story.isStoryDownloaded()
        val isNotRated = story.isRated == false
        val isDialogNotShown = !viewModel.dialogRatingShowed
        val isNearEnd = mediaControllerCompat.playbackState.position > (duration - 15_000)

        if (isLoggedIn && isNotDownloaded && isNotRated && isNearEnd && isDialogNotShown) {
            showRatingDialog()
            viewModel.dialogRatingShowed = true
        }
    }


    private fun showRatingDialog() {
        DialogManager.showRateStoryDialog(
            this@SingleStoryActivity,
            getString(R.string.rating_dialog_text),
            onPositive = { rate ->
                viewModel.rateStory(viewModel.story.value!!.postId?.toInt() ?: 0, rate)
                viewModel.sendRateStoryEvent(viewModel.story.value?.persianName ?: "")
            },
            onDismiss = {
            },
            true,
            viewModel.isNightMode()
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

    // Keep screen on while playing
    private fun updateKeepScreenOn(isPlaying: Boolean) {
        if (isPlaying) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    /**
     * notification
     */
    private fun configAfterRemoveNotification() {
        binding.exoPlay.setImageResource(R.drawable.ic_play)
        binding.exoPlay.setOnClickListener {
            retryPlaying()
        }
    }

    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            startDownloadWithServiceCheck()
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val settingsIntent: Intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                startActivity(settingsIntent)
            }
        }
    }

}
package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.widget.LinearLayout
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Player.Listener
import androidx.media3.common.Player.PositionInfo
import androidx.media3.common.Player.STATE_BUFFERING
import androidx.media3.common.Player.STATE_ENDED
import androidx.media3.common.Player.STATE_IDLE
import androidx.media3.common.Player.STATE_READY
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.exoplayer.trackselection.MappingTrackSelector
import androidx.media3.exoplayer.trackselection.TrackSelector
import androidx.media3.ui.DefaultTimeBar
import androidx.media3.ui.PlayerView
import androidx.media3.ui.TrackSelectionDialogBuilder
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivityPlayVideoBinding
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.handleDeepLink
import ir.vidzy.app.util.extension.initializeUsageTimerLocker
import ir.vidzy.app.util.extension.loadImageWithRoundedCorners
import ir.vidzy.app.util.extension.openUrlInBrowser
import ir.vidzy.app.util.extension.setMargins
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.glide.RoundedCornersTransformations
import ir.vidzy.app.util.removeSystemUi
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.ImageButton
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.PlayVideoViewModel
import ir.vidzy.data.runtime.RuntimeConfig
import javax.inject.Inject
import kotlinx.coroutines.launch

@UnstableApi
@AndroidEntryPoint
class PlayVideoActivity : BaseActivity(), Listener {

    companion object {

        private const val SINGLE_VIDEO_ACTIVITY_RESULT_CODE = 11223

        private const val EXTRA_VIDEO = "video_extra"
        private const val EXTRA_VIDEO_ID = "video_extra_id"
        private const val EXTRA_CHALLENGE_VIDEO_ID = "challenge_video_extra_id"
        private const val EXTRA_IS_OFFLINE_PLAYER_TYPE = "extra_is_offline_player_type"
        private var emitted25 = false
        private var emitted50 = false
        private var emitted75 = false

        fun showVideo(context: Context, video: VideoUiModel) {
            val intent = Intent(context, PlayVideoActivity::class.java)
            intent.putExtra(EXTRA_VIDEO, video)
            context.startActivity(intent)
        }

        fun showVideo(context: Context, videoId: Long) {
            val intent = Intent(context, PlayVideoActivity::class.java)
            intent.putExtra(EXTRA_VIDEO_ID, videoId)
            context.startActivity(intent)
        }

        fun showChallengeVideo(context: Context, videoId: Long) {
            val intent = Intent(context, PlayVideoActivity::class.java)
            intent.putExtra(EXTRA_CHALLENGE_VIDEO_ID, videoId)
            context.startActivity(intent)
        }

        fun showOfflineVideo(context: Context, video: VideoUiModel) {
            val intent = Intent(context, PlayVideoActivity::class.java)
            intent.putExtra(EXTRA_VIDEO, video)
            intent.putExtra(EXTRA_IS_OFFLINE_PLAYER_TYPE, true)
            context.startActivity(intent)
        }
    }

    lateinit var binding: ActivityPlayVideoBinding
    private val viewModel: PlayVideoViewModel by viewModels()
    @Inject lateinit var downloadCache: SimpleCache

    private var videoViewCornerSize = 35

    private var currentPosition: Long? = null

    // player
    private var trackSelector: TrackSelector? = null
    var videoPlayer: ExoPlayer? = null
    private var exoQuality: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        binding = ActivityPlayVideoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        handleEdgeToEdge(binding.root)

        handleIntentData()
        initViews()
        initObservers()
    }

    override fun onResume() {
        super.onResume()
        removeSystemUi(window)
        MusicManager.getInstance().pauseMusic()
        viewModel.resumeVideo()
        usageTimerViewModel.checkAppUsageTimer()
    }

    override fun onPause() {
        super.onPause()

        videoPlayer?.pause()
    }

    override fun onStop() {
        super.onStop()
        usageTimerViewModel.stopCheckingAppUsageTimer()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val showController =
            (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ||
                keyCode == KeyEvent.KEYCODE_DPAD_LEFT ||
                keyCode == KeyEvent.KEYCODE_DPAD_UP ||
                keyCode == KeyEvent.KEYCODE_DPAD_DOWN ||
                keyCode == KeyEvent.KEYCODE_DPAD_CENTER)
        if (showController) binding.exoPlayerView.showController()

        return super.onKeyDown(keyCode, event)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // check for payment or deep link data
        intent.data?.apply { handleDeepLink(this.toString(), this, {}) }
    }

    private fun initObservers() {

        viewModel.messageEvent.observe(this) { messageEvent -> messageEvent.showToast(this) }

        viewModel.errorEvent.observe(this) { errorEvent -> errorEvent.showToast(this) }

        viewModel.isUsingIranianIp.observe(this) { isUsingIranianIp ->
            if (isUsingIranianIp) {
                binding.internetStateTextView.text = getString(R.string.activity_play_half_price)
            } else {
                binding.internetStateTextView.text = getString(R.string.activity_play_full_pirce)
            }
            binding.internetStateTextView.background =
                ContextCompat.getDrawable(this, R.drawable.bg_text_view_yellow)
        }

        viewModel.adsActionLink.observe(this) { link ->
            link?.let {
                if (it.isNotEmpty()) {
                    if (link.contains(DEEPLINK_DOMAIN)) {
                        handleDeepLink(it, it.toUri(), {})
                    } else {
                        openUrlInBrowser(it)
                    }
                }
            }
        }

        viewModel.loading.observe(this) {
            if (it) {
                binding.playVideoLoading.show()
            } else {
                binding.playVideoLoading.gone()
            }
        }

        viewModel.needRegisterAgain.observe(this) {
            if (it) {
                binding.registerAgainButton.show()
                videoPlayer?.release()
            } else binding.registerAgainButton.gone()
        }

        viewModel.hlsControllerIsVisible.observe(this) {
            if (it) {
                binding.headerGroupIds.show()
            } else {
                binding.headerGroupIds.gone()
            }
        }

        viewModel.videoIsLoading.observe(this) {
            /*            binding.videoLoading.changeState(it)
            if (it) {
                binding.btnVideoAction.hide()
                binding.registerView.gone()
                binding.transparentHolder.gone()
                binding.playVideoButton.gone()
            }*/
        }

        usageTimerViewModel.usageTimerIsFinished.observe(this) { isFinished ->
            if (isFinished) {
                videoPlayer?.pause()
                binding.usageTimerLockView.root.show()
                binding.usageTimerLockView.exitButton.requestFocus()
            } else {
                binding.usageTimerLockView.root.gone()
            }
        }

        viewModel.dpadIsSelected.observe(this) {
            if (!binding.exoPlayerView.isControllerFullyVisible)
                binding.exoPlayerView.showController()
        }

        viewModel.activeSkippAdsButton.observe(this) { isActive ->
            if (isActive) {
                changeAdsState(true, showActionLinkButton = true, isSkippable = true)
            }
        }

        viewModel.remainedSkippTime.observe(this) { remainedSkippTime ->
            Logger.d("setSkippTimer_javad", "remainedSkippTime $remainedSkippTime")
            if (remainedSkippTime < 1) {
                binding.apply {
                    changeAdsClickableState(true)
                    skipTextView.text = getString(R.string.activity_play_skip_ads)
                }
            } else {
                binding.apply {
                    skipTextView.text = getString(R.string.play_activity_seconds, remainedSkippTime)
                    changeAdsClickableState(false)
                }
            }
        }

        viewModel.newVideoIsReady.observe(this) { newVideoIsReady ->
            if (newVideoIsReady) {
                binding.actionLinkTextView.text = resources.getString(R.string.single_ads_text)

                changeAdsClickableState(false)
            }
        }

        viewModel.offlineVideo.observe(this) { videoModel ->
            changeAdsState(hasAdVideo = false, showActionLinkButton = false, isSkippable = true)
            exoQuality?.gone()

            binding.internetStateTextView.background =
                ContextCompat.getDrawable(this, R.drawable.bg_text_view_yellow)

            binding.internetStateTextView.text = getString(R.string.play_activity_offline)

            val cacheDataSourceFactory =
                CacheDataSource.Factory()
                    .setCache(downloadCache)
                    .setUpstreamDataSourceFactory(DefaultHttpDataSource.Factory())
                    .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

            val videoUrl = RuntimeConfig.env.videoBaseUrl + videoModel.videoHash

            val mediaSource =
                ProgressiveMediaSource.Factory(cacheDataSourceFactory)
                    .createMediaSource(MediaItem.fromUri(videoUrl))

            videoPlayer = ExoPlayer.Builder(this).build()

            videoPlayer!!.setMediaSource(mediaSource)
            videoPlayer!!.prepare()

            binding.exoPlayerView.clipToOutline = true
            binding.exoPlayerView.controllerAutoShow = true
            binding.exoPlayerView.useController = true

            videoPlayer!!.playWhenReady = true
            binding.exoPlayerView.player = videoPlayer
            binding.exoPlayerView.keepScreenOn = true

            videoPlayer!!.addListener(this)
        }

        viewModel.needWatchingPremiumService.observe(this) {
            if (it) {
                videoPlayer?.release()
                DialogManager.showEndWatchTimeFreemiumDialog(
                    this,
                    onBuyingSubscriptionClicked = {
                        viewModel.sendSubscriptionViewEvent()
                        SubscriptionActivity.showSubscription(
                            this,
                            BuildConfig.PAYMENT_REDIRECT_URL,
                        )
                    },
                    onCloseClicked = { finish() },
                )
            }
        }

        viewModel.needRegisterPremiumService.observe(this) {
            if (it) {
                videoPlayer?.release()
                DialogManager.showEndWatchTimeFreemiumDialog(
                    this,
                    onBuyingSubscriptionClicked = {
                        viewModel.sendSubscriptionViewEvent()
                        SubscriptionActivity.showSubscription(
                            this,
                            BuildConfig.PAYMENT_REDIRECT_URL,
                        )
                    },
                    onCloseClicked = { finish() },
                )
            }
        }

        viewModel.hlsStream.observe(this) { stream ->
            stream?.link?.let { link ->
                changeAdsState(
                    viewModel.isAdVideo,
                    stream.advertisement?.actionLink != null,
                    stream.advertisement?.isSkippable,
                    adsHash = viewModel.getVideoImage(),
                    actionImageHash = stream.advertisement?.imageHash,
                )

                videoPlayer?.release()
                val playLink = if (viewModel.isAdVideo) stream.advertisement?.link else link

                // Create a data source factory.
                val headersMap: MutableMap<String, String> = HashMap()
                headersMap["Authorization"] = "Bearer ${stream.userToken}"
                val dataSourceFactory: DefaultHttpDataSource.Factory =
                    DefaultHttpDataSource.Factory().setDefaultRequestProperties(headersMap)

                // Create a HLS media source pointing to a playlist uri.
                val hlsMediaSource: HlsMediaSource =
                    HlsMediaSource.Factory(dataSourceFactory)
                        .createMediaSource(MediaItem.fromUri(playLink!!))

                Logger.d("hlsPlayerTest", "this is  :  $this")

                // Create a player instance.
                Logger.d("hlsPlayerTest", "trackSelector is initialized ")
                trackSelector = DefaultTrackSelector(this)

                videoPlayer =
                    ExoPlayer.Builder(this)
                        .setTrackSelector(trackSelector as DefaultTrackSelector)
                        .build()

                viewModel.hlsVideoPlayer = videoPlayer
                viewModel.attachWatchTimeStatsListener(videoPlayer)

                // Set the media source to be played.
                videoPlayer!!.setMediaSource(hlsMediaSource)

                addControllerListener()

                // Prepare the player.
                videoPlayer!!.playWhenReady = true

                videoPlayer!!.prepare()
                binding.exoPlayerView.player = videoPlayer
                viewModel.stopLoading()

                currentPosition?.let { videoPlayer?.seekTo(it) }
                currentPosition = null
            }
        }

        viewModel.video.observe(this) { setVideo(it) }
    }

    private fun addControllerListener() {
        videoPlayer!!.addListener(
            object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    /**
                     * Playback state. One of {@link #STATE_IDLE}, {@link #STATE_BUFFERING},
                     * {@link #STATE_READY} or {@link #STATE_ENDED}.
                     */
                    if (playbackState == STATE_ENDED) {
                        viewModel.sendVideoCompleteEvent()
                    }
                    super.onPlaybackStateChanged(playbackState)
                }

                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    if (isPlaying) {
                        observePlayerProgress(videoPlayer!!)
                    }
                    super.onIsPlayingChanged(isPlaying)
                }
            }
        )
    }

    private fun observePlayerProgress(player: Player) {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.startTrackingPlayerProgress(player).collect { (pos, dur) ->
                    if (dur == 0L) return@collect

                    val percent = (pos * 100f) / dur

                    when {
                        percent >= 25 && !emitted25 -> {
                            emitted25 = true
                            viewModel.sendVideoPlayEvent(
                                AppAnalyticsEvents.PlayVideoProgress.VIDEO_25_PERCENT
                            )
                        }

                        percent >= 50 && !emitted50 -> {
                            emitted50 = true
                            viewModel.sendVideoPlayEvent(
                                AppAnalyticsEvents.PlayVideoProgress.VIDEO_50_PERCENT
                            )
                        }

                        percent >= 75 && !emitted75 -> {
                            emitted75 = true
                            viewModel.sendVideoPlayEvent(
                                AppAnalyticsEvents.PlayVideoProgress.VIDEO_75_PERCENT
                            )
                        }
                    }
                }
            }
        }
    }

    private fun initViews() {

        initializeControllerViewsForTv()

        initializeUsageTimerLocker(
            binding.usageTimerLockView.exitButton,
            onExitClick = { usageTimerViewModel.clickOnExitTimerDialog() },
        )

        binding.exoPlayerView.controllerAutoShow = false
        binding.exoPlayerView.controllerShowTimeoutMs = 3000
        binding.exoPlayerView.clipToOutline = true
        binding.exoPlayerView.useController = true

        addControllerListener()

        binding.backButton.setVidzyClickListener { finish() }

        binding.exoPlayerView.setControllerVisibilityListener(
            PlayerView.ControllerVisibilityListener { visibility ->
                viewModel.hlsControllerIsVisible.value = visibility == View.VISIBLE
                if (visibility == View.VISIBLE) {
                    binding.actionLinkButton.setMargins(
                        resources.getDimension(R.dimen.margin_padding_tiny).toInt(),
                        0,
                        0,
                        resources.getDimension(R.dimen.margin_padding_xLarge).toInt(),
                    )
                    binding.skippButton.setMargins(
                        0,
                        0,
                        resources.getDimension(R.dimen.margin_padding_tiny).toInt(),
                        resources.getDimension(R.dimen.margin_padding_xLarge).toInt(),
                    )
                }
                viewModel.apply {
                    if (isAdVideo)
                        changeAdsState(
                            visibility == View.VISIBLE,
                            videoStream.advertisement?.actionLink != null,
                            videoStream.advertisement?.isSkippable,
                        )
                }
            }
        )

        binding.registerAgainButton.setVidzyClickListener {
            if (!viewModel.isVideoModelInitialized) {
                Log.w("PlayVideoActivity", "videoModel not initialized: registerAgainButton click")
                return@setVidzyClickListener
            }
            viewModel.apply { registerVideo(videoUiModel.entityId) }
        }

        exoQuality?.setOnClickListener { initPopupQuality() }

        changeAdsClickableState(false)
        binding.skippButton.setVidzyClickListener {
            viewModel.apply {
                if (
                    isVideoStreamInitialized &&
                        isAdVideo &&
                        videoStream.advertisement != null &&
                        videoStream.advertisement!!.isSkippable
                ) {
                    videoPlayer?.release()
                    startLoading()
                    viewModelScope.launch { isAdVideo = false }

                    hlsStream.value = videoStream
                }
            }
        }

        binding.actionLinkButton.setVidzyClickListener {
            viewModel.apply { adsActionLink.value = hlsStream.value?.advertisement?.actionLink }
        }

        (findViewById<View>(R.id.exo_progress) as DefaultTimeBar).setOnKeyListener { _, _, keyEvent
            ->
            Logger.d("DefaultTimeBar", "keyEvent is : $keyEvent")
            if (
                keyEvent.keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ||
                    keyEvent.keyCode == KeyEvent.KEYCODE_DPAD_LEFT
            ) {
                videoPlayer?.let { player ->
                    if (player.isCurrentMediaItemSeekable && player.duration >= 0) {
                        val seekAmount = 30_000L
                        val currentPosition = player.currentPosition
                        if (keyEvent.keyCode == KeyEvent.KEYCODE_DPAD_RIGHT)
                            player.seekTo(currentPosition + seekAmount)
                        else player.seekTo(currentPosition - seekAmount)
                        return@setOnKeyListener true
                    }
                } ?: false
            }
            false
        }
    }

    private fun handleIntentData() {

        // get game data from intent
        intent?.extras?.apply {
            when {
                containsKey(EXTRA_VIDEO) -> {
                    if (
                        containsKey(EXTRA_IS_OFFLINE_PLAYER_TYPE) &&
                            getBoolean(EXTRA_IS_OFFLINE_PLAYER_TYPE)
                    )
                        viewModel.setPlayerType(PlayVideoViewModel.PlayerType.OFFLINE)
                    else viewModel.setPlayerType(PlayVideoViewModel.PlayerType.ONLINE)
                    setVideo(getParcelable(EXTRA_VIDEO))
                }

                containsKey(EXTRA_VIDEO_ID) -> {
                    viewModel.setPlayerType(PlayVideoViewModel.PlayerType.ONLINE)
                    viewModel.getVideoData(getLong(EXTRA_VIDEO_ID))
                }

                containsKey(EXTRA_CHALLENGE_VIDEO_ID) -> {
                    viewModel.setChallengeVideoId(getLong(EXTRA_CHALLENGE_VIDEO_ID))
                }
            }
        }

        // check for payment or deep link data
        intent?.data?.apply { handleDeepLink(this.toString(), this, {}) }
    }

    private fun setVideo(video: VideoUiModel?) {
        video?.let {
            viewModel.videoUiModel = video
            binding.videoNameTextView.text = video.title
            viewModel.getVideoImage()?.let { image ->
                binding.videoImage.loadImageWithRoundedCorners(image, videoViewCornerSize)
                binding.videoImage.show()
            }

            if (video.videoHash == null) Log.d("javad", "videoHash is null   :  ")

            viewModel.apply { setVideo(videoUiModel) }
        }
    }

    private fun initializeControllerViewsForTv() {
        exoQuality = findViewById(R.id.exo_quality)
        findViewById<ImageButton>(R.id.exo_rew).setTvFocusableChange()
        findViewById<ImageButton>(R.id.exo_shuffle).setTvFocusableChange()
        findViewById<ImageButton>(R.id.exo_repeat_toggle).setTvFocusableChange()
        findViewById<ImageButton>(R.id.exo_play_pause).setTvFocusableChange()
        findViewById<ImageButton>(R.id.exo_ffwd).setTvFocusableChange()

        if (exoQuality != null) {
            exoQuality?.setTvFocusableChange()
            exoQuality?.show()
        }
    }

    private fun changeAdsClickableState(isClickable: Boolean) {
        binding.skippButton.isEnabled = isClickable
        if (isTvFlavor()) {
            binding.skippButton.isFocusable = isClickable
            binding.skippButton.isFocusableInTouchMode = isClickable
        }
    }

    private fun initPopupQuality() {
        val mappedTrackInfo = (trackSelector as DefaultTrackSelector).currentMappedTrackInfo
        var videoRenderer: Int? = null

        if (mappedTrackInfo == null) return else exoQuality?.visibility = View.VISIBLE

        for (i in 0 until mappedTrackInfo.rendererCount) {
            if (isVideoRenderer(mappedTrackInfo, i)) {
                videoRenderer = i
            }
        }

        if (videoRenderer == null) {
            exoQuality?.visibility = View.GONE
            return
        }

        val trackSelectionDialogBuilder =
            TrackSelectionDialogBuilder(
                this,
                getString(R.string.video_qualitySelector),
                videoPlayer!!,
                C.TRACK_TYPE_VIDEO,
            )

        trackSelectionDialogBuilder.setTrackNameProvider { format -> format.height.toString() }
        val trackDialog = trackSelectionDialogBuilder.build()
        trackDialog.show()
    }

    private fun shakeSkipButton() {
        try {
            YoYo.with(Techniques.SlideInLeft).duration(200).playOn(binding.actionLinkButton)
            YoYo.with(Techniques.SlideInLeft).duration(200).playOn(binding.skippButton)
        } catch (e: Exception) {}
    }

    private fun changeAdsState(
        hasAdVideo: Boolean,
        showActionLinkButton: Boolean,
        isSkippable: Boolean?,
        adsHash: String? = "",
        actionImageHash: String? = "",
    ) {
        if (hasAdVideo) {
            binding.exoPlayerView.controllerShowTimeoutMs = 0
            binding.exoPlayerView.controllerHideOnTouch = false
            if (!binding.exoPlayerView.isControllerFullyVisible)
                binding.exoPlayerView.showController()

            if (adsHash!!.isNotEmpty())
                binding.imageViewSkip.loadImageWithRoundedCorners(
                    adsHash,
                    resources.getDimensionPixelOffset(R.dimen.skip_button_corner_radius),
                    RoundedCornersTransformations.CornerType.RIGHT,
                )

            val progressBar = (findViewById<View>(R.id.exo_progress) as DefaultTimeBar)
            progressBar.setPlayedColor(ContextCompat.getColor(this, R.color.yellow_500))
            findViewById<LinearLayout>(R.id.playerHolder).gone()
            progressBar.hideScrubber(false)
            binding.lockController.show()
            binding.skippButton.show()
            shakeSkipButton()
            if (showActionLinkButton) {
                binding.actionLinkButton.show()

                binding.actionLinkTextView.text =
                    viewModel.hlsStream.value?.let { stream ->
                        stream.advertisement?.tittle?.let {
                            it.ifEmpty { resources.getString(R.string.single_action_link) }
                        } ?: kotlin.run { resources.getString(R.string.single_action_link) }
                    }
                actionImageHash?.let {
                    if (it.isNotEmpty()) {
                        binding.imageViewAction.show()
                        binding.imageViewAction.loadImageWithRoundedCorners(
                            it,
                            resources.getDimensionPixelOffset(R.dimen.skip_button_corner_radius),
                        )
                    } else {
                        binding.imageViewAction.gone()
                    }
                }
            }

            // disable focusable progressbar in tv flavor
            progressBar.isFocusable = false
            progressBar.isFocusableInTouchMode = false
            if (isTvFlavor()) binding.actionLinkButton.requestFocus()
        } else {
            binding.exoPlayerView.controllerHideOnTouch = true
            binding.exoPlayerView.controllerShowTimeoutMs = 2000
            val progressBar = (findViewById<View>(R.id.exo_progress) as DefaultTimeBar)
            progressBar.setPlayedColor(resources.getColor(R.color.player_played_seek_bar))
            progressBar.showScrubber()
            binding.actionLinkButton.gone()
            binding.skippButton.gone()
            findViewById<LinearLayout>(R.id.playerHolder).show()
            binding.lockController.gone()

            // active focusable progressbar in tv flavor
            progressBar.isFocusable = true
            progressBar.isFocusableInTouchMode = true
        }
    }

    private fun isVideoRenderer(
        mappedTrackInfo: MappingTrackSelector.MappedTrackInfo,
        rendererIndex: Int,
    ): Boolean {
        val trackGroupArray = mappedTrackInfo.getTrackGroups(rendererIndex)
        if (trackGroupArray.length == 0) {
            return false
        }
        val trackType = mappedTrackInfo.getRendererType(rendererIndex)
        return C.TRACK_TYPE_VIDEO == trackType
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == SINGLE_VIDEO_ACTIVITY_RESULT_CODE) {
            setVideo(viewModel.videoUiModel)
            if (!viewModel.isVideoModelInitialized) {
                Log.w("PlayVideoActivity", "videoModel not initialized: onActivityResult")
                return
            }
            setVideo(viewModel.videoUiModel)
        }
    }

    override fun onPlayerError(error: PlaybackException) {
        super.onPlayerError(error)

        Log.d(
            "onPlayerError",
            "onPlayerError  , error code is  :  ${error.message} , error code name is : ${error.errorCodeName}  , error code is :  ${error.errorCode}",
        )

        when (error.errorCode) {
            PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS -> {
                if (!viewModel.isVideoModelInitialized) {
                    Log.w(
                        "PlayVideoActivity",
                        "videoModel not initialized: onPlayerError BAD_HTTP_STATUS",
                    )
                    return
                }
                currentPosition = videoPlayer?.currentPosition
                viewModel.apply { viewModel.registerVideo(videoUiModel.entityId, true) }
            }

            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED -> {
                Toaster.error(
                    this,
                    message = resources.getString(R.string.error_no_network),
                    isFullScreen = false,
                )
            }
        }
    }

    override fun onPlayerErrorChanged(error: PlaybackException?) {
        super.onPlayerErrorChanged(error)
    }

    override fun onPositionDiscontinuity(
        newPosition: PositionInfo,
        oldPosition: PositionInfo,
        reason: Int,
    ) {
        super.onPositionDiscontinuity(oldPosition, newPosition, reason)
        Log.d(
            "playertest",
            "onPositionDiscontinuity : oldPosition = ${oldPosition.positionMs} and newPosition = ${newPosition.positionMs}",
        )
    }

    override fun onPlayerStateChanged(playWhenReady: Boolean, playbackState: Int) {
        super.onPlayerStateChanged(playWhenReady, playbackState)
        Log.d("playertest", "onPlayerStateChanged : player duration is : ${videoPlayer?.duration}")
        Log.d("playertest", "onPlayerStateChanged : playbackState is : $playbackState")

        viewModel.apply {
            when (playbackState) {
                STATE_BUFFERING -> startLoading()
                STATE_READY -> stopLoading()
                STATE_ENDED -> stopLoading()
                STATE_IDLE -> stopLoading()
            }
        }

        if (playbackState == STATE_READY)
            viewModel.halfDurationOfVideo = videoPlayer?.duration?.div(1000)?.div(2)
    }

    override fun onPlaybackStateChanged(playbackState: Int) {
        super.onPlaybackStateChanged(playbackState)

        when (playbackState) {
            STATE_READY -> {
                viewModel.apply {
                    if (isAdVideo) {
                        setSkippTimer()
                    }
                }
            }

            STATE_ENDED -> {
                videoPlayer?.pause()
                if (!viewModel.isVideoModelInitialized) {
                    Log.w(
                        "PlayVideoActivity",
                        "videoModel not initialized: onPlaybackStateChanged STATE_ENDED",
                    )
                    return
                }
                viewModel.getNextVideo()
            }
        }
        Log.d("playbackState", "onPlaybackStateChanged  : $playbackState")
    }

    override fun onDestroy() {
        videoPlayer?.release()
        videoPlayer = null
        super.onDestroy()
    }
}

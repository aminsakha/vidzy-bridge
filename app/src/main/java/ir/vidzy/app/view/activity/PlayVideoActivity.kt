package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.viewModelScope
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.google.android.exoplayer2.C
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.Format
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.Player.Listener
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.source.hls.HlsMediaSource
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector.SelectionOverride
import com.google.android.exoplayer2.trackselection.MappingTrackSelector
import com.google.android.exoplayer2.trackselection.MappingTrackSelector.MappedTrackInfo
import com.google.android.exoplayer2.trackselection.TrackSelector
import com.google.android.exoplayer2.ui.DefaultTimeBar
import com.google.android.exoplayer2.upstream.DataSource
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivityPlayVideoBinding
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.extension.gone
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
import ir.vidzy.app.view.widget.ExoHttpDataSource
import ir.vidzy.app.view.widget.ImageButton
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.PlayVideoViewModel
import kotlinx.coroutines.launch
import java.io.File


@AndroidEntryPoint
class PlayVideoActivity : BaseActivity(), Listener {


    companion object {


        private const val SINGLE_VIDEO_ACTIVITY_RESULT_CODE = 11223

        private const val EXTRA_VIDEO = "video_extra"
        private const val EXTRA_VIDEO_ID = "video_extra_id"
        private const val EXTRA_IS_OFFLINE_PLAYER_TYPE = "extra_is_offline_player_type"


        fun showVideo(context: Context, video: VideoModel) {
            val intent = Intent(context, PlayVideoActivity::class.java)
            intent.putExtra(EXTRA_VIDEO, video)
            context.startActivity(intent)
        }

        fun showVideo(context: Context, videoId: Long) {
            val intent = Intent(context, PlayVideoActivity::class.java)
            intent.putExtra(EXTRA_VIDEO_ID, videoId)
            context.startActivity(intent)
        }

        fun showOfflineVideo(context: Context, video: VideoModel) {
            val intent = Intent(context, PlayVideoActivity::class.java)
            intent.putExtra(EXTRA_VIDEO, video)
            intent.putExtra(EXTRA_IS_OFFLINE_PLAYER_TYPE, true)
            context.startActivity(intent)
        }
    }


    private val AUTO_KEYWORD = "اتوماتیک"

    lateinit var binding: ActivityPlayVideoBinding
    private val viewModel: PlayVideoViewModel by viewModels()

    private var videoViewCornerSize = 35

    private var currentPosition: Long? = null

    //player
    private var trackSelector: TrackSelector? = null
    var videoPlayer: ExoPlayer? = null
    private var exoQuality: View? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlayVideoBinding.inflate(layoutInflater)
        setContentView(binding.root)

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
        val showController = (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ||
                keyCode == KeyEvent.KEYCODE_DPAD_LEFT ||
                keyCode == KeyEvent.KEYCODE_DPAD_UP ||
                keyCode == KeyEvent.KEYCODE_DPAD_DOWN ||
                keyCode == KeyEvent.KEYCODE_DPAD_CENTER)
        if (showController)
            binding.exoPlayerView.showController()

        return super.onKeyDown(keyCode, event)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        // check for payment or deep link data
        intent?.data?.apply {
            handleDeepLink(this.toString(), this, {})
        }
    }

    private fun initObservers() {

        viewModel.isUsingIranianIp.observe(this) { isUsingIranianIp ->
            if (isUsingIranianIp) {
                binding.internetStateTextView.text = getString(R.string.activity_play_half_price)
            } else {
                binding.internetStateTextView.text = getString(R.string.activity_play_full_pirce)
            }
            binding.internetStateTextView.background =
                resources.getDrawable(R.drawable.bg_text_view_yellow)
        }

        viewModel.adsActionLink.observe(this) { link ->
            link?.let {
                if (it.isNotEmpty()) {
                    if (link.contains(DEEPLINK_DOMAIN)) {
                        handleDeepLink(it, Uri.parse(it), {})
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
            } else
                binding.registerAgainButton.gone()
        }

        viewModel.hlsControllerIsVisible.observe(this) {
            if (it) {
                binding.headerGroupIds.show()
            } else {
                binding.headerGroupIds.gone()
            }
        }

        viewModel.videoIsLoading.observe(this)
        {
            /*            binding.videoLoading.changeState(it)
                        if (it) {
                            binding.btnVideoAction.hide()
                            binding.registerView.gone()
                            binding.transparentHolder.gone()
                            binding.playVideoButton.gone()
                        }*/
        }


        usageTimerViewModel.usageTimerIsFinished.observe(this)
        { isFinished ->
            if (isFinished) {
                videoPlayer?.pause()
                binding.usageTimerLockView.root.show()
                binding.usageTimerLockView.renewalButton.requestFocus()
            } else {
                binding.usageTimerLockView.root.gone()
            }

        }

        viewModel.dpadIsSelected.observe(this)
        { dpadIsSelected ->
            if (!binding.exoPlayerView.isControllerVisible)
                binding.exoPlayerView.showController()
        }

        viewModel.activeSkippAdsButton.observe(this)
        { isActive ->
            if (isActive) {
                changeAdsState(true, showActionLinkButton = true, isSkippable = true)
            }
        }

        viewModel.remainedSkippTime.observe(this)
        { remainedSkippTime ->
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

        viewModel.newVideoIsReady.observe(this)
        { newVideoIsReady ->
            if (newVideoIsReady) {
                binding.actionLinkTextView.text = resources.getString(R.string.single_ads_text)

                changeAdsClickableState(false)
            }
        }

        viewModel.offlineVideo.observe(this) { videoModel ->

            changeAdsState(
                hasAdVideo = false,
                showActionLinkButton = false,
                isSkippable = true
            )
            exoQuality?.gone()

            binding.internetStateTextView.background =
                resources.getDrawable(R.drawable.bg_text_view_yellow)
            binding.internetStateTextView.text = getString(R.string.play_activity_offline)

            val file = File(this.filesDir.path)


            videoPlayer = SimpleExoPlayer.Builder(this).build()

            val mediaItem: MediaItem =
                MediaItem.fromUri("${file.path}/${videoModel.videoHash}")
            videoPlayer!!.setMediaItem(mediaItem)
            videoPlayer!!.prepare()

            binding.exoPlayerView!!.clipToOutline = true
            binding.exoPlayerView.controllerAutoShow = true
            binding.exoPlayerView.useController = true

            videoPlayer!!.playWhenReady = true
            binding.exoPlayerView.player = videoPlayer
            binding.exoPlayerView.keepScreenOn = true
            videoPlayer!!.addListener(this)


        }

        viewModel.needWatchingPremiumService.observe(this)
        {
            if (it) {
                videoPlayer?.release()
                DialogManager.showEndWatchTimeFreemiumDialog(
                    this,
                    onBuyingSubscriptionClicked = {
                        viewModel.sendClickOnYesPremiumTimeDialog()
                        SubscriptionActivity.showSubscription(
                            this,
                            BuildConfig.PAYMENT_REDIRECT_URL
                        )
                    },
                    onCloseClicked = {
                        viewModel.sendClickOnNoPremiumTimeDialog()
                        finish()
                    })
            }
        }

        viewModel.needRegisterPremiumService.observe(this)
        {
            if (it) {
                videoPlayer?.release()
                DialogManager.showEndWatchTimeFreemiumDialog(
                    this,
                    onBuyingSubscriptionClicked = {
                        viewModel.sendClickOnYesPremiumTimeDialog()
                        SubscriptionActivity.showSubscription(
                            this,
                            BuildConfig.PAYMENT_REDIRECT_URL
                        )
                    },
                    onCloseClicked = {
                        viewModel.sendClickOnNoPremiumTimeDialog()
                        finish()
                    })
            }
        }

        viewModel.hlsStream.observe(this)
        { stream ->

            stream?.link?.let { link ->

                changeAdsState(
                    viewModel.isAdVideo,
                    stream.advertisement?.actionLink != null,
                    stream.advertisement?.isSkippable,
                    adsHash = viewModel.getVideoImage(),
                    actionImageHash = stream.advertisement?.imageHash
                )

                videoPlayer?.release()
                val playLink = if (viewModel.isAdVideo) stream.advertisement?.link else link

                // Create a data source factory.
                val headersMap: MutableMap<String, String> = HashMap()
                headersMap["Authorization"] = "Bearer ${stream.userToken}"
                val dataSourceFactory: DataSource.Factory =
                    ExoHttpDataSource.Factory(viewModel.tokenRefresher)
                        .setDefaultRequestProperties(headersMap)

                // Create a HLS media source pointing to a playlist uri.
                val hlsMediaSource: HlsMediaSource = HlsMediaSource.Factory(dataSourceFactory)
                    .createMediaSource(MediaItem.fromUri(playLink!!))

                trackSelector = DefaultTrackSelector(this)


                videoPlayer = ExoPlayer.Builder(this)
                    .setTrackSelector(trackSelector as DefaultTrackSelector)
                    .build();



                viewModel.hlsVideoPlayer = videoPlayer

                // Set the media source to be played.
                videoPlayer!!.setMediaSource(hlsMediaSource)

                videoPlayer!!.addListener(this)


                // Prepare the player.
                videoPlayer!!.playWhenReady = true

                videoPlayer!!.prepare()
                binding.exoPlayerView.player = videoPlayer
                viewModel.stopLoading()


                currentPosition?.let {
                    videoPlayer?.seekTo(it)
                }
                currentPosition = null


            }

        }

        viewModel.video.observe(this)
        {
            setVideo(it)
        }

    }

    private fun initViews() {


        initializeControllerViewsForTv()


        initializeUsageTimerLocker(binding.usageTimerLockView.renewalButton,
            binding.usageTimerLockView.exitButton,
            onRenewalClick = {
                usageTimerViewModel.clickOnRenewalTimerDialog()
            },
            onExitClick = {
                usageTimerViewModel.clickOnExitTimerDialog()
            })

        binding.exoPlayerView.controllerAutoShow = false
        binding.exoPlayerView.controllerShowTimeoutMs = 3000
        binding.exoPlayerView.clipToOutline = true
        binding.exoPlayerView.useController = true

        videoPlayer?.addListener(this)

        binding.backButton.setVidzyClickListener {
            finish()
        }

        binding.exoPlayerView.setControllerVisibilityListener { visibility ->
            viewModel.hlsControllerIsVisible.value = visibility == View.VISIBLE
            if (visibility == View.VISIBLE) {
                binding.actionLinkButton.setMargins(
                    resources.getDimension(R.dimen.margin_padding_tiny).toInt(),
                    0,
                    0,
                    resources.getDimension(R.dimen.margin_padding_xLarge).toInt()
                )
                binding.skippButton.setMargins(
                    0,
                    0,
                    resources.getDimension(R.dimen.margin_padding_tiny).toInt(),
                    resources.getDimension(R.dimen.margin_padding_xLarge).toInt()
                )

            }
            viewModel.apply {
                if (isAdVideo)
                    changeAdsState(
                        visibility == View.VISIBLE,
                        videoStream.advertisement?.actionLink != null,
                        videoStream.advertisement?.isSkippable
                    )
            }
        }


        binding.registerAgainButton.setVidzyClickListener {
            viewModel.apply {
                registerVideo(videoModel.entityId)
            }
        }


        exoQuality?.setOnClickListener {
            initPopupQuality()
        }


        binding.exoPlayerView

        changeAdsClickableState(false)
        binding.skippButton.setVidzyClickListener {
            viewModel.apply {
                if (isVideoStreamInitialized && isAdVideo && videoStream.advertisement != null && videoStream.advertisement!!.isSkippable) {
                    viewModel.sendClickOnSkippIcon(videoStream.advertisement!!.videoHash)
                    videoPlayer?.release()
                    startLoading()
                    viewModelScope.launch {
                        //                        delay(1000)
                        isAdVideo = false
                    }

                    hlsStream.value = videoStream
                }
            }
        }

        binding.actionLinkButton.setVidzyClickListener {
            viewModel.apply {
                adsActionLink.value = hlsStream.value?.advertisement?.actionLink
                viewModel.sendClickOnAdsLink(viewModel.adsActionLink.value!!)
            }
        }

    }


    private fun handleIntentData() {

        // get game data from intent
        intent?.extras?.apply {

            if (containsKey(EXTRA_VIDEO)) {
                if (containsKey(EXTRA_IS_OFFLINE_PLAYER_TYPE) && getBoolean(
                        EXTRA_IS_OFFLINE_PLAYER_TYPE
                    )
                )
                    viewModel.setPlayerType(PlayVideoViewModel.PlayerType.OFFLINE)
                else
                    viewModel.setPlayerType(PlayVideoViewModel.PlayerType.ONLINE)
                setVideo(getParcelable(EXTRA_VIDEO))
            } else if (containsKey(EXTRA_VIDEO_ID)) {
                viewModel.setPlayerType(PlayVideoViewModel.PlayerType.ONLINE)
                viewModel.getVideoData(getLong(EXTRA_VIDEO_ID))
            }

        }

        // check for payment or deep link data
        intent?.data?.apply {
            handleDeepLink(this.toString(), this, {})
        }
    }

    private fun setVideo(video: VideoModel?) {
        video?.let {
            viewModel.videoModel = video
            binding.videoNameTextView.text = video.title
            viewModel.getVideoImage()?.let { image ->
                binding.videoImage.loadImageWithRoundedCorners(image, videoViewCornerSize)
                binding.videoImage.show()
            }

            if (video.videoHash == null)
                Log.d("javad", "videoHash is null   :  ")


            viewModel.apply { setVideo(videoModel) }

        }
    }


    private fun initializeControllerViewsForTv() {
        exoQuality = findViewById(R.id.exo_quality)
        findViewById<ImageButton>(R.id.exo_rew).setTvFocusableChange()
        findViewById<ImageButton>(R.id.exo_shuffle).setTvFocusableChange()
        findViewById<ImageButton>(R.id.exo_repeat_toggle).setTvFocusableChange()
        findViewById<ImageButton>(R.id.exo_play).setTvFocusableChange()
        findViewById<ImageButton>(R.id.exo_pause).setTvFocusableChange()
        findViewById<ImageButton>(R.id.exo_ffwd).setTvFocusableChange()

        if (exoQuality != null) {
            exoQuality?.setTvFocusableChange()
            exoQuality?.show()
        }

    }

    private fun changeAdsClickableState(isClickable: Boolean) {
        binding.skippButton.isEnabled = isClickable
        binding.skippButton.isFocusable = isClickable
    }

    private fun initPopupQuality() {


        val mappedTrackInfo: MappedTrackInfo =
            (trackSelector as DefaultTrackSelector).currentMappedTrackInfo ?: return

        var rendererIndex = -1


        // Find the video renderer index
        for (i in 0 until mappedTrackInfo.rendererCount) {
            if (mappedTrackInfo.getRendererType(i) == C.TRACK_TYPE_VIDEO) {
                rendererIndex = i
                break
            }
        }

        if (rendererIndex == -1) return

        val trackGroups = mappedTrackInfo.getTrackGroups(rendererIndex)
        if (trackGroups.length == 0) return

        val qualityLabels: MutableList<String> = ArrayList()
        val overrideIndices: MutableList<Pair<Int, Int>> = ArrayList()

        var selectedQuality = AUTO_KEYWORD

        for (groupIndex in 0 until trackGroups.length) {
            val group = trackGroups[groupIndex]
            for (trackIndex in 0 until group.length) {
                val format: Format = group.getFormat(trackIndex)
                val label: String =
                    (format.height.toString() + " p (" + format.bitrate / 1000) + " kbps)"
                qualityLabels.add(label)
                overrideIndices.add(Pair(groupIndex, trackIndex))
            }
        }
        qualityLabels.add(AUTO_KEYWORD) // Add auto option at the end

        // Show the dialog with radio buttons for quality options
        val radioGroup = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
        }
        // Populate the radio buttons
        for (i in qualityLabels.indices) {
            val radioButton = RadioButton(this).apply {
                text = qualityLabels[i]
                id = i
            }
            radioGroup.addView(radioButton)
        }


        // Find the current selection to pre-check the radio button
        val parameters = (trackSelector as DefaultTrackSelector).parameters
        val selectionOverride = parameters.getSelectionOverride(rendererIndex, trackGroups)

        var selectedIndex = qualityLabels.size - 1 // Default to "Auto"

        if (selectionOverride != null) {
            // Find the index of the current override in overrideIndices
            for (i in overrideIndices.indices) {
                val (groupIndex, trackIndex) = overrideIndices[i]
                if (groupIndex == selectionOverride.groupIndex && trackIndex == selectionOverride.tracks[0]) {
                    selectedIndex = i
                    break
                }
            }
        }


        radioGroup.check(selectedIndex)


        // Create an AlertDialog to show available options
        AlertDialog.Builder(this)
            .setTitle("کیفیت پخش :")
            .setView(radioGroup)
            .setPositiveButton("تایید") { _, _ ->
                // Get selected radio button index
                val selectedRadioId = radioGroup.checkedRadioButtonId
                val selectedLabel = qualityLabels[selectedRadioId]

                // Create ParametersBuilder
                val builder = DefaultTrackSelector.ParametersBuilder(this)

                if (selectedRadioId == qualityLabels.size - 1) {
                    // Auto mode
                    builder.clearSelectionOverrides()
                    builder.setForceHighestSupportedBitrate(false)
                } else {
                    val override = overrideIndices[selectedRadioId]
                    val selectionOverride = SelectionOverride(override.first, override.second)
                    builder.setSelectionOverride(rendererIndex, trackGroups, selectionOverride)
                }

                // Apply the updated parameters
                (trackSelector as DefaultTrackSelector).parameters = builder.build()

            }
            .show()


    }

    private fun shakeSkipButton() {
        try {
            YoYo.with(Techniques.SlideInLeft).duration(200).playOn(binding.actionLinkButton)
            YoYo.with(Techniques.SlideInLeft).duration(200).playOn(binding.skippButton)
        } catch (e: Exception) {
        }
    }

    private fun changeAdsState(
        hasAdVideo: Boolean,
        showActionLinkButton: Boolean,
        isSkippable: Boolean?,
        adsHash: String? = "",
        actionImageHash: String? = ""
    ) {
        if (hasAdVideo) {
            binding.exoPlayerView.controllerShowTimeoutMs = 0
            binding.exoPlayerView.controllerHideOnTouch = false
            if (!binding.exoPlayerView.isControllerVisible)
                binding.exoPlayerView.showController()

            if (adsHash!!.isNotEmpty())
                binding.imageViewSkip.loadImageWithRoundedCorners(
                    adsHash,
                    resources.getDimensionPixelOffset(R.dimen.skip_button_corner_radius),
                    RoundedCornersTransformations.CornerType.RIGHT
                )

            (findViewById<View>(R.id.exo_progress) as DefaultTimeBar).setPlayedColor(
                resources.getColor(
                    R.color.yellow_500
                )
            )
            findViewById<LinearLayout>(R.id.playerHolder).gone()
            (findViewById<View>(R.id.exo_progress) as DefaultTimeBar).hideScrubber(false)
//            resources.getDimension(R.dimen.margin_padding_tiny).toInt()
            binding.lockController.show()
            binding.skippButton.show()
            shakeSkipButton()
            if (showActionLinkButton) {
                binding.actionLinkButton.show()

                binding.actionLinkTextView.text = viewModel.hlsStream.value?.let { stream ->
                    stream.advertisement?.tittle?.let {
                        it.ifEmpty {
                            resources.getString(R.string.single_action_link)
                        }
                    } ?: kotlin.run {
                        resources.getString(R.string.single_action_link)

                    }
                }
                actionImageHash?.let {
                    if (it.isNotEmpty()) {
                        binding.imageViewAction.show()
                        binding.imageViewAction.loadImageWithRoundedCorners(
                            it,
                            resources.getDimensionPixelOffset(R.dimen.skip_button_corner_radius)
                        )
                    } else {
                        binding.imageViewAction.gone()
                    }
                }
            }
        } else {
            binding.exoPlayerView.controllerHideOnTouch = true
            binding.exoPlayerView.controllerShowTimeoutMs = 2000
            (findViewById<View>(R.id.exo_progress) as DefaultTimeBar).setPlayedColor(
                resources.getColor(
                    R.color.player_played_seek_bar
                )
            )
            (findViewById<View>(R.id.exo_progress) as DefaultTimeBar).showScrubber()
            binding.actionLinkButton.gone()
            binding.skippButton.gone()
            findViewById<LinearLayout>(R.id.playerHolder).show()
            binding.lockController.gone()
        }
    }


    private fun isVideoRenderer(
        mappedTrackInfo: MappingTrackSelector.MappedTrackInfo,
        rendererIndex: Int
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
            setVideo(viewModel.videoModel)
        }
    }


    override fun onPlayerError(error: PlaybackException) {
        super.onPlayerError(error)

        Log.d(
            "onPlayerError",
            "onPlayerError  , error code is  :  ${error.message} , error code name is : ${error.errorCodeName}  , error code is :  ${error.errorCode}"
        )

        when (error.errorCode) {
            PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS -> {
                currentPosition = videoPlayer?.currentPosition
                viewModel.apply {
                    viewModel.registerVideo(videoModel.entityId, true)
                }
            }

            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED -> {
                Toaster.error(
                    this,
                    message = resources.getString(R.string.error_no_network),
                    isFullScreen = false
                )
            }
        }
    }

    override fun onPlayerErrorChanged(error: PlaybackException?) {
        super.onPlayerErrorChanged(error)
    }

    override fun onPositionDiscontinuity(
        oldPosition: Player.PositionInfo,
        newPosition: Player.PositionInfo,
        reason: Int
    ) {
        super.onPositionDiscontinuity(oldPosition, newPosition, reason)
        Log.d(
            "playertest",
            "onPositionDiscontinuity : oldPosition = ${oldPosition.positionMs} and newPosition = ${newPosition.positionMs}"
        )
    }

    override fun onPlayerStateChanged(playWhenReady: Boolean, playbackState: Int) {
        super.onPlayerStateChanged(playWhenReady, playbackState)
        Log.d(
            "playertest",
            "onPlayerStateChanged : player duration is : ${videoPlayer?.duration}"
        )
        Log.d("playertest", "onPlayerStateChanged : playbackState is : $playbackState")

        viewModel.apply {
            when (playbackState) {
                Player.STATE_BUFFERING -> startLoading()
                Player.STATE_READY -> stopLoading()
                Player.STATE_ENDED -> stopLoading()
                Player.STATE_IDLE -> stopLoading()
            }
        }

        if (playbackState == Player.STATE_READY)
            viewModel.halfDurationOfVideo = videoPlayer?.duration?.div(1000)?.div(2)

    }

    override fun onPlaybackStateChanged(playbackState: Int) {
        super.onPlaybackStateChanged(playbackState)

        when (playbackState) {
            Player.STATE_READY -> {
                viewModel.apply {
                    if (isAdVideo) {
                        setSkippTimer()
                    }

                }
            }

            Player.STATE_ENDED -> {
                videoPlayer?.pause()
                viewModel.getNextVideo(
                    this
                )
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
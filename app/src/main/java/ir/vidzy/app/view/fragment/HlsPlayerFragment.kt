package ir.vidzy.app.view.fragment

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.google.android.exoplayer2.*
import com.google.android.exoplayer2.PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS
import com.google.android.exoplayer2.Player.Listener
import com.google.android.exoplayer2.Player.STATE_READY
import com.google.android.exoplayer2.source.hls.HlsMediaSource
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector
import com.google.android.exoplayer2.trackselection.MappingTrackSelector
import com.google.android.exoplayer2.trackselection.TrackSelector
import com.google.android.exoplayer2.ui.TrackSelectionDialogBuilder
import com.google.android.exoplayer2.upstream.DataSource
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.viewmodel.SettingViewModel
import ir.vidzy.app.viewmodel.SingleVideoViewModel
import ir.vidzy.app.viewmodel.UsageTimerViewModel
import kotlinx.android.synthetic.main.activity_collection.usageTimerLockView
import kotlinx.android.synthetic.main.fragment_hls_player.*
import kotlinx.android.synthetic.main.fragment_hls_player.view.*
import kotlinx.android.synthetic.main.player_control_view.*
import kotlinx.coroutines.launch
import java.io.File


class HlsPlayerFragment : BaseFragment(), Listener {
    override fun fragmentTag(): String {
        return "HlsPlayerFragment"
    }

    private var fragmentContext: Context? = null


    private var trackSelector: TrackSelector? = null
    var videoPlayer: SimpleExoPlayer? = null


    private lateinit var viewModel: SingleVideoViewModel
    private lateinit var timerViewModel: UsageTimerViewModel


    private var currentPosition: Long? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Logger.d("javad", "***** onCreate ******")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        viewModel = ViewModelProvider(requireActivity()).get(SingleVideoViewModel::class.java)
        timerViewModel = ViewModelProvider(requireActivity()).get(UsageTimerViewModel::class.java)
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_hls_player, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()
        initObservers()
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        fragmentContext = context
    }

    override fun onDetach() {
        super.onDetach()
        fragmentContext = null
    }

    override fun onPause() {
        super.onPause()
        videoPlayer?.pause()
    }

    private fun initObservers() {

        timerViewModel.usageTimerIsFinished.observe(this) { isFinished ->
            if (isFinished) {
                videoPlayer?.pause()
            }
        }


        viewModel.activeSkippAdsButton.observe(this) { isActive ->
            if (isActive) {
                changeAdsState(true, showActionLinkButton = true, isSkippable = true)
            }
        }

        viewModel.offlineVideo.observe(requireActivity()) { videoModel ->
            context?.let {

                changeAdsState(
                    hasAdVideo = false,
                    showActionLinkButton = false,
                    isSkippable = false
                )
                exo_quality.gone()

                val file = File(it.filesDir.path)


                videoPlayer = SimpleExoPlayer.Builder(it).build()

                val mediaItem: MediaItem =
                    MediaItem.fromUri("${file.path}/${videoModel.videoHash}")
                videoPlayer!!.setMediaItem(mediaItem)
                videoPlayer!!.prepare()

                exoPlayerView!!.clipToOutline = true
                exoPlayerView.controllerAutoShow = true
                exoPlayerView.useController = true

                videoPlayer!!.playWhenReady = true
                exoPlayerView.player = videoPlayer
                videoPlayer!!.addListener(this)

            }

        }

        viewModel.needWatchingPremiumService.observe(requireActivity()) {
            if (it)
                videoPlayer?.release()
        }

        viewModel.needRegisterVideoPremiumService.observe(requireActivity()) {
            if (it)
                videoPlayer?.release()
        }


        viewModel.hlsStream.observe(requireActivity()) { stream ->

            stream?.link?.let { link ->

                changeAdsState(
                    viewModel.hasAdVideo,
                    stream.advertisement?.actionLink != null,
                    false
                )

                videoPlayer?.release()
                val playLink = if (viewModel.hasAdVideo) stream.advertisement?.link else link

                // Create a data source factory.
                val headersMap: MutableMap<String, String> = HashMap()
                headersMap["Authorization"] = "Bearer ${stream.userToken}"
                val dataSourceFactory: DataSource.Factory =
                    DefaultHttpDataSource.Factory().setDefaultRequestProperties(headersMap)

                // Create a HLS media source pointing to a playlist uri.
                val hlsMediaSource: HlsMediaSource = HlsMediaSource.Factory(dataSourceFactory)
                    .createMediaSource(MediaItem.fromUri(playLink!!))

                fragmentContext?.let {

                    Logger.d("hlsPlayerTest", "this is  :  $this")

                    // Create a player instance.
                    Logger.d("hlsPlayerTest", "trackSelector is initialized ")
                    trackSelector = DefaultTrackSelector(requireContext())
                    videoPlayer = SimpleExoPlayer.Builder(requireContext())
                        .setTrackSelector(trackSelector as DefaultTrackSelector).build()


                    viewModel.hlsVideoPlayer = videoPlayer

                    // Set the media source to be played.
                    videoPlayer!!.setMediaSource(hlsMediaSource)

                    videoPlayer!!.addListener(this)


                    // Prepare the player.
                    videoPlayer!!.playWhenReady = true

                    videoPlayer!!.prepare()
                    exoPlayerView.player = videoPlayer

                    currentPosition?.let {
                        videoPlayer?.seekTo(it)
                    }
                    currentPosition = null

                }
            }

        }

    }

    private fun initViews() {


        exoPlayerView.exoPlayerView.controllerAutoShow = false
        exoPlayerView.controllerShowTimeoutMs = 3000
        exoPlayerView!!.clipToOutline = true
        exoPlayerView.useController = true

        videoPlayer?.addListener(this)

        exoPlayerView.setControllerVisibilityListener { visibility ->
            viewModel.hlsControllerIsVisible.value = visibility == View.VISIBLE
            if (visibility == View.VISIBLE) {
                actionLinkButton.setMargins(
                    resources.getDimension(R.dimen.margin_padding_tiny).toInt(),
                    0,
                    0,
                    resources.getDimension(R.dimen.margin_padding_xLarge).toInt()
                )

                skippAdsButton.setMargins(
                    resources.getDimension(R.dimen.margin_padding_tiny).toInt(),
                    0,
                    0,
                    resources.getDimension(R.dimen.margin_padding_xLarge).toInt()
                )

            }
            viewModel.apply {
                if (hasAdVideo)
                    changeAdsState(
                        visibility == View.VISIBLE,
                        videoStream.advertisement?.actionLink != null,
                        videoStream.advertisement?.isSkippable
                    )
            }
        }


        viewModel.isDownloadedVideo.observe(requireActivity()) { isDownloaded ->
            if (isDownloaded)
                exo_quality.gone()
            else
                exo_quality.show()
        }

        exo_quality.setOnClickListener {
            initPopupQuality()
        }

        skippAdsButton.setVidzyClickListener {
            viewModel.apply {
                if (isVideoStreamInitialized && hasAdVideo && videoStream.advertisement != null && videoStream.advertisement!!.isSkippable) {
                    videoPlayer?.release()
                    startLoading()
                    viewModelScope.launch {
                        //                        delay(1000)
                        hasAdVideo = false
                    }

                    hlsStream.value = videoStream
                }
            }
        }

        actionLinkButton.setVidzyClickListener {
            viewModel.apply {
                adsActionLink.value = hlsStream.value?.advertisement?.actionLink
                viewModel.sendClickOnAdsLink(viewModel.adsActionLink.value!!)
            }
        }

    }

    override fun onDestroy() {
        videoPlayer?.release()
        videoPlayer = null
        super.onDestroy()
        Logger.d("javad", "***** onDestroy ******")

    }

    private fun initPopupQuality() {
        val mappedTrackInfo = (trackSelector as DefaultTrackSelector).currentMappedTrackInfo
        var videoRenderer: Int? = null

        if (mappedTrackInfo == null) return else exo_quality.visibility = View.VISIBLE

        for (i in 0 until mappedTrackInfo.rendererCount) {
            if (isVideoRenderer(mappedTrackInfo, i)) {
                videoRenderer = i
            }
        }

        if (videoRenderer == null) {
            exo_quality.visibility = View.GONE
            return
        }

        val trackSelectionDialogBuilder = TrackSelectionDialogBuilder(
            requireContext(), getString(R.string.video_qualitySelector),
            trackSelector as DefaultTrackSelector, videoRenderer
        )
        trackSelectionDialogBuilder.setTrackNameProvider {
            // Override function getTrackName
            it.height.toString()
        }
        val trackDialog = trackSelectionDialogBuilder.build()
        trackDialog.show()
    }

    private fun shakeSkipButton() {
        try {
            YoYo.with(Techniques.SlideInLeft).duration(500).playOn(actionLinkButton)
        } catch (e: Exception) {
        }
    }

    private fun changeAdsState(
        hasAdVideo: Boolean,
        showActionLinkButton: Boolean,
        isSkippable: Boolean?
    ) {
        if (hasAdVideo) {
            exo_progress.setPlayedColor(resources.getColor(R.color.yellow_500))
            playerHolder.gone()
            exo_progress.hideScrubber(false)
            resources.getDimension(R.dimen.margin_padding_tiny).toInt()
            lockController.show()
            shakeSkipButton()
            if (showActionLinkButton) {
                actionLinkButton.show()
            }
            isSkippable?.let {
                if (!it) {
                    skippAdsButton.gone()
                } else {
                    skippAdsButton.show()
                }
            }
        } else {
            exo_progress.setPlayedColor(resources.getColor(R.color.player_played_seek_bar))
            exo_progress.showScrubber()
            actionLinkButton.gone()
            skippAdsButton.gone()
            playerHolder.show()
            lockController.gone()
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

    override fun onPlayerError(error: PlaybackException) {
        super.onPlayerError(error)

        Log.d(
            "onPlayerError",
            "onPlayerError  , error code is  :  ${error.message} , error code name is : ${error.errorCodeName}  , error code is :  ${error.errorCode}"
        )

        if (error.errorCode == ERROR_CODE_IO_BAD_HTTP_STATUS) {
            Log.d("onPlayerError", "onPlayerError  : ${videoPlayer?.currentPosition}")
            currentPosition = videoPlayer?.currentPosition
            viewModel.apply {
                viewModel.registerVideo(videoModel.entityId, true)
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

        viewModel.apply {
            halfDurationOfVideo?.let {
                if (!hasAdVideo && newPosition.positionMs / 1000 > it) {
                    viewModel.publishMiddleViewEvent()
                }

            }

        }
    }

    override fun onPlayerStateChanged(playWhenReady: Boolean, playbackState: Int) {
        super.onPlayerStateChanged(playWhenReady, playbackState)
        Log.d("playertest", "onPlayerStateChanged :  ${videoPlayer?.duration}")
        if (playbackState == STATE_READY) {
            viewModel.halfDurationOfVideo = videoPlayer?.duration?.div(1000)?.div(2)
        }

    }

    override fun onPlaybackStateChanged(playbackState: Int) {
        super.onPlaybackStateChanged(playbackState)

        Log.d("playbackState", "onPlaybackStateChanged  : $playbackState")
        if (playbackState == Player.STATE_ENDED) {
            videoPlayer?.release()
            viewModel.getNextVideo()
        }

    }


}
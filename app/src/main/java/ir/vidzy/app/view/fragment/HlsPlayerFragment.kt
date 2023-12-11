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
import com.google.android.exoplayer2.C
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.Player.Listener
import com.google.android.exoplayer2.Player.STATE_READY
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.source.hls.HlsMediaSource
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector
import com.google.android.exoplayer2.trackselection.MappingTrackSelector
import com.google.android.exoplayer2.trackselection.TrackSelector
import com.google.android.exoplayer2.ui.TrackSelectionDialogBuilder
import com.google.android.exoplayer2.upstream.DataSource
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentHlsPlayerBinding
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.loadImageWithRoundedCorners
import ir.vidzy.app.util.extension.setMargins
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.glide.RoundedCornersTransformations
import ir.vidzy.app.view.widget.ExoHttpDataSource
import ir.vidzy.app.viewmodel.SingleVideoViewModel
import ir.vidzy.app.viewmodel.UsageTimerViewModel
import kotlinx.android.synthetic.main.fragment_hls_player.exoPlayerView
import kotlinx.android.synthetic.main.player_control_view.view.exo_ffwd
import kotlinx.android.synthetic.main.player_control_view.view.exo_pause
import kotlinx.android.synthetic.main.player_control_view.view.exo_play
import kotlinx.android.synthetic.main.player_control_view.view.exo_progress
import kotlinx.android.synthetic.main.player_control_view.view.exo_repeat_toggle
import kotlinx.android.synthetic.main.player_control_view.view.exo_rew
import kotlinx.android.synthetic.main.player_control_view.view.exo_shuffle
import kotlinx.android.synthetic.main.player_control_view.view.playerHolder
import kotlinx.coroutines.launch
import java.io.File


class HlsPlayerFragment : BaseFragment(), Listener {
    override fun fragmentTag(): String {
        return "HlsPlayerFragment"
    }

    private lateinit var binding: FragmentHlsPlayerBinding
    private var fragmentContext: Context? = null


    private var trackSelector: TrackSelector? = null
    var videoPlayer: SimpleExoPlayer? = null


    private lateinit var viewModel: SingleVideoViewModel
    private lateinit var timerViewModel: UsageTimerViewModel

    private var currentPosition: Long? = null

    private var exoQuality: View? = null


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
        binding = FragmentHlsPlayerBinding.inflate(inflater, container, false)
        return binding.root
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

        timerViewModel.usageTimerIsFinished.observe(viewLifecycleOwner) { isFinished ->
            if (isFinished) {
                videoPlayer?.pause()
            }
        }

        viewModel.dpadIsSelected.observe(viewLifecycleOwner) { dpadIsSelected ->
            if (!binding.exoPlayerView.isControllerVisible)
                binding.exoPlayerView.showController()
        }

        viewModel.activeSkippAdsButton.observe(viewLifecycleOwner) { isActive ->
            if (isActive) {
                changeAdsState(true, showActionLinkButton = true, isSkippable = true)
            }
        }

        viewModel.remainedSkippTime.observe(viewLifecycleOwner) { remainedSkippTime ->
            Logger.d("setSkippTimer_javad", "remainedSkippTime $remainedSkippTime")
            if (remainedSkippTime < 1) {
                // todo active skippable icon and change its text
                binding.apply {
                    changeAdsClickableState(true)
                    skipTextView.text = "رد کردن تبلیغ"
                }
            } else {
                binding.apply {
                    skipTextView.text = "$remainedSkippTime ثانیه "
                    changeAdsClickableState(false)

                }

            }
        }

        viewModel.newVideoIsReady.observe(viewLifecycleOwner) { newVideoIsReady ->
            if (newVideoIsReady) {
                context?.let {
                    binding.actionLinkTextView.text = it.getString(R.string.single_ads_text)
                }
                changeAdsClickableState(false)
            }
        }

        viewModel.offlineVideo.observe(viewLifecycleOwner) { videoModel ->
            context?.let {

                changeAdsState(
                    hasAdVideo = false,
                    showActionLinkButton = false,
                    isSkippable = true
                )
                exoQuality?.gone()


                val file = File(it.filesDir.path)


                videoPlayer = SimpleExoPlayer.Builder(it).build()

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

        }

        viewModel.needWatchingPremiumService.observe(viewLifecycleOwner) {
            if (it)
                videoPlayer?.release()
        }

        viewModel.needRegisterVideoPremiumService.observe(viewLifecycleOwner) {
            if (it)
                videoPlayer?.release()
        }


        viewModel.hlsStream.observe(viewLifecycleOwner) { stream ->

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

                fragmentContext?.let {

                    Logger.d("hlsPlayerTest", "this is  :  $this")

                    // Create a player instance.
                    Logger.d("hlsPlayerTest", "trackSelector is initialized ")
                    trackSelector = DefaultTrackSelector(requireContext())
                    if (!viewModel.isAdVideo) {
                        (trackSelector as DefaultTrackSelector).parameters =
                            (trackSelector as DefaultTrackSelector).buildUponParameters()
                                .setForceLowestBitrate(true).build()
                    }

                    videoPlayer = SimpleExoPlayer.Builder(requireContext())
                        .setTrackSelector(trackSelector as DefaultTrackSelector).build()


                    viewModel.hlsVideoPlayer = videoPlayer

                    // Set the media source to be played.
                    videoPlayer!!.setMediaSource(hlsMediaSource)

                    videoPlayer!!.addListener(this)


                    // Prepare the player.
                    videoPlayer!!.playWhenReady = true

                    videoPlayer!!.prepare()
                    binding.exoPlayerView.player = videoPlayer


                    currentPosition?.let {
                        videoPlayer?.seekTo(it)
                    }
                    currentPosition = null

                }
            }

        }

    }

    private fun initViews() {

        initializeControllerViewsForTv()


        binding.exoPlayerView.controllerAutoShow = false
        binding.exoPlayerView.controllerShowTimeoutMs = 3000
        binding.exoPlayerView.clipToOutline = true
        binding.exoPlayerView.useController = true

        videoPlayer?.addListener(this)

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

        viewModel.isDownloadedVideo.observe(requireActivity()) { isDownloaded ->
            if (isDownloaded)
                exoQuality?.gone()
            else
                exoQuality?.show()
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

    private fun initializeControllerViewsForTv() {
        exoQuality = activity?.findViewById(R.id.exo_quality)
        exoPlayerView.exo_rew.setTvFocusableChange()
        exoPlayerView.exo_shuffle.setTvFocusableChange()
        exoPlayerView.exo_repeat_toggle.setTvFocusableChange()
        exoPlayerView.exo_play.setTvFocusableChange()
        exoPlayerView.exo_pause.setTvFocusableChange()
        exoPlayerView.exo_ffwd.setTvFocusableChange()
        if (exoQuality != null) {
            exoQuality?.setTvFocusableChange()
            exoQuality?.show()
        }

    }

    private fun changeAdsClickableState(isClickable: Boolean) {
        binding.skippButton.isEnabled = isClickable
        binding.skippButton.isFocusable = isClickable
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

        if (mappedTrackInfo == null) return else exoQuality?.visibility =
            View.VISIBLE

        for (i in 0 until mappedTrackInfo.rendererCount) {
            if (isVideoRenderer(mappedTrackInfo, i)) {
                videoRenderer = i
            }
        }

        if (videoRenderer == null) {
            exoQuality?.visibility = View.GONE
            return
        }

        context?.let {
            val trackSelectionDialogBuilder = TrackSelectionDialogBuilder(
                requireContext(), it.getString(R.string.video_qualitySelector),
                trackSelector as DefaultTrackSelector, videoRenderer
            )
            trackSelectionDialogBuilder.setTrackNameProvider {
                // Override function getTrackName
                it.height.toString()
            }
            val trackDialog = trackSelectionDialogBuilder.build()
            trackDialog.show()
        }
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

            binding.exoPlayerView.exo_progress.setPlayedColor(resources.getColor(R.color.yellow_500))
            binding.exoPlayerView.playerHolder.gone()
            binding.exoPlayerView.exo_progress.hideScrubber(false)
//            resources.getDimension(R.dimen.margin_padding_tiny).toInt()
            binding.lockController.show()
            binding.skippButton.show()
            shakeSkipButton()
            if (showActionLinkButton) {
                binding.actionLinkButton.show()

                binding.actionLinkTextView.text = viewModel.hlsStream.value?.let { stream ->
                    stream.advertisement?.tittle?.let {
                        it.ifEmpty {
                            context?.let { context ->
                                context.getString(R.string.single_action_link)
                            }
                        }
                    } ?: kotlin.run {
                        context?.let { context ->
                            context.getString(R.string.single_action_link)
                        }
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
            binding.exoPlayerView.exo_progress.setPlayedColor(resources.getColor(R.color.player_played_seek_bar))
            binding.exoPlayerView.exo_progress.showScrubber()
            binding.actionLinkButton.gone()
            binding.skippButton.gone()
            binding.exoPlayerView.playerHolder.show()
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
                if (!isAdVideo && newPosition.positionMs / 1000 > it) {
                    viewModel.publishMiddleViewEvent()
                }

            }

        }
    }

    override fun onPlayerStateChanged(playWhenReady: Boolean, playbackState: Int) {
        super.onPlayerStateChanged(playWhenReady, playbackState)
        Log.d("playertest", "onPlayerStateChanged :  ${videoPlayer?.duration}")
        if (playbackState == STATE_READY)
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
                viewModel.getNextVideo(requireContext())
            }
        }
        Log.d("playbackState", "onPlaybackStateChanged  : $playbackState")


    }


}
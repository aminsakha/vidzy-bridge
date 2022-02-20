package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.graphics.Outline
import android.net.Uri
import android.os.Bundle
import android.transition.ChangeBounds
import android.transition.Transition
import android.transition.TransitionManager
import android.view.View
import android.view.ViewOutlineProvider
import androidx.activity.viewModels
import androidx.annotation.NonNull
import androidx.constraintlayout.widget.ConstraintSet
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.app.view.adapter.RelativeVideosAdapter
import ir.vidzy.app.viewmodel.SingleVideoViewModel
import kotlinx.android.synthetic.main.activity_single_video.*


@AndroidEntryPoint
class SingleVideoActivity : BaseActivity() {

    companion object {
        private const val EXTRA_VIDEO = "video_extra"
        private const val EXTRA_VIDEO_ID = "video_extra_id"


        fun showVideo(context: Context, video: VideoModel) {
            val intent = Intent(context, SingleVideoActivity::class.java)
            intent.putExtra(EXTRA_VIDEO, video)
            context.startActivity(intent)
        }

        fun showVideo(context: Context, videoId: Long) {
            val intent = Intent(context, SingleVideoActivity::class.java)
            intent.putExtra(EXTRA_VIDEO_ID, videoId)
            context.startActivity(intent)
        }

    }


    private val viewModel: SingleVideoViewModel by viewModels()
    private var isFullScreen = false
    private var isFullScreenForFirstTime = false

    private var videoViewCornerSize = 35

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_single_video)

        videoViewCornerSize = resources.getDimensionPixelSize(R.dimen.corner_radius_xxNormal)

        initializePlayer()
        handleIntentData()
        initViews()
        initObservers()
    }

    private fun handleIntentData() {
        // get game data from intent
        intent?.extras?.apply {
            if (containsKey(EXTRA_VIDEO)) {
                setVideo(getParcelable(EXTRA_VIDEO))
            } else if (containsKey(EXTRA_VIDEO_ID)) {
                viewModel.getOneVideo(getLong(EXTRA_VIDEO_ID))
            }
        }

        // check for payment or deep link data
        intent?.data?.apply {
            handleDeepLink(this.toString(), this)
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        // check for payment or deep link data
        intent?.data?.apply {
            handleDeepLink(this.toString(), this)
        }
    }


    private fun handleDeepLink(link: String, dataUri: Uri? = null) {
        when {
            link.contains(MainActivity.ACTION_BUY_SUBSCRIPTION, ignoreCase = true) -> {
                dataUri?.let { viewModel.extractionDataFromPaymentUri(it) }
            }
        }
    }

    private fun initViews() {
        setPLayerRoundCorner()
//        videoView.controllerAutoShow = false
//        videoView.controllerShowTimeoutMs = 3000

//        videoView.setControllerVisibilityListener { visibility ->
//            if (visibility == View.VISIBLE) {
//                videoTitle.unFade()
//                btnFullScreenToggle.unFade()
//            } else {
//                videoTitle.fade()
//                btnFullScreenToggle.fade()
//            }
//        }

        btnFullScreenToggle.setVidzyClickListener { animateVideoToFullscreenAndBack() }

        btnBack.setVidzyClickListener { onBackPressed() }

        // fav
        btnFav.setVidzyClickListener { viewModel.switchFavStatus() }
        btnShare.setVidzyClickListener {
            viewModel.sendClickOnShare()
            sharePost(
                getString(R.string.video_share_description, viewModel.getVideoTitle())
                        + "\r\n"
                        + shareUrl()
            )
        }

        // relative videos
        initRelativeVideosList()
        relativeNoData.setData(R.string.video_related_not_found, R.string.retry) {
            viewModel.getRelativeVideos()
        }

    }

    private fun shareUrl(): String {
        return if (isBazaarVersion)
            getString(R.string.video_deep_link_url) + viewModel.videoModel.entityId
        else
            getString(R.string.video_deep_link_url) + viewModel.videoModel.entityId


    }

    private fun setVideo(video: VideoModel?) {
        video?.let {
            viewModel.setVideo(it)
            viewModel.getVideoImage()?.let { image ->
                videoImage.loadImageWithRoundedCorners(image, videoViewCornerSize)
                videoImage.show()
            }


            // check lock state
            if (viewModel.isVideoLocked()) {
                setLockedState()
            } else {
                setNotLockedState()
            }

            // check fav state
            setFavState()
            clearRelativeAdapter()
            isFullScreenForFirstTime = false
            videoTitle.unFade()
        }

    }

    private fun clearRelativeAdapter() {
        relativeVideoList.adapter?.let { adapter ->
            (adapter as RelativeVideosAdapter).clear()
        }
    }

    private fun setFavState() {
        if (viewModel.isVideoFaved()) {
            btnFav.setIcon(R.drawable.ic_like_button)
        } else {
            btnFav.setIcon(R.drawable.ic_not_like)
        }
    }

    private fun setLockedState() {
        videoLoading.stop()
        btnPlayVideo.setIcon(R.drawable.ic_lock_button)
        btnPlayVideo.setVidzyClickListener { showBuySubscriptionDialog() }
    }

    private fun setNotLockedState() {
        btnPlayVideo.setIcon(R.drawable.ic_play_button)
        btnPlayVideo.setVidzyClickListener {
            if (viewModel.isVideoReady()) {
                playVideo()
            } else {
                viewModel.getVideo()
            }
        }
    }

    private fun playVideo() {
        if (viewModel.isUserLoggedIn()) {
            viewModel.playVideo()
            btnPlayVideo.hide()
            videoView.setBackgroundResource(R.color.transparent)
        } else {
            showLoginActivity(true, getString(R.string.error_not_login_single))
        }
    }

    private fun setNotPlayVideo() {
        btnPlayVideo.show()
        videoView.setBackgroundResource(R.color.black_transparent_30)
    }

    private fun showBuySubscriptionDialog() {
        if (viewModel.isUserLoggedIn()) {
            viewModel.sendOpenSubscriptionFromSinglePage()
            SubscriptionActivity.showSubscription(this, BuildConfig.PAYMENT_SINGLE_REDIRECT_URL)
            MessageEvent(textRes = R.string.video_play_access_denied_error).showToast(this)
        } else
            showLoginActivity(true, getString(R.string.error_not_login_single))
    }


    /**
     * Player
     */
    private fun initializePlayer() {
        viewModel.initialPlayer(videoView)
//        videoView.hideController()
//        videoView.player = viewModel.getPlayer()
        setPLayerRoundCorner()
    }

    private fun setPLayerRoundCorner() {
        videoView.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setRoundRect(
                    0,
                    0,
                    view.width,
                    view.height,
                    videoViewCornerSize.toFloat()
                )
            }
        }
        videoView.clipToOutline = true
    }

    private fun hideSystemUi() {
        videoView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LOW_PROFILE
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION)
    }

    /**
     * Relative videos
     */
    private fun initRelativeVideosList() {
        val layoutManager = LinearLayoutManager(this, RecyclerView.HORIZONTAL, false)
        relativeVideoList.layoutManager = layoutManager
        relativeVideoList.itemAnimator = DefaultItemAnimator()
        relativeVideoList.setHasFixedSize(true)
        relativeVideoList.adapter = RelativeVideosAdapter(mutableListOf(), onClick = { video ->
            viewModel.sendClickOnVideo(video.title)
            if (video.isLocked())
                showBuySubscriptionDialog()
            else
                setVideo(video)
        })
    }

    /**
     * Observers
     */
    private fun initObservers() {
        viewModel.notLoggedIn.observe(this) { notLogin ->
            if (notLogin)
                showLoginActivity(true, getString(R.string.error_not_login_single))
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            // set isFullScreen flag true because os can't
            // detect it and toast bot show in middle of screen
            errorEvent.showToast(this, isFullScreen = true)
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            // set isFullScreen flag true because os can't
            // detect it and toast bot show in middle of screen
            messageEvent.showToast(this, isFullScreen = true)
        }

        viewModel.videoIsLoading.observe(this) {
            Logger.d("Video is Loading")
            videoLoading.changeState(it)
            if (it) {
                btnPlayVideo.hide()
            }
        }

        viewModel.needSubscription.observe(this) { locked ->
            if (locked) {
                videoLoading.stop()
                setNotPlayVideo()
                setLockedState()
            } else {
                setNotLockedState()
            }
        }

        viewModel.videoIsPlaying.observe(this) { isPlaying ->
            Logger.d("Video is Playing : $isPlaying")
            if (isPlaying) {
                if (!viewModel.isUserLoggedIn()) {
                    viewModel.pausePlayer()
                    showLoginActivity(true, getString(R.string.error_not_login_single))
                } else {
                    if (!isFullScreen && !isFullScreenForFirstTime)
                        animateVideoToFullscreenAndBack()
                    videoImage.gone()
                    videoLoading.stop()
                    btnPlayVideo.hide()
                }
                keepScreenOn()
            } else {
                if (!viewModel.isVideoLoading())
                //btnPlayVideo.show()
                    disableKeepScreenOn()
            }
        }

        viewModel.newVideoIsPlaying.observe(this) { title ->
            videoTitle.text = title

        }

        // Fav
        viewModel.favedStateSwitched.observe(this) { faved ->
            if (faved)
                btnFav.setIcon(R.drawable.ic_like_button)
            else
                btnFav.setIcon(R.drawable.ic_not_like)
        }

        //Relative videos
        viewModel.relativeVideosLoading.observe(this) { loading ->
            if (loading) {
                relativeVideosLoading.playAnimation()
                relativeVideosLoading.show()
                if (viewModel.isRelatedFirstPage())
                    clearRelativeAdapter()
            } else {
                relativeVideosLoading.pauseAnimation()
                relativeVideosLoading.gone()
            }
        }

        viewModel.relativeVideosNoData.observe(this) {
            if (it)
                relativeNoData.unFade()
            else
                relativeNoData.fade()
        }

        viewModel.relativeVideos.observe(this) { videos ->
            relativeVideoList.adapter?.let {
                (it as RelativeVideosAdapter).addAll(videos)
                relativeNoData.fade()
            }
        }
        viewModel.video.observe(this) {
            setVideo(it)
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemUi()
        if (viewModel.videoModelIsInitialized()) {
            viewModel.getVideo()
        }

        MusicManager.getInstance().pauseMusic()
    }

    override fun onPause() {
        super.onPause()
        viewModel.pausePlayer()
    }

    override fun onDestroy() {
        viewModel.releasePlayer()
        super.onDestroy()
    }

    override fun onBackPressed() {
        if (isFullScreen) {
            animateVideoToFullscreenAndBack()
        } else {
            showMainActivity()
        }

    }

    /**
     * Animations
     */

    private fun animateVideoToFullscreenAndBack() {
        val constraint1 = ConstraintSet()
        constraint1.clone(this, R.layout.activity_single_video)
        val constraint2 = ConstraintSet()
        constraint2.clone(this, R.layout.activity_single_video_alt)

        val transition: Transition = ChangeBounds()
        transition.addListener(object : Transition.TransitionListener {
            override fun onTransitionStart(@NonNull transition: Transition?) {}
            override fun onTransitionEnd(@NonNull transition: Transition?) {
                if (isFullScreen) {
                    isFullScreenForFirstTime = true
                    playerParent.setBackgroundResource(R.color.black)
                    videoTitle.fade()
                } else {
                    videoTitle.unFade()
                    playerParent.setBackgroundResource(R.color.transparent)
                    setPLayerRoundCorner()
                    // check relativeVideos list
                    relativeVideoList.adapter?.let {
                        if (it.itemCount == 0 && !viewModel.isRelatedVideosLoading()) {
                            relativeNoData.unFade()
                        } else {
                            relativeNoData.fade()
                        }
                    }
                }
            }

            override fun onTransitionCancel(@NonNull transition: Transition?) {}
            override fun onTransitionPause(@NonNull transition: Transition?) {}
            override fun onTransitionResume(@NonNull transition: Transition?) {}
        })
        TransitionManager.beginDelayedTransition(root, transition)
        val constraint = if (isFullScreen) constraint1 else constraint2
        constraint.applyTo(root)
        isFullScreen = !isFullScreen
//        videoView.hideController()
    }
}
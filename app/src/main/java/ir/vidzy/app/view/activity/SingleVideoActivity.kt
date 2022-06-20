package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.graphics.Outline
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.transition.ChangeBounds
import android.transition.Transition
import android.transition.TransitionManager
import android.view.View
import android.view.ViewOutlineProvider
import androidx.activity.viewModels
import androidx.annotation.NonNull
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.adapter.RelativeVideosAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.SingleVideoViewModel
import kotlinx.android.synthetic.main.activity_single_video.*


@AndroidEntryPoint
class SingleVideoActivity : BaseActivity() {

    companion object {
        private const val EXTRA_VIDEO = "video_extra"

        private const val EXTRA_VIDEO_ID = "video_extra_id"


        private const val SINGLE_VIDEO_ACTIVITY_RESULT_CODE = 11223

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

        private const val TOAST_DELAY_TIME: Long = 1000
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
                viewModel.getVideoData(getLong(EXTRA_VIDEO_ID))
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
        btnBack.setVidzyClickListener {
            if (!isFullScreen)
                onBackPressed()
        }

        // fav
        btnFav.setVidzyClickListener {
            if (!viewModel.checkLoggedInStatus()) {
                showLoginActivity(true)
                return@setVidzyClickListener
            }

            if (!isFullScreen)
                viewModel.switchFavStatus()
        }
        btnShare.setVidzyClickListener {
            if (!isFullScreen) {
                viewModel.sendClickOnShare()
                sharePost(
                    getString(R.string.video_share_description, viewModel.getVideoTitle())
                            + "\r\n"
                            + shareUrl()
                )
            }
        }

        // relative videos
        initRelativeVideosList()
    }

    private fun showRelatedNoInternetEmptyState() {
        relativeNoData.setData(R.string.error_no_network, R.string.retry) {
            hideRelatedEmptyState()
            viewModel.getRelativeVideos()
        }
        relativeNoData.show()
    }

    private fun showRelatedServerEmptyState() {
        relativeNoData.setData(R.string.error_server_timeout, R.string.retry) {
            hideRelatedEmptyState()
            viewModel.getRelativeVideos()
        }
        relativeNoData.show()
    }

    private fun hideRelatedEmptyState() {
        relativeNoData.hide()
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
        btnVideoAction.show()
        videoImage.show()
        btnVideoAction.setVidzyClickListener {
//            showBuySubscriptionDialog()
            checkPlayingVideoState()
        }
        if (isFullScreen)
            animateVideoToFullscreenAndBack()
    }

    private fun checkPlayingVideoState() {
        if (viewModel.checkLoggedInStatus()) {
            showNeedToSubscriptionDialog()
        } else {
            showNeedToLogInDialog()
        }
    }

    private fun showNeedToSubscriptionDialog() {

        DialogManager.showNotFreeVideoDialog(this,
            onActionLabel = getString(R.string.enter_to_subscription),
            onFreeVideoLabel = getString(R.string.go_to_free_videos),
            message = getString(R.string.video_need_to_subscription),
            tittle = getString(R.string.finished_subscription),
            onAction = {
                showBuySubscription()
            }, onFreeVideo = {
                showFreeVideosActivity()
            }, onClose = {})
    }

    private fun showNeedToLogInDialog() {
        DialogManager.showNotFreeVideoDialog(this,
            onActionLabel = getString(R.string.login_in_new_user),
            onFreeVideoLabel = getString(R.string.go_to_free_videos),
            message = getString(R.string.video_need_to_login),
            tittle = getString(R.string.gift_subscription),
            onAction = {
                showLoginActivityForResult(SINGLE_VIDEO_ACTIVITY_RESULT_CODE)
            }, onFreeVideo = {
                showFreeVideosActivity()
            }, onClose = {})
    }

    private fun showFreeVideosActivity() {
        val intent = Intent(this, FreeVideosActivity::class.java)
        startActivity(intent)
    }

    private fun showBuySubscription() {
        viewModel.sendOpenSubscriptionFromSinglePage()
        SubscriptionActivity.showSubscription(this, BuildConfig.PAYMENT_SINGLE_REDIRECT_URL)
        Toaster.message(this, R.string.video_play_access_denied_error)
    }


    private fun setNotLockedState() {
        btnVideoAction.hide()
    }

    private fun setPlayingState() {
        if (!isFullScreen && !isFullScreenForFirstTime)
            animateVideoToFullscreenAndBack()
        videoImage.gone()
        videoLoading.stop()
        btnVideoAction.hide()
        keepScreenOn()
    }

    /**
     * Player
     */
    private fun initializePlayer() {
        viewModel.initialPlayer(videoView)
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

    private fun removeSystemUi() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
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
            if (!isFullScreen) {
                viewModel.sendClickOnVideo(video.title)
                setVideo(video)
            }
        })
    }

    /**
     * Observers
     */
    private fun initObservers() {

/*        viewModel.notLoggedIn.observe(this) { notLogin ->
            if (notLogin) {
                showLoginActivity(true)
            }
        }*/

        viewModel.errorEvent.observe(this) { errorEvent ->
            // set isFullScreen flag true because os can't
            // detect it and toast bot show in middle of screen
            errorEvent.showToast(this, isFullScreen = true)
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            // set isFullScreen flag true because os can't
            // detect it and toast bot show in middle of screen
            Handler(Looper.getMainLooper()).postDelayed({
                messageEvent.showToast(this, isFullScreen = true)
            }, Companion.TOAST_DELAY_TIME)
        }

        viewModel.videoIsLoading.observe(this) {
            videoLoading.changeState(it)
            if (it)
                btnVideoAction.hide()
        }

        viewModel.needSubscription.observe(this) { locked ->
            if (locked) {
                setLockedState()
            } else {
                setNotLockedState()
            }
        }

        viewModel.videoIsPlaying.observe(this) { isPlaying ->
            Logger.d("Video is Playing : $isPlaying")
            if (isPlaying) {
                setPlayingState()
            } else {
                if (!viewModel.isVideoLoading())
                    disableKeepScreenOn()
            }
        }

        viewModel.videoTitleChanged.observe(this) { newTitle ->
            videoTitle.text = newTitle
        }

        viewModel.fullscreenStateChanged.observe(this) {
            if (it) {
                animateVideoToFullscreenAndBack()
            }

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

        viewModel.relativeEmptyState.observe(this) { state ->
            when (state) {
                EmptyStateCause.Internet -> showRelatedNoInternetEmptyState()
                EmptyStateCause.None -> hideRelatedEmptyState()
                else -> showRelatedServerEmptyState()
            }
        }

        viewModel.relativeVideos.observe(this) { videos ->
            relativeVideoList.adapter?.let {
                (it as RelativeVideosAdapter).addAll(videos)
                hideRelatedEmptyState()
            }
        }
        viewModel.video.observe(this) {
            setVideo(it)
        }
    }

    override fun onResume() {
        super.onResume()
        removeSystemUi()
        MusicManager.getInstance().pauseMusic()
        viewModel.checkForSubscription()
    }

    override fun onStop() {
        super.onStop()
        viewModel.pauseVideo()
    }

    override fun onBackPressed() {
        if (isFullScreen) {
            animateVideoToFullscreenAndBack()
        } else {
            showMainActivity()
        }

    }

    override fun onDestroy() {
        super.onDestroy()

        try {
            videoView.destroy()
        } catch (e: Exception) {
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
                    removeSystemUi()
                    // check relativeVideos list
                    relativeVideoList.adapter?.let {
                        if (it.itemCount == 0 && !viewModel.isRelatedVideosLoading()) {
                            relativeNoData.show()
                        } else {
                            hideRelatedEmptyState()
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
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == SINGLE_VIDEO_ACTIVITY_RESULT_CODE) {
            if (resultCode == RESULT_OK) {
                // refresh the view
                // free plan is activated
            }
            if (resultCode == RESULT_CANCELED) {

                // need to buy a subscription
                showBuySubscription()
            }
        }
    }
}
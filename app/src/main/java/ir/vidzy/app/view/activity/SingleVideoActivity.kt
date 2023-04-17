package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.transition.ChangeBounds
import android.transition.Transition
import android.transition.TransitionManager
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
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.util.removeSystemUi
import ir.vidzy.app.view.adapter.RelativeVideosAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.fragment.BaseFragment
import ir.vidzy.app.view.fragment.HlsPlayerFragment
import ir.vidzy.app.view.fragment.MpegDashPlayerFragment
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.SingleVideoViewModel
import ir.vidzy.domain.model.StreamType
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

    private var playerFragment: HlsPlayerFragment? = null

    private val viewModel: SingleVideoViewModel by viewModels()
    private var isFullScreen = false
    private var isFullScreenForFirstTime = false

    private var videoViewCornerSize = 35

    var videoModel: VideoModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_single_video)

        videoViewCornerSize = resources.getDimensionPixelSize(R.dimen.corner_radius_xxNormal)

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

        registerBtn.setVidzyClickListener {
//            viewModel.registerVideo(viewModel.videoModel.entityId, false)
            viewModel.getPlayerType(viewModel.videoModel.videoHash!!)
            registerView.gone()
        }

        btnFullScreenToggle.setVidzyClickListener {
            animateVideoToFullscreenAndBack()
        }

        btnBack.setVidzyClickListener {
            playerFragment?.onDestroy()
            if (!isFullScreen)
                onBackPressed()
//            viewModel.getWatchTime()
            /*if (!isFullScreen)
                onBackPressed()*/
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
            viewModel.updateRelatedVideos()
        }
        relativeNoData.show()
    }

    private fun showRelatedServerEmptyState() {
        relativeNoData.setData(R.string.error_server_timeout, R.string.retry) {
            hideRelatedEmptyState()
            viewModel.updateRelatedVideos()
        }
        relativeNoData.show()
    }

    private fun hideRelatedEmptyState() {
        relativeNoData.hide()
    }

    private fun shareUrl() =
        BuildConfig.DEEP_LINK_BASE_URL + BuildConfig.OPEN_VIDEO_DEEP_LINK + viewModel.videoModel.entityId

    private fun setVideo(video: VideoModel?) {
        video?.let {
            this.videoModel = video
            viewModel.videoModel = video
            viewModel.getPlayerType(video.videoHash!!)

            playerViewHolder.gone()
            viewModel.getVideoImage()?.let { image ->
                videoImage.loadImageWithRoundedCorners(image, videoViewCornerSize)
                videoImage.show()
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
        btnFav.show()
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

        DialogManager.showNeedSubscriptionDialog(this,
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
        DialogManager.showNeedSubscriptionDialog(this,
            onActionLabel = getString(R.string.login_in_new_user_dialog),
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
        GridVideoListActivity.showFreeVideosActivity(this)
    }

    private fun showBuySubscription() {
        viewModel.sendOpenSubscriptionFromSinglePage()
        SubscriptionActivity.showSubscription(
            this,
            BuildConfig.PAYMENT_SINGLE_REDIRECT_URL,
            entityId = viewModel.videoModel.entityId.toString()
        )
        Toaster.message(this, R.string.video_play_access_denied_error)
    }


    private fun setNotLockedState() {
        btnVideoAction.hide()
    }

    private fun setPlayingState() {
        /*if (!isFullScreen && !isFullScreenForFirstTime)
            animateVideoToFullscreenAndBack()*/
        videoImage.gone()
        registerView.gone()
        videoLoading.stop()
        btnVideoAction.hide()
        playerViewHolder.show()
        keepScreenOn()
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
                playerFragment?.onDestroy()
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


        viewModel.needPremiumService.observe(this) {
            if (it)
                DialogManager.showNeedPremiumDialog(this,
                    message = "اشتراک تمام شده",
                    tittle = "بیسبیسب",
                    onAction = {
                        SubscriptionActivity.showSubscription(
                            this,
                            BuildConfig.PAYMENT_REDIRECT_URL
                        )
                    }, onCancel = {
                        finish()
                    })
        }

        viewModel.hlsControllerIsVisible.observe(this) {
            if (it) {
                btnFullScreenToggle.show()
                videoTitle.unFade()
                btnFullScreenToggle.unFade()
            } else {
                videoTitle.fade()
                btnFullScreenToggle.fade()
            }
        }

        viewModel.hlsStream.observe(this) { stream ->
            stream?.link?.let {
                setPlayingState()
            }
        }

        viewModel.playerType.observe(this) { playerType ->
            when (playerType) {
                StreamType.HLS -> {
                    playerFragment = HlsPlayerFragment()
                    showFragment(playerFragment!!, R.id.playerViewHolder, true)
                    videoModel?.let {
                        viewModel.setVideo(it)
                    }
                }
                StreamType.MPEG_DASH -> {
                    btnFullScreenToggle.gone()
                    showFragment(MpegDashPlayerFragment(), R.id.playerViewHolder, true)
                    videoModel?.let {
                        viewModel.setVideo(it)
                    }
                }
            }
        }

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
            if (it) {
                btnVideoAction.hide()
                registerView.gone()
            }
        }

        viewModel.needSubscription.observe(this) { locked ->
            if (locked) {
                setLockedState()
            } else {
                setNotLockedState()
            }
        }

        viewModel.needInformationDialog.observe(this) {
            if (it) {
                DialogManager.showInformationDialog(
                    this,
                    getString(R.string.subscription_is_bought_not_active),
                    onPositive = {})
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

        viewModel.needRegisterAgain.observe(this) { state ->
            if (state) {
                registerView.show()
            } else {
                registerView.gone()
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
        removeSystemUi(window)
        MusicManager.getInstance().pauseMusic()
        viewModel.resumeVideo()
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
            override fun onTransitionStart(@NonNull transition: Transition?) {
                removeSystemUi(window)
            }

            override fun onTransitionEnd(@NonNull transition: Transition?) {
                if (isFullScreen) {
                    isFullScreenForFirstTime = true
                    playerParent.setBackgroundResource(R.color.black)
                    videoTitle.fade()
                } else {
                    videoTitle.unFade()
                    playerParent.setBackgroundResource(R.color.transparent)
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

            override fun onTransitionCancel(@NonNull transition: Transition?) {
                // it is not used
            }

            override fun onTransitionPause(@NonNull transition: Transition?) {
                // it is not used
            }

            override fun onTransitionResume(@NonNull transition: Transition?) {
                // it is not used
            }
        })
        TransitionManager.beginDelayedTransition(root, transition)
        val constraint = if (isFullScreen) constraint1 else constraint2
        constraint.applyTo(root)
        isFullScreen = !isFullScreen

        btnFav.show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == SINGLE_VIDEO_ACTIVITY_RESULT_CODE) {
            setVideo(viewModel.videoModel)
        }
    }
}
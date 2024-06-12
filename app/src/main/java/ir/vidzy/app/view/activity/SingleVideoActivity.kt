package ir.vidzy.app.view.activity

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.transition.ChangeBounds
import android.transition.Transition
import android.transition.TransitionManager
import android.util.Log
import android.view.KeyEvent
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.tonyodev.fetch2.Fetch
import com.tonyodev.fetch2.FetchConfiguration
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_KEY
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_START
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_VIDEO_MODEL_KEY
import ir.vidzy.app.util.downloader.DownloadForegroundService
import ir.vidzy.app.util.downloader.EventBusVideoModel
import ir.vidzy.app.util.extension.changeState
import ir.vidzy.app.util.extension.disableKeepScreenOn
import ir.vidzy.app.util.extension.fade
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.hide
import ir.vidzy.app.util.extension.initializeUsageTimerLocker
import ir.vidzy.app.util.extension.keepScreenOn
import ir.vidzy.app.util.extension.loadImageWithRoundedCorners
import ir.vidzy.app.util.extension.openUrlInBrowser
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.sharePost
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.showFragment
import ir.vidzy.app.util.extension.startDownloadService
import ir.vidzy.app.util.extension.stop
import ir.vidzy.app.util.extension.unFade
import ir.vidzy.app.util.removeSystemUi
import ir.vidzy.app.view.adapter.RelativeVideosAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.fragment.HlsPlayerFragment
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.SingleVideoViewModel
import ir.vidzy.domain.model.DownloadState
import ir.vidzy.domain.model.Video
import kotlinx.android.synthetic.main.activity_base_timer_is_finished.view.exitButton
import kotlinx.android.synthetic.main.activity_base_timer_is_finished.view.renewalButton
import kotlinx.android.synthetic.main.activity_collection.usageTimerLockView
import kotlinx.android.synthetic.main.activity_single_video.btnBack
import kotlinx.android.synthetic.main.activity_single_video.btnFav
import kotlinx.android.synthetic.main.activity_single_video.btnFullScreenToggle
import kotlinx.android.synthetic.main.activity_single_video.btnInnerDownload
import kotlinx.android.synthetic.main.activity_single_video.btnShare
import kotlinx.android.synthetic.main.activity_single_video.btnVideoAction
import kotlinx.android.synthetic.main.activity_single_video.downloadBtn
import kotlinx.android.synthetic.main.activity_single_video.downloadLoading
import kotlinx.android.synthetic.main.activity_single_video.playVideoButton
import kotlinx.android.synthetic.main.activity_single_video.playerParent
import kotlinx.android.synthetic.main.activity_single_video.playerViewHolder
import kotlinx.android.synthetic.main.activity_single_video.registerBtn
import kotlinx.android.synthetic.main.activity_single_video.registerView
import kotlinx.android.synthetic.main.activity_single_video.relativeNoData
import kotlinx.android.synthetic.main.activity_single_video.relativeVideoList
import kotlinx.android.synthetic.main.activity_single_video.relativeVideosLoading
import kotlinx.android.synthetic.main.activity_single_video.root
import kotlinx.android.synthetic.main.activity_single_video.transparentHolder
import kotlinx.android.synthetic.main.activity_single_video.videoImage
import kotlinx.android.synthetic.main.activity_single_video.videoLoading
import kotlinx.android.synthetic.main.activity_single_video.videoTitle
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode


@AndroidEntryPoint
class SingleVideoActivity : BaseActivity() {

    companion object {
        private const val EXTRA_VIDEO = "video_extra"
        private const val PLAYER_TYPE = "player_type"
        const val ONLINE_PLAYER_TYPE = "online_player_type"
        const val OFFLINE_PLAYER_TYPE = "offline_player_type"

        private const val EXTRA_VIDEO_ID = "video_extra_id"


        private const val SINGLE_VIDEO_ACTIVITY_RESULT_CODE = 11223

        fun showVideo(context: Context, video: VideoModel) {
            val intent = Intent(context, SingleVideoActivity::class.java)
            intent.putExtra(EXTRA_VIDEO, video)
            intent.putExtra(PLAYER_TYPE, ONLINE_PLAYER_TYPE)
            context.startActivity(intent)
        }

        fun showVideo(context: Context, videoId: Long) {
            val intent = Intent(context, SingleVideoActivity::class.java)
            intent.putExtra(EXTRA_VIDEO_ID, videoId)
            intent.putExtra(PLAYER_TYPE, ONLINE_PLAYER_TYPE)
            context.startActivity(intent)
        }


        fun showDownloadedVideo(context: Context, video: VideoModel) {
            val intent = Intent(context, SingleVideoActivity::class.java)
            intent.putExtra(EXTRA_VIDEO, video)
            intent.putExtra(PLAYER_TYPE, OFFLINE_PLAYER_TYPE)
            context.startActivity(intent)
        }

        private const val TOAST_DELAY_TIME: Long = 1000
    }

    private val ACTION_OPEN_FILM = "films"

    private var playerFragment: HlsPlayerFragment? = null

    private val viewModel: SingleVideoViewModel by viewModels()
    private var isFullScreen = false
    private var isFullScreenForFirstTime = false

    private var videoViewCornerSize = 35

    private var currentActivityType = ONLINE_PLAYER_TYPE

    var fetch: Fetch? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_single_video)

        videoViewCornerSize = resources.getDimensionPixelSize(R.dimen.corner_radius_xxNormal)

        handleIntentData()
        initViews()
        initObservers()
    }

    override fun onStart() {
        super.onStart()

        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
    }

    //its overrided for tv dpad
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        viewModel.dpadIsSelected.value = (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ||
                keyCode == KeyEvent.KEYCODE_DPAD_LEFT ||
                keyCode == KeyEvent.KEYCODE_DPAD_UP ||
                keyCode == KeyEvent.KEYCODE_DPAD_DOWN ||
                keyCode == KeyEvent.KEYCODE_DPAD_CENTER) && isFullScreen

        return super.onKeyDown(keyCode, event)

    }

    private fun handleIntentData() {

        // get game data from intent
        intent?.extras?.apply {

            if (containsKey(PLAYER_TYPE)) {
                currentActivityType = getString(PLAYER_TYPE)!!
                viewModel.setSingleActivityType(currentActivityType)
            }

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

        if (!viewModel.isLoggedIn() && currentActivityType == ONLINE_PLAYER_TYPE) {
            DialogManager.showMustLoginDialog(this, onLoginAction = {
                showLoginActivity(
                    activity = this@SingleVideoActivity,
                    finishLastActivity = true,
                    timeMillis = 300
                )
            }, onCloseAction = {
                finish()
            })
        }


        playVideoButton.setTvFocusableChange()
        playVideoButton.setVidzyClickListener {
            viewModel.apply {
                btnInnerDownload.gone()
                viewModel.sendClickOnPlayButtonEvent()
                registerVideo(videoModel.entityId)
            }
        }

        initializeUsageTimerLocker(usageTimerLockView.renewalButton, usageTimerLockView.exitButton,
            onRenewalClick = {
                usageTimerViewModel.clickOnRenewalTimerDialog()
            },
            onExitClick = {
                usageTimerViewModel.clickOnExitTimerDialog()
            })

        showFragment(HlsPlayerFragment(), R.id.playerViewHolder, true)


        registerBtn.setTvFocusableChange()
        registerBtn.setVidzyClickListener {
            viewModel.registerVideo(viewModel.videoModel.entityId)
            registerView.gone()
        }

        btnFullScreenToggle.setTvFocusableChange()
        btnFullScreenToggle.setVidzyClickListener {
            animateVideoToFullscreenAndBack()
        }

        btnInnerDownload.setTvFocusableChange()
        btnInnerDownload.setVidzyClickListener {
            Log.d("downloadVideoFile", "setVidzyClickListener ")
            viewModel.apply {
                sendClickOnInternalDownloadIcon(videoModel.title)
            }
            if (!viewModel.isLoggedIn()) {
                showLoginActivity(true)
                return@setVidzyClickListener
            }

            //check android 13 notification
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) !=
                    PackageManager.PERMISSION_GRANTED
                ) {
                    Logger.d("DownloadVideoActivity", "PERMISSION_GRANTED")
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    return@setVidzyClickListener
                }
            }
            var isExist = false
            fetch?.getDownloads() { downloads ->
                for (download in downloads) {
                    if (download.extras.getString(
                            "videoHash",
                            ""
                        ) == viewModel.videoModel.videoHash
                    ) {
                        isExist = true
                        break
                    }
                }
                viewModel.isVideoExitInDownloadList.value = isExist
            }
        }

        btnBack.setTvFocusableChange()
        btnBack.setVidzyClickListener {
            playerFragment?.onDestroy()
            if (!isFullScreen)
                onBackPressed()
//            viewModel.getWatchTime()
            /*if (!isFullScreen)
                onBackPressed()*/
        }

        // fav
        btnFav.setTvFocusableChange()
        btnFav.setVidzyClickListener {
            if (!viewModel.isLoggedIn()) {
                showLoginActivity(true)
                return@setVidzyClickListener
            }

            if (!isFullScreen)
                viewModel.switchFavStatus()
        }

        btnShare.setTvFocusableChange()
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

        // download
        downloadBtn.setVidzyClickListener {
            Log.d("downloadVideoFile", "setVidzyClickListener ")
            viewModel.apply {
                sendClickOnDownloadIcon(videoModel.title)
            }
            if (!viewModel.isLoggedIn()) {
                showLoginActivity(true)
                return@setVidzyClickListener
            }

            //check android 13 notification
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) !=
                    PackageManager.PERMISSION_GRANTED
                ) {
                    Logger.d("DownloadVideoActivity", "PERMISSION_GRANTED")
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    return@setVidzyClickListener
                }
            }
            var isExist = false
            fetch?.getDownloads() { downloads ->
                for (download in downloads) {
                    if (download.extras.getString(
                            "videoHash",
                            ""
                        ) == viewModel.videoModel.videoHash
                    ) {
                        isExist = true
                        break
                    }
                }
                viewModel.isVideoExitInDownloadList.value = isExist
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
        if (currentActivityType == ONLINE_PLAYER_TYPE) {
            video?.let {
                viewModel.videoModel = video
                viewModel.getVideoImage()?.let { image ->
                    videoImage.loadImageWithRoundedCorners(image, videoViewCornerSize)
                    videoImage.show()
                }

                if (viewModel.isMyketType) {
                    downloadBtn.gone()
                    transparentHolder.show()
                    playVideoButton.show()
                    btnInnerDownload.show()
                } else {
                    downloadBtn.show()
                    transparentHolder.gone()
                    playVideoButton.gone()
                    btnInnerDownload.gone()
                }

                if (video.videoHash == null)
                    Log.d("javad", "videoHash is null   :  ")

                val fetchConfiguration: FetchConfiguration =
                    FetchConfiguration.Builder(applicationContext)
                        .enableLogging(BuildConfig.DEBUG)
                        .build()

                fetch = Fetch.getInstance(fetchConfiguration)

                viewModel.apply { isDownloaded(videoModel.videoHash!!, fetch) }

                playerViewHolder.gone()

                // check fav state
                setFavState()
                clearRelativeAdapter()
                isFullScreenForFirstTime = false
                videoTitle.unFade()

            }
        } else {
            //
            video?.let {
                viewModel.videoModel = it
                viewModel.setVideo(video)
                setOfflineViews()
            }
        }

    }

    private fun setOfflineViews() {
        removeSystemUi(window)
        btnFav.fade()
        btnShare.fade()
        downloadBtn.gone()
        videoTitle.unFade()
        relativeVideoList.gone()
        playerViewHolder.show()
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
            showVideoPremiumDialog()
        }
        if (isFullScreen)
            animateVideoToFullscreenAndBack()
    }


    private fun setNotLockedState() {
        btnVideoAction.hide()
    }

    private fun setPlayingState() {
        if (!isFullScreen && !isFullScreenForFirstTime)
            animateVideoToFullscreenAndBack()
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
                viewModel.sendClickOnVideo(video.title, video.type)
                viewModel.sendClickOnRelatedVideo()
                playerFragment?.onDestroy()
                setVideo(video)
            }
        })
    }

    /**
     * Observers
     */
    private fun initObservers() {

        usageTimerViewModel.usageTimerIsFinished.observe(this) { isFinished ->
            if (isFinished) {
                usageTimerLockView.show()
            } else {
                usageTimerLockView.gone()
            }
        }


        viewModel.finishedFreemiumStatus.observe(this) { finishedFreemiumStatus ->
            when (finishedFreemiumStatus) {
                SingleVideoViewModel.FinishedFreemiumState.FINISHED_MOVIE -> {
                    DialogManager.showEndEpisodeOrMovieFreemiumDialog(
                        this,
                        finishedFreemiumStatus,
                        onActionClicked = {
                            viewModel.clickOnCollectionFreemiumDialog()
                            Intent(this, CollectionActivity::class.java)
                        },
                        onBuyingSubscriptionClicked = {
                            viewModel.clickOnBuySubFreemiumDialogFilmFinished()
                            SubscriptionActivity.showSubscription(
                                this,
                                BuildConfig.PAYMENT_REDIRECT_URL
                            )
                        },
                        onCloseClicked = {})
                }

                SingleVideoViewModel.FinishedFreemiumState.FINISHED_EPISODE -> {
                    DialogManager.showEndEpisodeOrMovieFreemiumDialog(
                        this,
                        finishedFreemiumStatus,
                        onActionClicked = {
                            viewModel.clickOnFilmFreemiumDialog()
                            FilmsActivity.showMoviesActivity(this) },
                        onBuyingSubscriptionClicked = {
                            viewModel.clickOnBuySubFreemiumDialogEpisodeFinished()
                            SubscriptionActivity.showSubscription(
                                this,
                                BuildConfig.PAYMENT_REDIRECT_URL
                            )
                        },
                        onCloseClicked = {})
                }
            }
        }

        viewModel.adsActionLink.observe(this) { link ->
            link?.let {
                if (it.isNotEmpty()) {
                    if (link.contains(ACTION_OPEN_FILM, ignoreCase = true)) {
                        finish()
                    }
                    if (link.contains(DEEPLINK_DOMAIN)) {
                        handleDeepLink(it, Uri.parse(it), {})
                    } else {
                        openUrlInBrowser(it)
                    }
                }
            }
        }

        viewModel.isDownloadedVideo.observe(this) { isDownloaded ->
            viewModel.apply { setVideo(videoModel) }
            downloadLoading.gone()
            if (isDownloaded) {
                downloadBtn.gone()
                setPlayingState()
                Toaster.message(
                    this,
                    R.string.video_downloaded_is_playing,
                    Toast.LENGTH_LONG,
                    false
                )
            }
        }

        viewModel.hasPremiumService.observe(this) { hasPremium ->

        }

        viewModel.isVideoExitInDownloadList.observe(this) {
            if (it)
                Toaster.message(this, R.string.single_video_video_is_exist, Toast.LENGTH_LONG)
            else {
                DialogManager.showConfirmationDialog(
                    this,
                    getString(R.string.single_do_you_want_to_download),
                    onPositive = {
                        viewModel.getDownloadDetail()
                    },
                    onNegative = {})
            }
        }

        viewModel.isPermitToDownload.observe(this) { isPermitToDownload ->

            if (isPermitToDownload) {

                viewModel.sendStartDownloadVideo()

                Logger.d("download link is :  $isPermitToDownload")
                downloadLoading.gone()
                downloadBtn.unFade()


                val downloadIntent =
                    Intent(this, DownloadForegroundService::class.java)

                downloadIntent.putExtra(
                    DOWNLOAD_COMMAND_KEY,
                    DOWNLOAD_COMMAND_START
                )

                downloadIntent.putExtra(
                    DOWNLOAD_VIDEO_MODEL_KEY,
                    Video(
                        viewModel.videoModel.postId,
                        viewModel.videoModel.entityId,
                        viewModel.videoModel.type,
                        viewModel.videoModel.title,
                        null,
                        0,
                        false,
                        viewModel.videoModel.image,
                        false,
                        viewModel.videoModel.videoHash,
                        viewModel.videoModel.ageRange,
                        viewModel.videoModel.publishYear,
                        viewModel.videoModel.order,
                        viewModel.videoModel.duration,
                        DownloadState.IS_DOWNLOADING,
                        0,
                        viewModel.downloadVideoSize.toLong(),
                        "it"
                    )
                )

                applicationContext.startDownloadService(downloadIntent)
            }
        }

        viewModel.needDownloadPremiumService.observe(this) {
            DialogManager.showNeedPremiumDialog(this,
                getString(R.string.dialog_need_premium_description_download),
                getString(R.string.dialog_need_premium_tittle_download),

                onAction = {
                    viewModel.sendClickOnYesPremiumDownloadDialog()
                    SubscriptionActivity.showSubscription(
                        this,
                        BuildConfig.PAYMENT_REDIRECT_URL
                    )
                    finish()
                }, onCancel = {
                    viewModel.sendClickOnNoPremiumDownloadDialog()
                })
        }


        viewModel.needWatchingPremiumService.observe(this) {
            if (it) {
                setLockedState()
                showVideoPremiumDialog(true)
            } else {
                setNotLockedState()
            }
        }

        viewModel.needRegisterVideoPremiumService.observe(this) {
            if (it) {
                setLockedState()
                showVideoPremiumDialog()
            } else {
                setNotLockedState()
            }
        }

        viewModel.hlsControllerIsVisible.observe(this) {
            if (it) {
                btnFullScreenToggle.show()
                if (!viewModel.isAdVideo)
                    videoTitle.unFade()
                btnFullScreenToggle.unFade()
                if (viewModel.isMyketType) {
                    btnInnerDownload.show()
                    btnInnerDownload.unFade()
                }
            } else {
                videoTitle.fade()
                btnFullScreenToggle.fade()
                btnInnerDownload.fade()
            }
        }

        viewModel.hlsStream.observe(this) { stream ->
            stream?.link?.let {
                setPlayingState()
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
                transparentHolder.gone()
                playVideoButton.gone()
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

        //download icon src
        viewModel.videoIsDownloading.observe(this) {
            if (currentActivityType == ONLINE_PLAYER_TYPE) {
                if (it)
                    downloadBtn.setIcon(R.drawable.ic_download_off)
                else
                    downloadBtn.setIcon(R.drawable.ic_download)
            }
        }


    }

    private fun showVideoPremiumDialog(finishPage: Boolean = false) {
        DialogManager.showNeedPremiumDialog(this,
            getString(R.string.dialog_need_premium_description),
            getString(R.string.dialog_need_premium_tittle),

            onAction = {
                viewModel.sendClickOnYesPremiumTimeDialog()
                SubscriptionActivity.showSubscription(
                    this,
                    BuildConfig.PAYMENT_REDIRECT_URL
                )
            }, onCancel = {
                viewModel.sendClickOnNoPremiumTimeDialog()
                viewModel.apply {
                    if (finishPage)
                        finish()
                }
            })
    }

    override fun onResume() {
        super.onResume()
        removeSystemUi(window)
        MusicManager.getInstance().pauseMusic()
        viewModel.resumeVideo()
        usageTimerViewModel.checkAppUsageTimer()
    }

    override fun onStop() {
        super.onStop()
        viewModel.pauseVideo()

        if (EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().unregister(this)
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
            viewModel.releaseExo()
        } catch (e: Exception) {
            Logger.d(Log.getStackTraceString(e))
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
            override fun onTransitionStart(transition: Transition?) {
                removeSystemUi(window)
            }

            override fun onTransitionEnd(transition: Transition?) {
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
                    viewModel.isDownloadedVideo.value?.let {
                        if (it) {
                            downloadBtn.gone()
                            downloadLoading.gone()
                        }
                    }

                    if (currentActivityType == OFFLINE_PLAYER_TYPE)
                        setOfflineViews()



                    if (viewModel.isMyketType) {
                        downloadBtn.gone()
                        btnInnerDownload.show()
                        transparentHolder.show()
                        playVideoButton.show()
                    } else {
                        downloadBtn.show()
                        btnInnerDownload.gone()
                        transparentHolder.gone()
                        playVideoButton.gone()
                    }
                    transparentHolder.gone()
                    playVideoButton.gone()
                }
            }

            override fun onTransitionCancel(transition: Transition?) {
                // it is not used
            }

            override fun onTransitionPause(transition: Transition?) {
                // it is not used
            }

            override fun onTransitionResume(transition: Transition?) {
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

    //updating download icon item using service
    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onMessageEvent(event: EventBusVideoModel?) {
        event?.let {
            if (viewModel.videoModel.videoHash == event.videoHash && !event.isFinished) {
                downloadLoading.show()
                downloadBtn.fade()
            } else {
                downloadBtn.unFade()
                downloadLoading.gone()
            }
        } ?: kotlin.run {
            downloadBtn.unFade()
            downloadLoading.gone()
        }
    }


    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            var isExist = false
            fetch?.getDownloads() { downloads ->
                for (download in downloads) {
                    if (download.extras.getString(
                            "videoHash",
                            ""
                        ) == viewModel.videoModel.videoHash
                    ) {
                        isExist = true
                        break
                    }
                }
                viewModel.isVideoExitInDownloadList.value = isExist
            }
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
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
import android.util.Log
import android.util.TypedValue
import android.view.KeyEvent
import android.view.View
import android.view.View.OnFocusChangeListener
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.tonyodev.fetch2.Fetch
import com.tonyodev.fetch2.FetchConfiguration
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivitySingleVideoBinding
import ir.vidzy.app.model.CommentModel
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.ActivityInfoModel
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_KEY
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_START
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_VIDEO_MODEL_KEY
import ir.vidzy.app.util.downloader.DownloadForegroundService
import ir.vidzy.app.util.downloader.EventBusVideoModel
import ir.vidzy.app.util.extension.fade
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.initializeUsageTimerLocker
import ir.vidzy.app.util.extension.loadImage
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.sharePost
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.startDownloadService
import ir.vidzy.app.util.extension.unFade
import ir.vidzy.app.util.removeSystemUi
import ir.vidzy.app.view.adapter.CommentAdapter
import ir.vidzy.app.view.adapter.RelativeVideosAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.CommentViewModel
import ir.vidzy.app.viewmodel.SingleVideoViewModel
import ir.vidzy.domain.model.DownloadState
import ir.vidzy.domain.model.Video
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode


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


        fun showDownloadedVideo(context: Context, video: VideoModel) {
            val intent = Intent(context, SingleVideoActivity::class.java)
            intent.putExtra(EXTRA_VIDEO, video)
            context.startActivity(intent)
        }

        private const val TOAST_DELAY_TIME: Long = 1000
    }

    private val ACTION_OPEN_FILM = "films"


    private val viewModel: SingleVideoViewModel by viewModels()
    private val commentViewmodel: CommentViewModel by viewModels()


    var fetch: Fetch? = null

    lateinit var binding: ActivitySingleVideoBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySingleVideoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        handleIntentData()
        initViews()
        initObservers()
    }

    override fun onRestart() {
        super.onRestart()

        viewModel.apply {
            userCanWatch(videoModel.entityId)
        }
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
                keyCode == KeyEvent.KEYCODE_DPAD_CENTER)

        return super.onKeyDown(keyCode, event)

    }

    private fun handleIntentData() {

        // get game data from intent
        intent?.extras?.apply {
            if (containsKey(EXTRA_VIDEO)) {
                setVideoDetail(getParcelable(EXTRA_VIDEO))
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

        binding.favouriteTextView.setTextSize(
            TypedValue.COMPLEX_UNIT_PX,
            resources.getDimension(R.dimen.text_size_normal)
        )

        initCommentList()

        binding.moreCommentsTextView.setVidzyClickListener {
            viewModel.getVideoEntityId().let {
                commentViewmodel.clickOnShowMoreComments()
                commentViewmodel.getAllComments(it)
            }
        }

        binding.writeCommentEditText.setOnFocusChangeListener(object : OnFocusChangeListener {
            override fun onFocusChange(p0: View?, hasFocus: Boolean) {
                if (hasFocus) {
                    if (!viewModel.isLoggedIn()) {
                        commentViewmodel.clickOnCommentNotLogin()
                        binding.writeCommentEditText.clearFocus()
                        DialogManager.showMustLoginDialog(
                            this@SingleVideoActivity,
                            onLoginAction = {
                                showLoginActivity(false)
                            },
                            onCloseAction = {},
                            description = resources.getString(R.string.layout_must_login_comment)
                        )
                    }
                }
            }
        })

        binding.sendIcon.setVidzyClickListener {
            if (!binding.writeCommentEditText.text.isNullOrBlank())
                viewModel.apply {
                    commentViewmodel.comment(
                        entityId = getVideoEntityId(),
                        getVideoPostId(),
                        binding.writeCommentEditText.text.toString()
                    )
                }
        }

        binding.playVideoButton.setVidzyClickListener {
            if (viewModel.needTryAgainToWatch.value == false) {
                viewModel.sendClickOnPlayButtonEvent()
                if (viewModel.isLoggedIn())
                    if (viewModel.isDownloadedVideo.value?.let { it } ?: run { false })
                        PlayVideoActivity.showOfflineVideo(this, viewModel.videoModel)
                    else
                        PlayVideoActivity.showVideo(this, viewModel.videoModel)
                else {
                    DialogManager.showMustLoginDialog(this, onLoginAction = {
                        showLoginActivity(false)
                    }, onCloseAction = {

                    })
                }
            } else {
                viewModel.checkWatchingAndGetRelativeVideos()
                }, description = resources.getString(R.string.layout_must_login_watch))
            }
        }

        binding.buySubscriptionButton.setVidzyClickListener {
            viewModel.sendOpenSubscriptionFromSinglePage()
            SubscriptionActivity.showSubscription(this, BuildConfig.PAYMENT_REDIRECT_URL)
        }

        initializeUsageTimerLocker(binding.usageTimerLockView.renewalButton,
            binding.usageTimerLockView.exitButton,
            onRenewalClick = {
                usageTimerViewModel.clickOnRenewalTimerDialog()
            },
            onExitClick = {
                usageTimerViewModel.clickOnExitTimerDialog()
            })


        binding.btnBack.setTvFocusableChange()
        binding.btnBack.setVidzyClickListener {
            onBackPressed()
//            viewModel.getWatchTime()
            /*if (!isFullScreen)
                onBackPressed()*/
        }

        // fav
        binding.btnFav.setTvFocusableChange()
        binding.btnFav.setVidzyClickListener {
            if (!viewModel.isLoggedIn()) {
                showLoginActivity(true)
                return@setVidzyClickListener
            }

            viewModel.switchFavStatus()
        }

        binding.btnShare.setTvFocusableChange()
        binding.btnShare.setVidzyClickListener {
            viewModel.sendClickOnShare()
            sharePost(
                getString(R.string.video_share_description, viewModel.getVideoTitle())
                        + "\r\n"
                        + shareUrl()
            )

        }

        // download
        binding.downloadBtn.setVidzyClickListener {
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


        binding.activityInfoLike?.root?.setVidzyClickListener {
            viewModel.likeOrRemoveProduct()
        }

        binding.activityInfoDislike?.root?.setVidzyClickListener {
            viewModel.dislikeOrRemoveProduct()
        }

    }

    private fun shareUrl() =
        BuildConfig.DEEP_LINK_BASE_URL + BuildConfig.OPEN_VIDEO_DEEP_LINK + viewModel.videoModel.entityId

    private fun setVideoDetail(video: VideoModel?) {
        video?.let {
            viewModel.videoModel = video
            viewModel.setVideo(video)
            viewModel.getVideoImage()?.let { image ->
                binding.videoImage.loadImage(image)
                binding.videoImage.show()
            } ?: run {

            }

            video.description?.let {
                binding.videoDescriptionTextView.text = it
            } ?: run {
                binding.videoDescriptionTextView.gone()
            }

            video.ageRange?.let {
                if (it > 0) {
                    binding.ageRangeDescriptionTextView.show()
                    binding.ageRangeTextView.show()
                    binding.ageRangeDescriptionTextView.text =
                        getString(R.string.serial_age_rage_description, it.toString())
                    binding.ageRangeTextView.text = " +" + "$it "
                } else {
                    binding.ageRangeDescriptionTextView.gone()
                    binding.ageRangeTextView.gone()
                }
            } ?: run {
                binding.ageRangeDescriptionTextView.gone()
                binding.ageRangeTextView.gone()
            }

            val fetchConfiguration: FetchConfiguration =
                FetchConfiguration.Builder(applicationContext)
                    .enableLogging(BuildConfig.DEBUG)
                    .build()

            fetch = Fetch.getInstance(fetchConfiguration)

            viewModel.apply { isDownloaded(videoModel.videoHash!!, fetch) }


            // check fav state
            setFavState()
            binding.videoTitle.unFade()

            // get Comments
            if (viewModel.isMovie())
                commentViewmodel.getAllComments(it.entityId)

        }


    }


    private fun setFavState() {
        binding.btnFav.show()
        if (viewModel.isVideoFaved()) {
            binding.btnFav.setIcon(R.drawable.ic_like_button)
        } else {
            binding.btnFav.setIcon(R.drawable.ic_not_like)
        }
    }

    private fun initCommentList() {
        if (viewModel.isMovie()) {
            val layoutManager = LinearLayoutManager(this)
            layoutManager.isAutoMeasureEnabled = true
            binding.commentsList.layoutManager = layoutManager
            binding.commentsList.itemAnimator = DefaultItemAnimator()
            binding.commentsList.adapter = CommentAdapter(arrayListOf(), onClick = { comment ->
            }, onDisLikeClicked = { comment ->
                if (viewModel.isLoggedIn())
                    commentViewmodel.disLikeOrRemoveDisLikeComment(comment.copy())
                else {
                    commentViewmodel.commentActionNotLogin()
                    DialogManager.showMustLoginDialog(
                        this@SingleVideoActivity,
                        onLoginAction = {
                            showLoginActivity(false)
                        },
                        onCloseAction = {},
                        description = resources.getString(R.string.layout_must_login_comment_action)
                    )
                }
            }, onLikeClicked = { comment ->
                if (viewModel.isLoggedIn())
                    commentViewmodel.likeOrRemoveLikeComment(comment.copy())
                else {
                    commentViewmodel.commentActionNotLogin()
                    DialogManager.showMustLoginDialog(
                        this@SingleVideoActivity,
                        onLoginAction = {
                            showLoginActivity(false)
                        },
                        onCloseAction = {},
                        description = resources.getString(R.string.layout_must_login_comment_action)
                    )
                }
            })
        } else
            binding.commentHolder.gone()
    }


    /**
     * Relative videos
     */
    private fun initRelativeVideosList() {
        val layoutManager = LinearLayoutManager(this, RecyclerView.HORIZONTAL, true)
        binding.relativeVideoList.layoutManager = layoutManager
        binding.relativeVideoList.itemAnimator = DefaultItemAnimator()
        binding.relativeVideoList.setHasFixedSize(true)
        binding.relativeVideoList.adapter =
            RelativeVideosAdapter(mutableListOf(), onClick = { video ->
                viewModel.sendClickOnRelatedVideo()
                showVideo(this, video)
            })
    }

    /**
     * Observers
     */
    private fun initObservers() {

        viewModel.loading.observe(this) {
            if (it)
                binding.playVideoLoading.show()
            else
                binding.playVideoLoading.gone()
        }

        usageTimerViewModel.usageTimerIsFinished.observe(this) { isFinished ->
            if (isFinished) {
                binding.usageTimerLockView.root.show()
                binding.usageTimerLockView.renewalButton.requestFocus()
            } else {
                binding.usageTimerLockView.root.gone()
            }
        }

        viewModel.isDownloadedVideo.observe(this) { isDownloaded ->
//            viewModel.apply { setVideo(videoModel) }
            binding.downloadLoading.gone()
            if (isDownloaded) {
                binding.downloadBtn.show()
                binding.downloadTextView.show()
                binding.downloadTextView.text = getString(R.string.single_is_download_video)
                binding.downloadBtn.setIcon(R.drawable.ic_downloaded)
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
                binding.downloadLoading.gone()
                binding.downloadBtn.unFade()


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

        commentViewmodel.updatedCommentModel.observe(this) {
            updateComment(it)
        }

        commentViewmodel.newCommentModel.observe(this) {
            addNewComment(it)
        }

        commentViewmodel.loading.observe(this) { isLoading ->
            if (isLoading) {
                showLoadingDialog()
            } else {
                hideLoadingDialog()
            }
        }

        commentViewmodel.messageEvent.observe(this) {
            binding.writeCommentEditText.setText("")
            it.showToast(this)
        }

        commentViewmodel.errorEvent.observe(this) {
            it.showToast(this)
        }

        commentViewmodel.comments.observe(this) { comments ->

            if (commentViewmodel.hasMoreComments)
                binding.moreCommentsViews.show()
            else {
                binding.moreCommentsViews.gone()
            }
            if (!comments.isNullOrEmpty()) {

                binding.commentsList.adapter?.let {
                    (it as CommentAdapter).updateList(comments)
                }


            }
        }

        /*                viewModel.needWatchingPremiumService.observe(this) {
                            if (it) {
                                setLockedState()
                                showVideoPremiumDialog(true)
                            } else {
                                setNotLockedState()
                            }
                        }*/

/*        viewModel.needPremiumSubscriptionToWatch.observe(this) {
            if (it) {
                binding.playVideoButton.gone()
                binding.tryAgainImageView.gone()
                binding.playVideoImageView.gone()
                binding.buySubscriptionButton.show()
            } else {
                binding.playVideoButton.show()
                binding.tryAgainImageView.gone()
                binding.playVideoImageView.show()
                binding.buySubscriptionButton.gone()
            }
        }

        viewModel.needTryAgainToWatch.observe(this) {
            if (it) {
                binding.playVideoButton.show()
                binding.tryAgainImageView.show()
                binding.playVideoImageView.gone()
            } else {
                binding.tryAgainImageView.gone()
            }
        }*/


        viewModel.userCanWatch.observe(this) { (needTryAgainToWatch, needPremiumSubscriptionToWatch) ->

            if (needPremiumSubscriptionToWatch == true) {
                binding.playVideoButton.gone()
                binding.tryAgainImageView.gone()
                binding.playVideoImageView.gone()
                binding.buySubscriptionButton.show()
            }
            if (needTryAgainToWatch == true) {
                binding.playVideoImageView.gone()
                binding.buySubscriptionButton.gone()
                binding.playVideoButton.show()
                binding.tryAgainImageView.show()
            } else {
                binding.playVideoButton.show()
                binding.tryAgainImageView.gone()
                binding.playVideoImageView.show()
                binding.buySubscriptionButton.gone()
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



        viewModel.needInformationDialog.observe(this) {
            if (it) {
                DialogManager.showInformationDialog(
                    this,
                    getString(R.string.subscription_is_bought_not_active),
                    onPositive = {})
            }
        }

        viewModel.videoTitleChanged.observe(this) { newTitle ->
            binding.videoTitle.text = newTitle
        }


        // Fav
        viewModel.favedStateSwitched.observe(this) { faved ->
            if (faved)
                binding.btnFav.setIcon(R.drawable.ic_like_button)
            else
                binding.btnFav.setIcon(R.drawable.ic_not_like)
        }

        //Relative videos
        viewModel.relativeVideosLoading.observe(this) { loading ->
            if (loading) {
                binding.relativeVideosLoading.playAnimation()
                binding.relativeVideosLoading.show()
            } else {
                binding.relativeVideosLoading.pauseAnimation()
                binding.relativeVideosLoading.gone()
            }
        }


        viewModel.relativeVideos.observe(this) { videos ->
            binding.relativeVideoList.adapter?.let {
                (it as RelativeVideosAdapter).addAll(videos)
            }
            if (videos.size > 0) {
                binding.txtRelativeVideosHeader.show()
                binding.relativeVideoList.show()
            } else {
                binding.txtRelativeVideosHeader.gone()
                binding.relativeVideoList.gone()
            }
        }

        viewModel.video.observe(this) {
            setVideoDetail(it)
        }

        //download icon src
        viewModel.videoIsDownloading.observe(this) {
            if (it)
                binding.downloadBtn.setIcon(R.drawable.ic_download_off)
            else
                binding.downloadBtn.setIcon(R.drawable.ic_download)

        }


        viewModel.activityInfoModel.observe(this) {
            initializeActivityInfo(it)
        }


    }

    private fun initializeActivityInfo(activityInfoModel: ActivityInfoModel) {

        binding.activityInfoLike?.root?.show()
        binding.activityInfoDislike?.root?.show()

        binding.activityInfoLike?.countTextView?.text = activityInfoModel.numOfLikes.toString()
        binding.activityInfoDislike?.countTextView?.text =
            activityInfoModel.numOfDisLikes.toString()

        binding.activityInfoLike?.iconImageView?.setImageResource(
            if (activityInfoModel.liked) R.drawable.ic_like_white
            else R.drawable.ic_like_purple
        )

        binding.activityInfoDislike?.iconImageView?.setImageResource(
            if (activityInfoModel.disliked) R.drawable.ic_dislike_white
            else R.drawable.ic_dislike_purple
        )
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

        if (EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().unregister(this)
    }

    override fun onBackPressed() {
        showMainActivity()


    }

    override fun onDestroy() {
        super.onDestroy()
        try {
        } catch (e: Exception) {
            Logger.d(Log.getStackTraceString(e))
        }
    }

    fun updateComment(commentModel: CommentModel) {
        val currentList =
            (binding.commentsList.adapter as CommentAdapter).differ.currentList
        val copyList = ArrayList(currentList.map { it.copy() })

        val newList = copyList.map {
            if (it.id == commentModel.id) {
                commentModel.apply {
                    it.numOfLikes = numOfLikes
                    it.numOfDislikes = numOfDislikes
                    it.liked = liked
                    it.disliked = disliked
                }
            } else {
                it
            }
        }.toList()
        (binding.commentsList.adapter as CommentAdapter).submitList(newList)
    }

    private fun addNewComment(commentModel: CommentModel) {
        val currentList =
            (binding.commentsList.adapter as CommentAdapter).differ.currentList
        val copyList = ArrayList(currentList.map { it.copy() })

        val newList = arrayListOf(commentModel) + copyList
        (binding.commentsList.adapter as CommentAdapter).submitList(newList)

        lifecycleScope.launch {
            delay(400)
            binding.commentsList.smoothScrollToPosition(0)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == SINGLE_VIDEO_ACTIVITY_RESULT_CODE) {
            setVideoDetail(viewModel.videoModel)
        }
    }

    //updating download icon item using service
    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onMessageEvent(event: EventBusVideoModel?) {
        event?.let {
            if (viewModel.videoModel.videoHash == event.videoHash && !event.isFinished) {
                binding.downloadLoading.show()
                binding.downloadTextView.text = "در حال دانلود"
                binding.downloadBtn.fade()
            } else {
                binding.downloadBtn.unFade()
                binding.downloadLoading.gone()
            }
        } ?: kotlin.run {
            binding.downloadBtn.unFade()
            binding.downloadLoading.gone()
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
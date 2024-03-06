package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import com.tonyodev.fetch2.Download
import com.tonyodev.fetch2.Error
import com.tonyodev.fetch2.Fetch
import com.tonyodev.fetch2.FetchConfiguration
import com.tonyodev.fetch2.FetchListener
import com.tonyodev.fetch2core.DownloadBlock
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.util.downloader.DownloadConstants
import ir.vidzy.app.util.downloader.DownloadForegroundService
import ir.vidzy.app.util.downloader.EventBusDownloadModel
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.initializeUsageTimerLocker
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.startDownloadService
import ir.vidzy.app.util.removeSystemUi
import ir.vidzy.app.view.adapter.DownloadVideoAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.DownloadVideoViewModel
import ir.vidzy.domain.model.DownloadState
import kotlinx.android.synthetic.main.activity_base_timer_is_finished.view.exitButton
import kotlinx.android.synthetic.main.activity_base_timer_is_finished.view.renewalButton
import kotlinx.android.synthetic.main.activity_collection.usageTimerLockView
import kotlinx.android.synthetic.main.activity_download_video.*
import kotlinx.android.synthetic.main.activity_download_video.btnBack
import kotlinx.android.synthetic.main.activity_download_video.downloadsList
import kotlinx.android.synthetic.main.activity_download_video.videoFullScreenNoData
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode


@AndroidEntryPoint
class DownloadVideoActivity : BaseActivity(), FetchListener {

    private val viewModel: DownloadVideoViewModel by viewModels()
    lateinit var downloadAdapter: DownloadVideoAdapter

    private var fetch: Fetch? = null


    enum class State {
        NORMAL_MODE, OFFLINE_MODE
    }


    private var activityMode: State? = null

    companion object {

        private const val ACTIVITY_TYPE = "activity_type"

        fun showDownloadActivity(context: Context, activityMode: State) {
            val intent = Intent(context, DownloadVideoActivity::class.java)
            intent.putExtra(ACTIVITY_TYPE, activityMode)
            context.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_download_video)

        handleActivityTypeIntent()
        removeSystemUi(window)
        initViews()
        initObservers()
    }

    private fun handleActivityTypeIntent() {
        try {
            activityMode = intent.getSerializableExtra(ACTIVITY_TYPE)!! as State
        } catch (e: Exception) {
            activityMode = State.NORMAL_MODE
        }

        if (activityMode == DownloadVideoActivity.State.OFFLINE_MODE)
            viewModel.startCheckInternetTimer()
    }

    override fun onStart() {
        super.onStart()

        EventBus.getDefault().register(this);
    }

    override fun onResume() {
        super.onResume()
        viewModel.getAllDownloadsVideos(fetch)
        fetch?.addListener(this)
        viewModel.updateActiveSubscriptionStatus()
    }

    override fun onBackPressed() {
        super.onBackPressed()

        if (isTaskRoot) {
            startActivity(Intent(this, MainActivity::class.java))
        }
        finish()
    }

    override fun onPause() {
        super.onPause()
        fetch?.removeListener(this)
    }

    override fun onStop() {
        super.onStop()

        EventBus.getDefault().unregister(this);
    }

    fun initViews() {

        initializeUsageTimerLocker(
            usageTimerLockView.renewalButton,
            usageTimerLockView.exitButton,
            onRenewalClick = {
                usageTimerViewModel.clickOnRenewalTimerDialog()
            },
            onExitClick = {
                usageTimerViewModel.clickOnExitTimerDialog()
            })

        val fetchConfiguration: FetchConfiguration =
            FetchConfiguration.Builder(applicationContext)
                .enableLogging(BuildConfig.DEBUG)
                .build()

        fetch = Fetch.getInstance(fetchConfiguration)

        configDownloadEmptyState()

        downloadsList.layoutManager =
            RtlGridLayoutManager(this, 2, LinearLayoutManager.VERTICAL, false)
        downloadsList.itemAnimator = DefaultItemAnimator()
        downloadsList.setHasFixedSize(true)

        val itemWidth =
            (windowManager.defaultDisplay.width - 2 * resources.getDimensionPixelSize(R.dimen.margin_padding_tiny)) / 2


        downloadAdapter = DownloadVideoAdapter(
            (itemWidth / 2.5).toInt(), arrayListOf(),
            onStartClick = { video, position ->

                if (video.downloadState != DownloadState.DOWNLOAD_COMPLETED) {
                    if (!viewModel.isLoggedIn()) {
                        showLoginActivity(true)
                        return@DownloadVideoAdapter
                    } else {
                        viewModel.hasPremiumService.value?.let {
                            if (!it) {
                                DialogManager.showNeedPremiumDialog(this,
                                    getString(R.string.dialog_need_premium_description_download),
                                    getString(R.string.dialog_need_premium_tittle_resume_download),

                                    onAction = {
                                        SubscriptionActivity.showSubscription(
                                            this,
                                            BuildConfig.PAYMENT_REDIRECT_URL
                                        )
                                    }, onCancel = {
                                    })

                                return@DownloadVideoAdapter
                            }
                        }

                    }
                }

                when (video.downloadState) {
                    DownloadState.DOWNLOAD_COMPLETED -> {
                        viewModel.apply {
                            val mode = isInternetConnected.value?.let {
                                if (it) "online" else "offline"
                            } ?: kotlin.run {
                                "online"
                            }
                            sendClickOnPlayDownloadedVideo(video.name, mode)
                        }
                        SingleVideoActivity.showDownloadedVideo(this, video.toPresentation())
                    }


                    DownloadState.IS_DOWNLOADING -> {
                        viewModel.apply {
                            val mode = isInternetConnected.value?.let {
                                if (it) "online" else "offline"
                            } ?: kotlin.run {
                                "online"
                            }
                            sendClickOnPauseDownloadingVideo(video.name, mode)
                        }
                        val downloadIntent = Intent(this, DownloadForegroundService::class.java)
                        downloadIntent.putExtra(
                            DownloadConstants.DOWNLOAD_COMMAND_KEY,
                            DownloadConstants.DOWNLOAD_COMMAND_PAUSE
                        )
                        downloadIntent.putExtra(
                            DownloadConstants.DOWNLOAD_VIDEO_MODEL_KEY,
                            video
                        )

                        applicationContext.startDownloadService(downloadIntent)
                    }

                    else -> {
                        viewModel.apply {
                            val mode = isInternetConnected.value?.let {
                                if (it) "online" else "offline"
                            } ?: kotlin.run {
                                "online"
                            }
                            sendClickOnResumeDownloadingVideo(video.name, mode)
                        }
                        val downloadIntent = Intent(this, DownloadForegroundService::class.java)
                        downloadIntent.putExtra(
                            DownloadConstants.DOWNLOAD_COMMAND_KEY,
                            DownloadConstants.DOWNLOAD_COMMAND_RESUME
                        )
                        downloadIntent.putExtra(
                            DownloadConstants.DOWNLOAD_VIDEO_MODEL_KEY,
                            video
                        )

                        applicationContext.startDownloadService(downloadIntent)
                    }
                }
            }, onRemoveClick = { video, position ->
                if (video.downloadState == DownloadState.IS_DOWNLOADING) {
                    Toaster.message(
                        this,
                        getString(R.string.activity_download_remove_impossible),
                        Toast.LENGTH_LONG
                    )
                    return@DownloadVideoAdapter
                }
                val mode = viewModel.isInternetConnected.value?.let {
                    if (it) "online" else "offline"
                } ?: kotlin.run {
                    "online"
                }
                viewModel.apply {
                    sendClickOnRemoveDownloadedVideo(video.name, mode)
                }
                DialogManager.showConfirmationDialog(
                    this,
                    "میخوای این ویدیو رو پاک کنی ؟ ",
                    onPositive = {
                        fetch?.remove(video.downloadId)
                        fetch?.delete(video.downloadId)
                        applicationContext.deleteFile(video.videoHash)
                        viewModel.getAllDownloadsVideos(fetch)
                    },
                    onNegative = {
                    })
            })
        downloadsList.adapter = downloadAdapter

        btnBack.setTvFocusableChange()
        btnBack.setVidzyClickListener {
            onBackPressed()
        }
    }

    fun initObservers() {

        usageTimerViewModel.usageTimerIsFinished.observe(this) { isFinished ->
            if (isFinished) {
                usageTimerLockView.show()
            } else {
                usageTimerLockView.gone()
            }
        }

        viewModel.videos.observe(this) { videos ->
            if (videos.isNotEmpty()) {
                downloadsList.adapter?.let {
                    videoFullScreenNoData.gone()
                    (it as DownloadVideoAdapter).updateDownloadListItems(videos)
                }
            } else {
                videoFullScreenNoData.show()
            }
        }

        viewModel.isInternetConnected.observe(this) {
            if (it)
                Toaster.message(this, "به نظر میرسه اینترنتت وصل شده")
        }
    }

    private fun configDownloadEmptyState() {
        videoFullScreenNoData.setData(
            R.drawable.bg_download_empty_full_screen,
            R.string.error_download_is_empty,
            R.string.retry, backClickListener = {
                finish()
            }, buttonClickListener = {
            }, actionVisibility = false
        )
        videoFullScreenNoData.gone()
    }

    private fun updateRecyclerAdapter(position: Int, downloadedPercent: Int, videoSize: Long) {
        val viewHolder = getRecyclerViewHolder(position)
        viewHolder?.updateProgressBar(downloadedPercent, videoSize)
    }

    private fun getRecyclerViewHolder(position: Int): DownloadVideoAdapter.DownloadViewHolder? {
        val holder = downloadsList.findViewHolderForAdapterPosition(position)
        return if (holder != null) holder as DownloadVideoAdapter.DownloadViewHolder else null
    }


    //updating list item using service
    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onMessageEvent(event: EventBusDownloadModel?) {
        /*        event?.let {
                    var position: Int? = null
                    for (i in 0 until downloadAdapter.getRecyclerviewList().size) {
                        if (downloadAdapter.getRecyclerviewList()[i].entityId == it.entityId) {
                            position = i
                        }
                    }

                    position?.let { position ->
                        updateRecyclerAdapter(position, it.percent)
                    }

                }*/
    }


    override fun onAdded(download: Download) {
        Logger.d("newDDD", "onAdded")

    }

    override fun onCancelled(download: Download) {
        Logger.d("newDDD", "onCancelled")
    }

    override fun onCompleted(download: Download) {
        Logger.d("newDDD", "onCompleted")
        viewModel.getAllDownloadsVideos(fetch)
    }

    override fun onDeleted(download: Download) {
        Logger.d("newDDD", "onDeleted")
    }

    override fun onDownloadBlockUpdated(
        download: Download,
        downloadBlock: DownloadBlock,
        totalBlocks: Int
    ) {
        Logger.d("newDDD", "onDownloadBlockUpdated")
    }

    override fun onError(
        download: Download,
        error: Error,
        throwable: Throwable?
    ) {
        Logger.d("newDDD", "onError ${throwable?.message} , code : ${error.httpResponse}")
    }

    override fun onPaused(download: Download) {
        Logger.d("newDDD", "onPaused")
        viewModel.getAllDownloadsVideos(fetch)
    }

    override fun onProgress(
        download: Download,
        etaInMilliSeconds: Long,
        downloadedBytesPerSecond: Long
    ) {

        var position: Int? = null
        val entityId = download.extras.getString("entityId", "").toLong()
        for (i in 0 until downloadAdapter.getRecyclerviewList().size) {
            if (downloadAdapter.getRecyclerviewList()[i].entityId == entityId) {
                position = i
            }
        }

        position?.let { position ->
            updateRecyclerAdapter(position, download.progress, download.total)
        }


        Logger.d(
            "newDDD",
            "onProgress : ${download.progress} , $downloadedBytesPerSecond , name : ${download.tag} , total :  ${download.total} , downloaded  : ${download.downloaded}"
        )
    }

    override fun onQueued(download: Download, waitingOnNetwork: Boolean) {
        Logger.d("newDDD", "onQueued")
    }

    override fun onRemoved(download: Download) {
        Logger.d("newDDD", "onRemoved")
    }

    override fun onResumed(download: Download) {
        Logger.d("newDDD", "onResumed")
    }

    override fun onStarted(
        download: Download,
        downloadBlocks: List<DownloadBlock>,
        totalBlocks: Int
    ) {
        Logger.d("newDDD", "onStarted")
        viewModel.getAllDownloadsVideos(fetch)
    }

    override fun onWaitingNetwork(download: Download) {
        Logger.d("newDDD", "onWaitingNetwork")
    }

}
package ir.vidzy.app.view.activity

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import com.tonyodev.fetch2.Download
import com.tonyodev.fetch2.Error
import com.tonyodev.fetch2.Fetch
import com.tonyodev.fetch2.FetchListener
import com.tonyodev.fetch2core.DownloadBlock
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentDownloadVideoBinding
import ir.vidzy.app.model.DownloadState
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.downloader.DownloadForegroundService
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.view.adapter.DownloadVideoAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.fragment.BaseFragment
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.DownloadVideoViewModel
import javax.inject.Inject


@AndroidEntryPoint
class DownloadVideoFragment : BaseFragment(), FetchListener {

    override fun fragmentTag(): String = "DownloadVideoFragment"

    private val viewModel: DownloadVideoViewModel by viewModels()
    lateinit var downloadAdapter: DownloadVideoAdapter

    lateinit var binding: FragmentDownloadVideoBinding

    @Inject
    lateinit var fetch: Fetch


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentDownloadVideoBinding.inflate(layoutInflater)


        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()
        initObservers()
    }

    override fun onResume() {
        super.onResume()
        viewModel.getAllDownloadsVideos(fetch)
        fetch.addListener(this)
    }

    override fun onStop() {
        super.onStop()
        fetch.removeListener(this)
    }


    /**
     * init views
     */
    fun initViews() = with(binding) {

        val rowCount = if (isTvDevice()) 2 else 1
        downloadsList.apply {
            layoutManager =
                RtlGridLayoutManager(context, rowCount, LinearLayoutManager.VERTICAL, false)
            downloadsList.itemAnimator = DefaultItemAnimator()
            downloadsList.setHasFixedSize(true)
        }

        downloadAdapter = DownloadVideoAdapter(
            arrayListOf(),
            onStartClick = { video, position ->
                handleClickOnStart(video)
            }, onRemoveClick = { video, position ->
                clickOnRemoveDownloadVideo(video)
            })
        downloadsList.adapter = downloadAdapter
    }


    fun initObservers() {

        viewModel.notLoggedIn.observe(viewLifecycleOwner) {
            if (it)
                context?.let { showLoginActivity(it, finishLastActivity = true) }
        }

        viewModel.hasPremiumService.observe(viewLifecycleOwner) { hasPremiumService ->
            if (!hasPremiumService)
                showNeedPremiumDialog()
        }

        viewModel.videos.observe(viewLifecycleOwner) { videos ->
            handleDownloadVideoList(videos)
        }

        viewModel.isInternetConnected.observe(viewLifecycleOwner) { isInternetConnected ->
            if (isInternetConnected)
                context?.let {
                    Toaster.message(
                        it,
                        getString(R.string.service_download_internet_is_connected)
                    )
                }
        }
    }

    private fun handleDownloadVideoList(videos: List<VideoModel>) = with(binding) {
        if (videos.isNotEmpty()) {
            noVideoImageView.gone()
            noVideosTextView.gone()
            downloadsList.adapter?.let {
                (it as DownloadVideoAdapter).updateDownloadListItems(videos)
            }
        } else {
            noVideoImageView.show()
            noVideosTextView.show()
            downloadsList.gone()
        }
    }

    /**
     * download actions
     */

    private fun handleClickOnStart(videoModel: VideoModel) {
        if (!videoModel.isDownloaded()) {
            if (!viewModel.canDoDownloadActions())
                return
        }

        when (videoModel.downloadState) {
            DownloadState.DOWNLOAD_COMPLETED -> {
                playOfflineVideo(videoModel)
            }


            DownloadState.IS_DOWNLOADING -> {
                pauseDownloadingVideo(videoModel)
            }

            else -> {
                resumePausedVideo(videoModel)
            }
        }
    }

    private fun resumePausedVideo(video: VideoModel) {
        viewModel.sendClickOnResumeDownloadingVideo(video.title)
        context?.let {
            DownloadForegroundService.resumePausedVideo(it, video)
        }
    }

    private fun pauseDownloadingVideo(video: VideoModel) {
        viewModel.sendClickOnPauseDownloadingVideo(video.title)
        context?.let {
            DownloadForegroundService.pauseDownloadingVideo(it, video)
        }
    }

    private fun playOfflineVideo(video: VideoModel) {
        viewModel.sendClickOnPlayDownloadedVideo(video.title)
        context?.let {
            PlayVideoActivity.showOfflineVideo(
                it,
                video
            )
        }
    }

    private fun clickOnRemoveDownloadVideo(video: VideoModel) {
        viewModel.sendClickOnRemoveDownloadedVideo(video.title)
        if (video.downloadState == DownloadState.IS_DOWNLOADING) {
            context?.let {
                Toaster.message(
                    it,
                    getString(R.string.activity_download_remove_impossible),
                    Toast.LENGTH_LONG
                )
            }
            return
        }
        activity?.let {
            DialogManager.showConfirmationDialog(
                it,
                getString(R.string.activity_download_remove_video),
                onPositive = {
                    removeDownloadVideo(video)
                },
                onNegative = {
                })
        }
    }

    private fun removeDownloadVideo(video: VideoModel) {
        val downloadId = video.downloadId?:return
        fetch.remove(downloadId)
        fetch.delete(downloadId)
        context?.deleteFile(video.videoHash)
        viewModel.getAllDownloadsVideos(fetch)
    }

    private fun updateRecyclerAdapter(position: Int, downloadedPercent: Int, videoSize: Long) {
        val viewHolder = getRecyclerViewHolder(position)
        viewHolder?.updateProgressBar(downloadedPercent, videoSize)
    }

    private fun getRecyclerViewHolder(position: Int): DownloadVideoAdapter.DownloadViewHolder? {
        val holder = binding.downloadsList.findViewHolderForAdapterPosition(position)
        return if (holder != null) holder as DownloadVideoAdapter.DownloadViewHolder else null
    }


    /**
     * download callbacks
     */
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
        val entityId = download.extras.getString(DownloadForegroundService.ENTITY_ID, "").toLong()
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


    /**
     * show dialog and activities
     */
    private fun showNeedPremiumDialog() {
        activity?.let {
            DialogManager.showNeedPremiumDialog(
                it,
                getString(R.string.dialog_need_premium_description_download),
                getString(R.string.dialog_need_premium_tittle_resume_download),

                onAction = {
                    showSubscriptionActivity()
                }, onCancel = {

                })
        }
    }

    private fun showSubscriptionActivity() {
        context?.let {
            SubscriptionActivity.showSubscription(
                it,
                BuildConfig.PAYMENT_REDIRECT_URL
            )
        }
    }

}
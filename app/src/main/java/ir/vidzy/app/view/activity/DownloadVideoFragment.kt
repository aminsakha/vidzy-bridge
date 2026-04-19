package ir.vidzy.app.view.activity

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.media3.common.C
import androidx.media3.exoplayer.offline.Download
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentDownloadVideoBinding
import ir.vidzy.app.model.DownloadStateUiModel
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.util.downloader.DownloadMetadata
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.view.adapter.DownloadVideoAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.fragment.BaseFragment
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.DownloadVideoViewModel


@AndroidEntryPoint
class DownloadVideoFragment : BaseFragment() {

    override fun fragmentTag(): String = "DownloadVideoFragment"

    private val viewModel: DownloadVideoViewModel by viewModels()
    lateinit var downloadAdapter: DownloadVideoAdapter
    lateinit var binding: FragmentDownloadVideoBinding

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

        viewModel.downloadingVideo.observe(viewLifecycleOwner) { download ->
            handleDownloadingVideo(download)
        }
    }

    private fun handleDownloadingVideo(download: Download) {
        var position: Int? = null
        val downloadAdapter = binding.downloadsList.adapter as DownloadVideoAdapter
        val metadata = DownloadMetadata.fromRequestData(download.request.data) ?: return
        val entityId = metadata.entityId
        for (i in 0 until downloadAdapter.getVideos().size) {
            if (downloadAdapter.getVideos()[i].entityId == entityId) {
                position = i
            }
        }

        position?.let {
            val percent = download.getPercentDownloaded()
            if (percent != C.PERCENTAGE_UNSET.toFloat()) {
                updateRecyclerAdapter(it, percent.toInt())
            }
        }
    }

    private fun handleDownloadVideoList(videos: List<VideoUiModel>) = with(binding) {
        if (videos.isNotEmpty()) {
            noVideoImageView.gone()
            noVideosTextView.gone()
            downloadsList.apply {
                adapter?.let {
                    (it as DownloadVideoAdapter).updateDownloadListItems(videos)
                }
                show()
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

    private fun handleClickOnStart(videoUiModel: VideoUiModel) {

        when (videoUiModel.downloadState) {
            DownloadStateUiModel.DOWNLOAD_COMPLETED -> {
                playOfflineVideo(videoUiModel)
            }


            DownloadStateUiModel.IS_DOWNLOADING -> {
                pauseDownloadingVideo(videoUiModel)
            }

            else -> {
                resumePausedVideo(videoUiModel)
            }
        }
    }

    private fun resumePausedVideo(video: VideoUiModel) {
        viewModel.sendClickOnResumeDownloadingVideo(video.title)
        viewModel.resumeDownload(video)
    }


    private fun pauseDownloadingVideo(video: VideoUiModel) {
        viewModel.sendClickOnPauseDownloadingVideo(video.title)
        viewModel.pauseDownload(video)
    }

    private fun playOfflineVideo(video: VideoUiModel) {
        viewModel.sendClickOnPlayDownloadedVideo(video.title)
        context?.let {
            PlayVideoActivity.showOfflineVideo(
                it,
                video
            )
        }
    }

    private fun clickOnRemoveDownloadVideo(video: VideoUiModel) {
        viewModel.sendClickOnRemoveDownloadedVideo(video.title)
        if (video.downloadState == DownloadStateUiModel.IS_DOWNLOADING) {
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

    private fun removeDownloadVideo(video: VideoUiModel) {
        viewModel.removeDownloadStory(video)
    }

    private fun updateRecyclerAdapter(position: Int, downloadedPercent: Int) {
        val viewHolder = getRecyclerViewHolder(position)
        viewHolder?.updateProgressBar(downloadedPercent)
    }

    private fun getRecyclerViewHolder(position: Int): DownloadVideoAdapter.DownloadViewHolder? {
        val holder = binding.downloadsList.findViewHolderForAdapterPosition(position)
        return if (holder != null) holder as DownloadVideoAdapter.DownloadViewHolder else null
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

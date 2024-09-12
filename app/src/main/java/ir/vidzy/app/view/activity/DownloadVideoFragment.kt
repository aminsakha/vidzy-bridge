package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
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
import com.tonyodev.fetch2.FetchConfiguration
import com.tonyodev.fetch2.FetchListener
import com.tonyodev.fetch2core.DownloadBlock
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentDownloadVideoBinding
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.util.downloader.DownloadConstants
import ir.vidzy.app.util.downloader.DownloadForegroundService
import ir.vidzy.app.util.downloader.EventBusDownloadModel
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.isTablet
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.startDownloadService
import ir.vidzy.app.view.adapter.DownloadVideoAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.fragment.BaseFragment
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.DownloadVideoViewModel
import ir.vidzy.domain.model.DownloadState
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode


@AndroidEntryPoint
class DownloadVideoFragment : BaseFragment(), FetchListener {

    override fun fragmentTag(): String = "DownloadVideoFragment"

    private val viewModel: DownloadVideoViewModel by viewModels()
    lateinit var downloadAdapter: DownloadVideoAdapter

    lateinit var binding: FragmentDownloadVideoBinding

    private var fetch: Fetch? = null


    enum class State {
        NORMAL_MODE, OFFLINE_MODE
    }


    private var activityMode: State? = null

    companion object {

        private const val ACTIVITY_TYPE = "activity_type"

        fun showDownloadActivity(context: Context, activityMode: State) {
            val intent = Intent(context, DownloadVideoFragment::class.java)
            intent.putExtra(ACTIVITY_TYPE, activityMode)
            context.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentDownloadVideoBinding.inflate(layoutInflater)

        handleActivityTypeIntent()

        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()
        initObservers()
    }

    private fun handleActivityTypeIntent() {
        /*        try {
                    activityMode = getSerializableExtra(ACTIVITY_TYPE)!! as State
                } catch (e: Exception) {
                    activityMode = State.NORMAL_MODE
                }

                if (activityMode == DownloadVideoFragment.State.OFFLINE_MODE)
                    viewModel.startCheckInternetTimer()*/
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

    override fun onPause() {
        super.onPause()
        fetch?.removeListener(this)
    }

    override fun onStop() {
        super.onStop()

        EventBus.getDefault().unregister(this);
    }

    fun initViews() {

        val fetchConfiguration: FetchConfiguration =
            FetchConfiguration.Builder(requireContext())
                .enableLogging(BuildConfig.DEBUG)
                .build()

        fetch = Fetch.getInstance(fetchConfiguration)

        val rowCount = if (requireActivity().isTablet()) 2 else 1
        binding.downloadsList.layoutManager =
            RtlGridLayoutManager(requireContext(), rowCount, LinearLayoutManager.VERTICAL, false)
        binding.downloadsList.itemAnimator = DefaultItemAnimator()
        binding.downloadsList.setHasFixedSize(true)

        val itemWidth =
            (requireActivity().windowManager.defaultDisplay.width - 2 * resources.getDimensionPixelSize(
                R.dimen.margin_padding_tiny
            )) / 2


        downloadAdapter = DownloadVideoAdapter(
            (itemWidth / 2.5).toInt(), arrayListOf(),
            onStartClick = { video, position ->

                if (video.downloadState != DownloadState.DOWNLOAD_COMPLETED) {
                    if (!viewModel.isLoggedIn()) {
                        showLoginActivity(requireContext(), finishLastActivity = true)
                        return@DownloadVideoAdapter
                    } else {
                        viewModel.hasPremiumService.value?.let {
                            if (!it) {
                                DialogManager.showNeedPremiumDialog(requireActivity(),
                                    getString(R.string.dialog_need_premium_description_download),
                                    getString(R.string.dialog_need_premium_tittle_resume_download),

                                    onAction = {
                                        SubscriptionActivity.showSubscription(
                                            requireActivity(),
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
                        PlayVideoActivity.showOfflineVideo(
                            requireActivity(),
                            video.toPresentation()
                        )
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
                        val downloadIntent =
                            Intent(requireActivity(), DownloadForegroundService::class.java)
                        downloadIntent.putExtra(
                            DownloadConstants.DOWNLOAD_COMMAND_KEY,
                            DownloadConstants.DOWNLOAD_COMMAND_PAUSE
                        )
                        downloadIntent.putExtra(
                            DownloadConstants.DOWNLOAD_VIDEO_MODEL_KEY,
                            video
                        )

                        requireActivity().startDownloadService(downloadIntent)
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
                        val downloadIntent =
                            Intent(requireActivity(), DownloadForegroundService::class.java)
                        downloadIntent.putExtra(
                            DownloadConstants.DOWNLOAD_COMMAND_KEY,
                            DownloadConstants.DOWNLOAD_COMMAND_RESUME
                        )
                        downloadIntent.putExtra(
                            DownloadConstants.DOWNLOAD_VIDEO_MODEL_KEY,
                            video
                        )

                        requireActivity().startDownloadService(downloadIntent)
                    }
                }
            }, onRemoveClick = { video, position ->
                if (video.downloadState == DownloadState.IS_DOWNLOADING) {
                    Toaster.message(
                        requireContext(),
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
                    requireActivity(),
                    getString(R.string.activity_download_remove_video),
                    onPositive = {
                        fetch?.remove(video.downloadId)
                        fetch?.delete(video.downloadId)
                        requireContext().deleteFile(video.videoHash)
                        viewModel.getAllDownloadsVideos(fetch)
                    },
                    onNegative = {
                    })
            })
        binding.downloadsList.adapter = downloadAdapter
    }

    fun initObservers() {

        viewModel.videos.observe(viewLifecycleOwner) { videos ->
            if (videos.isNotEmpty()) {
                binding.downloadsList.adapter?.let {
                    binding.noVideoImageView.gone()
                    binding.noVideosTextView.gone()
                    binding.noVideosHolder.gone()
                    (it as DownloadVideoAdapter).updateDownloadListItems(videos)
                }
            } else {
                binding.noVideoImageView.show()
                binding.noVideosTextView.show()
                binding.noVideosHolder.show()
                binding.downloadsList.gone()
            }
        }

        viewModel.isInternetConnected.observe(viewLifecycleOwner) {
            if (it)
                Toaster.message(
                    requireContext(),
                    getString(R.string.service_download_internet_is_connected)
                )
        }
    }

    private fun updateRecyclerAdapter(position: Int, downloadedPercent: Int, videoSize: Long) {
        val viewHolder = getRecyclerViewHolder(position)
        viewHolder?.updateProgressBar(downloadedPercent, videoSize)
    }

    private fun getRecyclerViewHolder(position: Int): DownloadVideoAdapter.DownloadViewHolder? {
        val holder = binding.downloadsList.findViewHolderForAdapterPosition(position)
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
package ir.kidzyland.story.view.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.GridLayoutManager
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityDownloadBinding
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.NightMode
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.util.downloader.DownloadConstants
import ir.kidzyland.story.util.downloader.DownloadForegroundService
import ir.kidzyland.story.util.messageHandler.MessageEvent
import ir.kidzyland.story.view.adapter.GridDownloadedStoriesAdapter
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.utils.RtlGridLayoutManager
import ir.kidzyland.story.view.utils.extension.getListsGridSize
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.isMyServiceRunning
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.widget.NoData
import ir.kidzyland.story.viewmodel.DownloadViewModel
import kotlinx.coroutines.launch
import toDomain

@AndroidEntryPoint
class DownloadActivity : BaseActivity() {

    override fun activityName(): String = "DownloadActivity"

    private val viewModel: DownloadViewModel by viewModels()
    private lateinit var binding: ActivityDownloadBinding
    private var downloadingStoryModel: StoryModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDownloadBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        initObservers()
    }

    private fun initViews() {

        // noData
        binding.apply {
            // search list
            val rowCount = getListsGridSize()
            val layoutManager = RtlGridLayoutManager(this@DownloadActivity, rowCount)
            downloadsList.layoutManager = layoutManager
            downloadsList.itemAnimator = DefaultItemAnimator()
            downloadsList.setHasFixedSize(true)
            val itemWidth =
                (windowManager.defaultDisplay.width - rowCount * 2 * resources.getDimensionPixelSize(
                    R.dimen.margin_padding_small
                ) - 2 * resources.getDimensionPixelOffset(
                    R.dimen.margin_padding_xxxLarge
                )) / rowCount
            downloadsList.adapter =
                GridDownloadedStoriesAdapter(itemWidth, onClick = { story ->
                    StoryDetailsActivity.showStory(
                        this@DownloadActivity,
                        story,
                        storyStationType = EventManager.StoryStationType.FROM_DOWNLOAD_ACTIVITY
                    )
                }, onDeleteClicked = { story ->
                    DialogManager.showConfirmationDialogNewDesign(
                        this@DownloadActivity,
                        resources.getString(R.string.delete_story),
                        onPositive = {
                            viewModel.viewModelScope.launch {
                                viewModel.deleteDownloadedStory(story)
                            }
                        },
                        onNegative = {},
                        true,
                        nightMode = isNightMode()
                    )
                },
                    onPauseDownloadClicked = { story ->
                        if (isMyServiceRunning(DownloadForegroundService::class.java))
                            pauseStoryDownloading(storyModel = story)
                        else {
                            updateLinkAndGetReadyToResume(story)
                        }
                    },
                    onResumeDownloadClicked = { story ->
                        updateLinkAndGetReadyToResume(story)
                    }
                )

            btnBack.setStoryClickListener {
                finish()
            }

            // toggle bg song
            playMute.setStoryClickListener {
                viewModel.toggleMainIntro()
            }

            btnScrollDown.setStoryClickListener {
                downloadsList.smoothScrollToPosition(
                    (downloadsList.layoutManager as GridLayoutManager).findLastVisibleItemPosition() + 1
                )
            }
        }
    }

    private fun pauseStoryDownloading(storyModel: StoryModel) {
        storyModel.persianName?.let {
            viewModel.pauseDownloadedStoryEvent(storyModel.entityId, storyModel.persianName)
        }

        val downloadIntent =
            Intent(
                this@DownloadActivity,
                DownloadForegroundService::class.java
            )

        downloadIntent.putExtra(
            DownloadConstants.DOWNLOAD_COMMAND_KEY,
            DownloadConstants.DOWNLOAD_COMMAND_PAUSE
        )
        downloadIntent.putExtra(
            DownloadConstants.DOWNLOAD_STORY_MODEL_KEY,
            storyModel
        )

        downloadIntent.putExtra(
            DownloadConstants.DOWNLOAD_STORY_MODEL_DOWNLOAD_SIZE,
            storyModel.size
        )

        // Specify the service type for android 14
        downloadIntent.putExtra("service_type", "generic")

        ContextCompat.startForegroundService(
            this@DownloadActivity,
            downloadIntent
        )
    }

    private fun updateLinkAndGetReadyToResume(storyModel: StoryModel) {
        downloadingStoryModel = storyModel
        viewModel.registerStory(storyModel.entityId)
    }

    private fun resumeDownloadingStory(storyModel: StoryModel) {

        storyModel.persianName?.let {
            viewModel.resumeDownloadedStoryEvent(
                downloadingStoryModel!!.entityId,
                downloadingStoryModel!!.persianName ?: ""
            )
        }

        if (this.isMyServiceRunning(DownloadForegroundService::class.java)) {
            viewModel.messageEvent.postValue(MessageEvent(textRes = R.string.OTHER_STORY_IS_DOWNLOADING))

        } else {

            viewModel.updateAsIsDownloadingStory(storyModel.toDomain())

            val downloadIntent =
                Intent(
                    this@DownloadActivity,
                    DownloadForegroundService::class.java
                )

            downloadIntent.putExtra(
                DownloadConstants.DOWNLOAD_COMMAND_KEY,
                DownloadConstants.DOWNLOAD_COMMAND_RESUME
            )
            downloadIntent.putExtra(
                DownloadConstants.DOWNLOAD_STORY_MODEL_KEY,
                storyModel
            )

            downloadIntent.putExtra(
                DownloadConstants.DOWNLOAD_STORY_MODEL_DOWNLOAD_SIZE,
                storyModel.size
            )
            downloadIntent.putExtra(
                DownloadConstants.DOWNLOAD_STORY_MODEL_DOWNLOAD_LINK,
                storyModel.downloadLink
            )
            downloadIntent.putExtra(
                DownloadConstants.DOWNLOAD_STORY_MODEL_DOWNLOADED_BYTES,
                storyModel.downloadedBytes
            )

            // Specify the service type for android 14
            downloadIntent.putExtra("service_type", "generic");

            ContextCompat.startForegroundService(
                this@DownloadActivity,
                downloadIntent
            )
        }
    }

    @SuppressLint("SuspiciousIndentation")
    private fun initObservers() {
        viewModel.loading.observe(this) { isLoading ->
            if (isLoading)
                showLoadingDialog()
            else
                hideLoadingDialog()
        }

        nightModeViewModel.nightMode.observe(this) { nightMode ->
            if (nightMode == NightMode.NIGHT.name) {
                binding.bgDownload.setImageResource(R.drawable.bg_base_circle_night)
                binding.bgDownloadTree.setImageResource(R.drawable.bg_base_tree_night)
            } else {
                binding.bgDownload.setImageResource(R.drawable.bg_base_circle_day)
                binding.bgDownloadTree.setImageResource(R.drawable.bg_base_tree_day)
            }
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            messageEvent.showToast(this)
        }

        viewModel.storiesUpdated.observe(this) { stories ->
            if (stories.size > getListsGridSize()) {
                binding.btnScrollDown.show()
                YoYo.with(Techniques.Bounce).duration(500).playOn(binding.btnScrollDown)
            } else
                binding.btnScrollDown.gone()

            binding.downloadsList.adapter?.let {
                (it as GridDownloadedStoriesAdapter).submitList(
                    stories
                )
            }
        }

        viewModel.downloadListEmptyStateCause.observe(this) { state ->
            if (!viewModel.isDownloadStoriesLoaded())
                when (state) {
                    EmptyStateCause.Internet -> showInternetError()
                    EmptyStateCause.Data -> showNoDataView()
                    EmptyStateCause.None -> hideNoData()
                    else -> showServerError()
                }
            else
                hideNoData()
        }

        viewModel.isMute.observe(this) { isMute ->
            changeStateOfBgSongImage(isMute)
        }

        viewModel.downloadLinkLiveData.observe(this) { downloadLink ->
            downloadLink?.let {
                downloadingStoryModel?.let {
                    it.downloadLink = downloadLink
                    downloadingStoryModel = it
                    resumeDownloadingStory(downloadingStoryModel!!)
                    downloadingStoryModel = null
                }
            }
        }
    }

    private fun showInternetError() {
        binding.downloadNoData.setData(
            if (isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
            NoData.ErrorType.INTERNET_ERROR,
            R.string.error_no_network,
            R.string.retry
        ) {
            binding.downloadNoData.gone()
            viewModel.resetData()
        }
        binding.downloadNoData.show()
    }

    private fun showServerError() {
        binding.downloadNoData.setData(
            if (isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
            NoData.ErrorType.SERVER_ERROR,
            R.string.error_server_unknown,
            R.string.retry
        ) {
            binding.downloadNoData.gone()
            viewModel.resetData()
        }
        binding.downloadNoData.show()
    }

    private fun showNoDataView() {
        binding.downloadNoData.setData(
            R.drawable.ic_no_downloaded_stories,
            R.string.downloaded_stories_not_found_error
        )
        binding.downloadNoData.show()
    }

    private fun hideNoData() {
        binding.downloadNoData.gone()
    }

    override fun onResume() {
        super.onResume()
        viewModel.isMute.value = MusicManager.getInstance().isMute
        viewModel.resetData()
        viewModel.sendScreenViewEvent(activityName())
    }

    private fun changeStateOfBgSongImage(isMute: Boolean) {
        if (isMute)
            binding.playMute.setIcon(R.drawable.ic_mute_music)
        else
            binding.playMute.setIcon(R.drawable.ic_play_music)
    }
}
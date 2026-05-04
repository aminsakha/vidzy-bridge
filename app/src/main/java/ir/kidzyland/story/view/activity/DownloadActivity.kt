package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.media3.common.C
import androidx.media3.exoplayer.offline.Download
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.GridLayoutManager
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.domain.models.story.DownloadState
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityDownloadBinding
import ir.kidzyland.story.model.EmptyStateCauseUiModel
import ir.kidzyland.story.model.story.StoryUiModel
import ir.kidzyland.story.util.downloader.DownloadMetadata
import ir.kidzyland.story.view.adapter.GridDownloadedStoriesAdapter
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.utils.AppLog
import ir.kidzyland.story.view.utils.RtlGridLayoutManager
import ir.kidzyland.story.view.utils.extension.getListsGridSize
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.widget.NoData
import ir.kidzyland.story.view.widget.Toaster
import ir.kidzyland.story.viewmodel.DownloadViewModel

@AndroidEntryPoint
class DownloadActivity : BaseActivity() {

    override fun activityName(): String = "DownloadActivity"
    companion object {
        fun getDownloadIntent(context: Context): Intent {
            val intent = Intent(context, DownloadActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            return intent
        }

    }

    private val viewModel: DownloadViewModel by viewModels()
    private lateinit var binding: ActivityDownloadBinding
    private var hasChanges: Boolean = false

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
                GridDownloadedStoriesAdapter(
                    arrayListOf(), itemWidth,
                    onClick = { story ->
                        showStoryDetailActivity(story)
                    }, onDeleteClicked = { story ->
                        clickOnRemoveDownloadStory(story)
                    },
                    onPauseDownloadClicked = { story ->
                        pauseDownloadingStory(story)
                    },
                    onResumeDownloadClicked = { story ->
                        resumePausedStory(story)
                    }
                )

            btnBack.setStoryClickListener {
                finish()
            }

            btnScrollDown.setStoryClickListener {
                downloadsList.smoothScrollToPosition(
                    (downloadsList.layoutManager as GridLayoutManager).findLastVisibleItemPosition() + 1
                )
            }
        }
    }

    private fun initObservers() {
        viewModel.loading.observe(this) { isLoading ->
            if (isLoading)
                showLoadingDialog()
            else
                hideLoadingDialog()
        }

        viewModel.isNightMode.observe(this) {nightMode ->
            if (nightMode) {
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

        viewModel.downloadStories.observe(this) { stories ->
            if (stories.size > getListsGridSize()) {
                binding.btnScrollDown.show()
                YoYo.with(Techniques.Bounce).duration(500).playOn(binding.btnScrollDown)
            } else
                binding.btnScrollDown.gone()

            crossFadeDownloadsList {
                binding.downloadsList.adapter?.let {
                    (it as GridDownloadedStoriesAdapter).updateDownloadListItems(
                        stories
                    )
                }
            }
        }

        viewModel.downloadListEmptyStateCause.observe(this) { state ->
            if (!viewModel.isDownloadStoriesLoaded())
                when (state) {
                    EmptyStateCauseUiModel.Internet -> showInternetError()
                    EmptyStateCauseUiModel.Data -> showNoDataView()
                    EmptyStateCauseUiModel.None -> hideNoData()
                    else -> showServerError()
                }
            else
                hideNoData()
        }

        viewModel.downloadingStory.observe(this) { download ->
            handleDownloadingStory(download)
        }
    }

    private fun handleDownloadingStory(download: Download) {
        var position: Int? = null
        val downloadAdapter = binding.downloadsList.adapter as GridDownloadedStoriesAdapter
        val metadata = DownloadMetadata.fromRequestData(download.request.data) ?: return
        val entityId = metadata.entityId
        for (i in 0 until downloadAdapter.getStories().size) {
            if (downloadAdapter.getStories()[i].entityId == entityId) {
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

    private fun crossFadeDownloadsList(updateAction: () -> Unit) {
        val list = binding.downloadsList
        list.animate().cancel()
        list.animate()
            .alpha(0f)
            .setDuration(120)
            .withEndAction {
                updateAction()
                list.animate()
                    .alpha(1f)
                    .setDuration(120)
                    .start()
            }
            .start()
    }

    private fun updateRecyclerAdapter(position: Int, downloadedPercent: Int) {
        val viewHolder = getRecyclerViewHolder(position)
        viewHolder?.updateProgressBar(downloadedPercent)
    }

    private fun getRecyclerViewHolder(position: Int): GridDownloadedStoriesAdapter.DownloadListViewHolder? {
        val holder = binding.downloadsList.findViewHolderForAdapterPosition(position)
        return if (holder != null) holder as GridDownloadedStoriesAdapter.DownloadListViewHolder else null
    }

    private fun showInternetError() {
        binding.downloadNoData.setData(
            if (viewModel.isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
            NoData.ErrorType.INTERNET_ERROR,
            R.string.error_no_network,
            R.string.retry
        ) {
            binding.downloadNoData.gone()
            viewModel.getDownloadStories()
        }
        binding.downloadNoData.show()
    }

    private fun showServerError() {
        binding.downloadNoData.setData(
            if (viewModel.isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
            NoData.ErrorType.SERVER_ERROR,
            R.string.error_server_unknown,
            R.string.retry
        ) {
            binding.downloadNoData.gone()
            viewModel.getDownloadStories()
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

    private fun showStoryDetailActivity(story: StoryUiModel) {
        StoryDetailsActivity.showStory(
            this@DownloadActivity,
            story,
            submitted = story.submitted
        )
    }

    /**
     * download actions
     */

    private fun resumePausedStory(storyModel: StoryUiModel) {
        Toaster.message(this, R.string.single_download_is_started)
        viewModel.resumeDownload(storyModel)

    }

    private fun pauseDownloadingStory(storyModel: StoryUiModel) {
        viewModel.pauseDownload(storyModel)
    }

    private fun clickOnRemoveDownloadStory(storyModel: StoryUiModel) {
        if (storyModel.downloadState == DownloadState.IS_DOWNLOADING) {
            Toaster.message(
                this,
                getString(R.string.activity_download_remove_impossible),
                Toast.LENGTH_LONG
            )
            return
        }
        DialogManager.showConfirmationDialog(
            context = this,
            message = getString(R.string.activity_download_remove_story),
            onPositive = {
                removeDownloadStory(storyModel)
            },
            onNegative = {},
            closeDialogWhenClickOutside = true,
            nightMode = viewModel.isNightMode()
        )
    }

    private fun removeDownloadStory(storyModel: StoryUiModel) {
        viewModel.removeDownloadStory(storyModel)
        hasChanges = true
        AppLog.d("${ProfileActivity.SECTION_DOWNLOADS} =>> set result changed=true from DownloadActivity")
        setResult(
            RESULT_OK,
            Intent().apply {
                putExtra(ProfileActivity.EXTRA_PROFILE_LISTS_CHANGED, true)
                putExtra(ProfileActivity.EXTRA_CHANGED_SECTION, ProfileActivity.SECTION_DOWNLOADS)
            }
        )
    }

    override fun finish() {
        if (hasChanges) {
            AppLog.d("${ProfileActivity.SECTION_DOWNLOADS} =>> finishing with changes")
        }
        super.finish()
    }

    override fun onResume() {
        super.onResume()
        viewModel.updateNightMode()
    }
}

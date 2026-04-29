package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivityGridVideoListBinding
import ir.vidzy.app.model.EmptyStateCauseUiModel
import ir.vidzy.app.util.EndlessRecyclerViewScrollListener
import ir.vidzy.app.util.extension.changeState
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.hide
import ir.vidzy.app.util.extension.initializeUsageTimerLocker
import ir.vidzy.app.util.extension.isLandscapeDevice
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.unFade
import ir.vidzy.app.view.adapter.GridVideoListAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.viewmodel.VideoGridListViewModel


@AndroidEntryPoint
class GridVideoListActivity : BaseActivity() {


    companion object {
        private const val ACTIVITY_TYPE = "activity_type"
        const val CHARACTER_DATA_ACTIVITY_TYPE = "character_data_activity_type"
        const val SEASON_DATA_ACTIVITY_TYPE = "season_data_activity_type"
        const val TAG_DATA_ACTIVITY_TYPE = "tag_data_activity_type"
        private const val EXTRA_SEASON_ID = "serial_id_extra"
        private const val SEASON_TITLE = "title_extra"
        private const val CHARACTER_NAME = "character_name"
        private const val EXTRA_TAGS = "extra_tags"


        fun showCharacterVideosActivity(
            context: Context,
            characterName: String
        ) {
            val intent = Intent(context, GridVideoListActivity::class.java)
            intent.putExtra(ACTIVITY_TYPE, CHARACTER_DATA_ACTIVITY_TYPE)
            intent.putExtra(CHARACTER_NAME, characterName)
            context.startActivity(intent)
        }

        fun showSeasonActivity(context: Context, seasonId: Long, title: String) {
            val intent = Intent(context, GridVideoListActivity::class.java)
            intent.putExtra(ACTIVITY_TYPE, SEASON_DATA_ACTIVITY_TYPE)
            intent.putExtra(EXTRA_SEASON_ID, seasonId)
            intent.putExtra(SEASON_TITLE, title)
            context.startActivity(intent)
        }

        fun showSeasonActivity(context: Context, seasonId: Long) {
            val intent = Intent(context, GridVideoListActivity::class.java)
            intent.putExtra(ACTIVITY_TYPE, SEASON_DATA_ACTIVITY_TYPE)
            intent.putExtra(EXTRA_SEASON_ID, seasonId)
            context.startActivity(intent)
        }

        fun showTagDataActivity(
            context: Context,
            tags: List<String>
        ) {
            val intent = Intent(context, GridVideoListActivity::class.java)
            intent.putExtra(ACTIVITY_TYPE, TAG_DATA_ACTIVITY_TYPE)
            intent.putStringArrayListExtra(EXTRA_TAGS, ArrayList(tags))
            context.startActivity(intent)
        }
    }

    private val viewModel: VideoGridListViewModel by viewModels()

    private lateinit var binding: ActivityGridVideoListBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGridVideoListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        handleEdgeToEdge(binding.root)


        handleActivityTypeIntent()
        initViews()
        initObservers()
    }

    private fun handleActivityTypeIntent() {
        intent.getStringExtra(ACTIVITY_TYPE)?.let { type ->
            viewModel.setActivityType(type)
            if (type == TAG_DATA_ACTIVITY_TYPE) {
                viewModel.tagList = intent.getStringArrayListExtra(EXTRA_TAGS) ?: emptyList()
                if (viewModel.tagList.isEmpty()) {
                    finish()
                }
            }
        }
    }

    private fun initViews() {

        initializeUsageTimerLocker(
            binding.usageTimerLockView.exitButton,
            onExitClick = {
                usageTimerViewModel.clickOnExitTimerDialog()
            })

        //firebase event
        viewModel.sendEventToFirebase()

        // search list
        val rowCount = if (isLandscapeDevice()) 4 else 2
        val layoutManager = RtlGridLayoutManager(this, rowCount)
        binding.videosList.layoutManager = layoutManager
        binding.videosList.itemAnimator = DefaultItemAnimator()
        binding.videosList.setHasFixedSize(true)
        val itemWidth =
            (windowManager.defaultDisplay.width - rowCount * 2 * resources.getDimensionPixelSize(R.dimen.margin_padding_tiny) - rowCount * resources.getDimensionPixelSize(
                R.dimen.margin_padding_normal
            )) / rowCount
        binding.videosList.adapter =
            GridVideoListAdapter(
                itemWidth,
                arrayListOf(),
                isSeasonAdapter = viewModel.isSeasonDataType(),
                onClick = { video ->
                    when {
                        video.isVideo() -> {
                            viewModel.sendVideoDetailViewEvent(
                                video.title,
                                video.type.name.lowercase()
                            )
                            SingleVideoActivity.showVideo(this, video)
                        }

                        video.isSeason() -> {
                            GridVideoListActivity.showSeasonActivity(
                                this,
                                video.entityId,
                                video.title
                            )
                        }

                        video.isSerial() -> {
                            viewModel.sendContentSeasonViewEvent(video.title)
                            SerialActivity.showSerial(this, video.entityId)
                        }
                    }
                })
        binding.videosList.addOnScrollListener(object :
            EndlessRecyclerViewScrollListener(layoutManager) {
            override fun onLoadMore() {
                viewModel.getVideoList()
            }
        })

        binding.toolBar.backButton.setVidzyClickListener {
            finish()
        }
    }

    private fun initObservers() {

        viewModel.activityType.observe(this) { activityType ->
            when (activityType) {

                VideoGridListViewModel.ActivityType.CHARACTER_DATA -> {
                    intent.getStringExtra(CHARACTER_NAME)?.let { characterName ->
                        viewModel.characterName = characterName
                        binding.toolBar.titleTextView.text =
                            getString(R.string.page_title_character_name, characterName)
                        viewModel.resetData()
                    }
                }

                VideoGridListViewModel.ActivityType.SEASON_DATA -> {
                    intent.getStringExtra(SEASON_TITLE)?.let { seasonName ->
                        viewModel.seasonName = seasonName
                        viewModel.seasonId = intent.getLongExtra(EXTRA_SEASON_ID, -1)
                        binding.toolBar.titleTextView.text = seasonName
                        viewModel.resetData()
                    }
                }

                VideoGridListViewModel.ActivityType.TAG_DATA -> {
                    if (viewModel.tagList.isNotEmpty()) {
                        binding.toolBar.titleTextView.text =
                            viewModel.tagList.joinToString(",")
                        viewModel.resetData()
                    } else {
                        finish()
                    }
                }
            }

        }

        usageTimerViewModel.usageTimerIsFinished.observe(this) { isFinished ->
            if (isFinished) {
                binding.usageTimerLockView.root.show()
                binding.usageTimerLockView.exitButton.requestFocus()
            } else {
                binding.usageTimerLockView.root.gone()
            }
        }

        viewModel.getInternetConnection().observe(this) {
            DialogManager.showOfflineDialog(
                this,
                onDownloadsAction = {
                    MainActivity.showDownloadPage(this)
                },
                onTryAgainAction = {
                    viewModel.getVideoList()
                })
        }

        viewModel.loading.observe(this) { isLoading ->
            binding.videosLoading.changeState(isLoading)
        }


        viewModel.videosUpdated.observe(this) { videos ->
            binding.videosList.adapter?.let { (it as GridVideoListAdapter).addAll(videos) }
        }

        viewModel.videoEmptyState.observe(this) { state ->
            when (state) {
                EmptyStateCauseUiModel.None -> hideEmptyState()
                EmptyStateCauseUiModel.Data -> binding.videosNoData.unFade()
                else -> showServerEmptyState()
            }
        }
    }

    override fun onResume() {
        super.onResume()

    }

    private fun hideEmptyState() {
        binding.videoFullScreenNoData.hide()
    }

    private fun showServerEmptyState() {}
}

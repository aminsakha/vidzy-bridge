package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivityGridVideoListBinding
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.util.EndlessRecyclerViewScrollListener
import ir.vidzy.app.util.extension.*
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
        private const val EXTRA_SEASON_ID = "serial_id_extra"
        private const val SEASON_TITLE = "title_extra"
        private const val CHARACTER_NAME = "character_name"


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
    }

    private val viewModel: VideoGridListViewModel by viewModels()

    private lateinit var binding: ActivityGridVideoListBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = orientationInitialization()
        binding = ActivityGridVideoListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        handleActivityTypeIntent()
        initViews()
        initObservers()
    }

    private fun handleActivityTypeIntent() {
        intent.getStringExtra(ACTIVITY_TYPE)?.let {
            viewModel.setActivityType(it!!)
        }
    }

    private fun initViews() {

        initializeUsageTimerLocker(binding.usageTimerLockView.renewalButton,
            binding.usageTimerLockView.exitButton,
            onRenewalClick = {
                usageTimerViewModel.clickOnRenewalTimerDialog()
            },
            onExitClick = {
                usageTimerViewModel.clickOnExitTimerDialog()
            })

        //firebase event
        viewModel.sendEventToFirebase()

        // search list
        val rowCount = if (isTablet()) 4 else 2
        val layoutManager = RtlGridLayoutManager(this, rowCount)
        binding.videosList.layoutManager = layoutManager
        binding.videosList.itemAnimator = DefaultItemAnimator()
        binding.videosList.setHasFixedSize(true)
        val itemWidth =
            (windowManager.defaultDisplay.width - rowCount * 2 * resources.getDimensionPixelSize(R.dimen.margin_padding_xTiny) - rowCount * resources.getDimensionPixelSize(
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
                            if (viewModel.isSeasonDataType())
                                viewModel.clickOnEpisode(video.title)
                            SingleVideoActivity.showVideo(this, video)
                        }

                        video.isSeason() -> {
                            GridVideoListActivity.showSeasonActivity(
                                this,
                                video.entityId,
                                video.title
                            )
                        }


                        video.isSerial() -> SerialActivity.showSerial(this, video.entityId)
                    }
                })
        binding.videosList.addOnScrollListener(object :
            EndlessRecyclerViewScrollListener(layoutManager) {
            override fun onLoadMore() {
                viewModel.getVideoList()
            }
        })

        binding.toolBar.backButton.setTvFocusableChange()
        binding.toolBar.backButton.setVidzyClickListener {
            finish()
        }
    }

    private fun initObservers() {

        viewModel.activityType.observe(this) { activityType ->
            when (activityType) {

                VideoGridListViewModel.ActivityType.CHARACTER_DATA -> {
                    intent.getStringExtra(CHARACTER_NAME).let { characterName ->
                        viewModel.characterName = characterName!!
                        binding.toolBar.titleTextView.text =
                            getString(R.string.page_title_character_name, characterName)
                        viewModel.resetData()
                    }
                }

                VideoGridListViewModel.ActivityType.SEASON_DATA -> {
                    intent.getStringExtra(SEASON_TITLE).let { seasonName ->
                        viewModel.seasonName = seasonName!!
                        viewModel.seasonId = intent.getLongExtra(EXTRA_SEASON_ID, -1)
                        binding.toolBar.titleTextView.text = seasonName
                        viewModel.resetData()
                    }
                }
            }

        }

        usageTimerViewModel.usageTimerIsFinished.observe(this) { isFinished ->
            if (isFinished) {
                binding.usageTimerLockView.root.show()
                binding.usageTimerLockView.renewalButton.requestFocus()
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
                EmptyStateCause.None -> hideEmptyState()
                EmptyStateCause.Data -> binding.videosNoData.unFade()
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
package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.util.EndlessRecyclerViewScrollListener
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.adapter.GridVideoListAdapter
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.VideoGridListViewModel
import kotlinx.android.synthetic.main.activity_grid_video_list.*

@AndroidEntryPoint
class VideoGridListActivity : BaseActivity() {


    companion object {
        const val ACTIVITY_TYPE = "activity_type"
        const val FAVOURITE_ACTIVITY_TYPE = "favourite_activity_type"
        const val FREE_VIDEOS_ACTIVITY_TYPE = "free_videos_activity_type"
        const val CHARACTER_DATA_ACTIVITY_TYPE = "character_data_activity_type"

        private const val CHARACTER_NAME = "character_name"

        fun showActivity(context: Context, activityType: String, characterName: String = "") {
            val intent = Intent(context, VideoGridListActivity::class.java)
            intent.putExtra(ACTIVITY_TYPE, activityType)
            intent.putExtra(CHARACTER_NAME, characterName)
            context.startActivity(intent)
        }
    }

    private val viewModel: VideoGridListViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_grid_video_list)

        handleActivityTypeIntent()
        initViews()
        initObservers()
    }

    private fun handleActivityTypeIntent() {
        intent.getStringExtra(ACTIVITY_TYPE).let {
            when (it) {
                FAVOURITE_ACTIVITY_TYPE -> {
                    viewModel.setActivityType(VideoGridListViewModel.ActivityType.FAVOURITE)
                    pageTitle.text = resources.getString(R.string.favourites_title)
                    // noData
                    favouritesNoData.setData(
                        R.drawable.ic_no_video,
                        R.string.favourites_not_found_error
                    )
                }
                FREE_VIDEOS_ACTIVITY_TYPE -> {
                    viewModel.setActivityType(VideoGridListViewModel.ActivityType.FREE_VIDEOS)
                    pageTitle.text = resources.getString(R.string.free_videos_title)
                    favouritesNoData.setData(
                        R.drawable.ic_no_video,
                        R.string.video_list_not_found
                    )
                }
                CHARACTER_DATA_ACTIVITY_TYPE -> {
                    intent.getStringExtra(CHARACTER_NAME).let { characterName ->
                        viewModel.characterName = characterName!!
                        pageTitle.text =
                            getString(R.string.page_title_character_name, characterName)
                    }
                    viewModel.setActivityType(VideoGridListViewModel.ActivityType.CHARACTER_DATA)
                    favouritesNoData.setData(
                        R.drawable.ic_no_video,
                        R.string.video_list_not_found
                    )
                }
            }
        }
    }

    private fun initViews() {

        //firebase event
        viewModel.sendEventToFirebase()

        // search list
        val rowCount = getListsGridSize()
        val layoutManager = RtlGridLayoutManager(this, rowCount)
        favouritesList.layoutManager = layoutManager
        favouritesList.itemAnimator = DefaultItemAnimator()
        favouritesList.setHasFixedSize(true)
        val itemWidth =
            (windowManager.defaultDisplay.width - rowCount * resources.getDimensionPixelSize(R.dimen.margin_padding_xNormal)) / rowCount
        favouritesList.adapter = GridVideoListAdapter(itemWidth, arrayListOf(), onClick = { video ->
            viewModel.sendClickOnVideo(video.title)

            when {
                video.isVideo() -> SingleVideoActivity.showVideo(this, video)
                video.isSeason() -> SeasonActivity.showSeason(this, video.entityId, video.title)
                video.isSerial() -> SeasonActivity.showSerial(this, video.entityId, video.title)
            }
        })
        favouritesList.addOnScrollListener(object :
            EndlessRecyclerViewScrollListener(layoutManager) {
            override fun onLoadMore() {
                viewModel.getActivityData()
            }
        })

        btnBack.setVidzyClickListener {
            finish()
        }
    }

    private fun initObservers() {

        viewModel.activityType.observe(this) {
            when (it) {
                VideoGridListViewModel.ActivityType.FAVOURITE -> {
                }
                VideoGridListViewModel.ActivityType.FREE_VIDEOS -> {
                }
                VideoGridListViewModel.ActivityType.CHARACTER_DATA -> {
                }
            }
        }

        viewModel.loading.observe(this) { isLoading ->
            favouritesLoading.changeState(isLoading)
        }

        viewModel.notLoggedIn.observe(this) { notLoggedIn ->
            if (viewModel.getActivityType() == VideoGridListViewModel.ActivityType.FAVOURITE) {
                if (notLoggedIn) {
                    goToLoginActivity()
                    finish()
                }
            }

        }

        viewModel.videosUpdated.observe(this) { videos ->
            favouritesList.adapter?.let { (it as GridVideoListAdapter).addAll(videos) }
        }

        viewModel.noVideosFound.observe(this) {
            if (it) {
                favouritesNoData.unFade()
            } else {
                favouritesNoData.fade()
            }
        }
    }


    private fun goToLoginActivity() {
        Toaster.mustLoginMessage(this, getString(R.string.error_not_login))
        startActivity(Intent(this, LoginActivity::class.java))
    }

    override fun onResume() {
        super.onResume()

        favouritesList.adapter?.let {
            (it as GridVideoListAdapter).clear()
        }

        viewModel.resetData()
    }
}
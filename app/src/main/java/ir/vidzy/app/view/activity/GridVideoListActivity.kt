package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.util.EndlessRecyclerViewScrollListener
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.adapter.GridVideoListAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.VideoGridListViewModel
import kotlinx.android.synthetic.main.activity_grid_video_list.*
import kotlinx.android.synthetic.main.activity_grid_video_list.btnBack

@AndroidEntryPoint
class GridVideoListActivity : BaseActivity() {


    companion object {
        const val ACTIVITY_TYPE = "activity_type"
        const val FAVOURITE_ACTIVITY_TYPE = "favourite_activity_type"
        const val FREE_VIDEOS_ACTIVITY_TYPE = "free_videos_activity_type"
        const val CHARACTER_DATA_ACTIVITY_TYPE = "character_data_activity_type"
        const val DOWNLOADED_VIDEOS_ACTIVITY_TYPE = "downloaded_video_activity_type"

        private const val CHARACTER_NAME = "character_name"

        fun showFavouritesActivity(context: Context) {
            val intent = Intent(context, GridVideoListActivity::class.java)
            intent.putExtra(ACTIVITY_TYPE, FAVOURITE_ACTIVITY_TYPE)
            context.startActivity(intent)
        }

        fun showFreeVideosActivity(context: Context) {
            val intent = Intent(context, GridVideoListActivity::class.java)
            intent.putExtra(ACTIVITY_TYPE, FREE_VIDEOS_ACTIVITY_TYPE)
            context.startActivity(intent)
        }

        fun showCharacterVideosActivity(
            context: Context,
            characterName: String
        ) {
            val intent = Intent(context, GridVideoListActivity::class.java)
            intent.putExtra(ACTIVITY_TYPE, CHARACTER_DATA_ACTIVITY_TYPE)
            intent.putExtra(CHARACTER_NAME, characterName)
            context.startActivity(intent)
        }

        fun showDownloadedVideosActivity(context: Context) {
            val intent = Intent(context, GridVideoListActivity::class.java)
            intent.putExtra(ACTIVITY_TYPE, DOWNLOADED_VIDEOS_ACTIVITY_TYPE)
            context.startActivity(intent)
        }
    }

    private val viewModel: VideoGridListViewModel by viewModels()


    private var currentActivityType: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_grid_video_list)

        handleActivityTypeIntent()
        initViews()
        initObservers()
        viewModel.resetData()
    }

    private fun handleActivityTypeIntent() {
        intent.getStringExtra(ACTIVITY_TYPE).let {
            viewModel.setActivityType(it!!)
            currentActivityType = it
            when (it) {
                FAVOURITE_ACTIVITY_TYPE -> {
                    pageTitle.text = resources.getString(R.string.favourites_title)
                    // noData
                    videosNoData.setData(
                        R.drawable.ic_no_video,
                        R.string.favourites_not_found_error
                    )
                }
                FREE_VIDEOS_ACTIVITY_TYPE -> {
                    pageTitle.text = resources.getString(R.string.free_videos_title)
                    videosNoData.setData(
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
                    videosNoData.setData(
                        R.drawable.ic_no_video,
                        R.string.video_list_not_found
                    )
                }
                DOWNLOADED_VIDEOS_ACTIVITY_TYPE -> {
                    pageTitle.text =
                        getString(R.string.video_downloaded_list_page_name)
                    videosNoData.setData(
                        R.drawable.ic_no_video,
                        R.string.video_list_not_downloaded_found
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
        videosList.layoutManager = layoutManager
        videosList.itemAnimator = DefaultItemAnimator()
        videosList.setHasFixedSize(true)
        val itemWidth =
            (windowManager.defaultDisplay.width - rowCount * resources.getDimensionPixelSize(R.dimen.margin_padding_xNormal)) / rowCount
        videosList.adapter = GridVideoListAdapter(itemWidth, arrayListOf(), onClick = { video ->
            viewModel.sendClickOnVideo(video.title,video.type)

            when {
                video.isVideo() -> {
                    if (currentActivityType != DOWNLOADED_VIDEOS_ACTIVITY_TYPE) {
                        SingleVideoActivity.showVideo(this, video)
                    } else {
                        SingleVideoActivity.showDownloadedVideo(this, video)
                    }
                }
                video.isSeason() -> SeasonActivity.showSeason(this, video.entityId, video.title)
                video.isSerial() -> SeasonActivity.showSerial(this, video.entityId, video.title)
            }
        })
        videosList.addOnScrollListener(object :
            EndlessRecyclerViewScrollListener(layoutManager) {
            override fun onLoadMore() {
                if (currentActivityType != DOWNLOADED_VIDEOS_ACTIVITY_TYPE) {
                    viewModel.getVideoList()
                }
            }
        })

        btnBack.setTvFocusableChange()
        btnBack.setVidzyClickListener {
            finish()
        }
    }

    private fun initObservers() {

        viewModel.getInternetConnection().observe(this) {
            DialogManager.showDownloadPageDialog(
                this,
                onDownloadsAction = {
                    DownloadVideoActivity.showDownloadActivity(
                        this,
                        DownloadVideoActivity.State.OFFLINE_MODE
                    )
                },
                onTryAgainAction = {
                    viewModel.getVideoList()
                })
        }

        viewModel.loading.observe(this) { isLoading ->
            videosLoading.changeState(isLoading)
        }

        viewModel.notLoggedIn.observe(this) { notLoggedIn ->
            if (currentActivityType == FAVOURITE_ACTIVITY_TYPE && notLoggedIn) {
                goToLoginActivity()
                finish()
            }

        }

        viewModel.videosUpdated.observe(this) { videos ->
            videosList.adapter?.let { (it as GridVideoListAdapter).addAll(videos) }
        }

        viewModel.videoEmptyState.observe(this) { state ->
            when (state) {
                EmptyStateCause.None -> hideEmptyState()
                EmptyStateCause.Data -> videosNoData.unFade()
                else -> showServerEmptyState()
            }
        }
    }


    private fun goToLoginActivity() {
        Toaster.mustLoginMessage(this, getString(R.string.error_not_login))
        startActivity(Intent(this, LoginActivity::class.java))
    }

    override fun onResume() {
        super.onResume()

        videosList.adapter?.let {
            (it as GridVideoListAdapter).clear()
        }

        viewModel.resetData()
    }

    private fun hideEmptyState() {
        videoFullScreenNoData.hide()
    }

    private fun showServerEmptyState() {
        videoFullScreenNoData.setData(
            R.drawable.bg_server_error_fullscreen,
            R.string.error_server_timeout,
            R.string.retry, backClickListener = {
                finish()
            }, buttonClickListener = {
                hideEmptyState()
                viewModel.getVideoList()
            }
        )
        videoFullScreenNoData.show()
    }
}
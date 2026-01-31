package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.GridLayoutManager
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityFavouritesBinding
import ir.kidzyland.story.model.StoryUiModel
import ir.kidzyland.story.playback.ui.service.MediaPlaybackService
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.view.adapter.GridFavListAdapter
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.utils.AppLog
import ir.kidzyland.story.view.utils.RtlGridLayoutManager
import ir.kidzyland.story.view.utils.extension.changeState
import ir.kidzyland.story.view.utils.extension.getListsGridSize
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.isMyServiceRunning
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.widget.NoData
import ir.kidzyland.story.viewmodel.FavouritesViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class FavouritesActivity : BaseActivity() {

    override fun activityName(): String = "FavouritesActivity"

    companion object {
        fun showFaves(context: Context) {
            context.startActivity(Intent(context, FavouritesActivity::class.java))
        }
    }

    private val viewModel: FavouritesViewModel by viewModels()
    private lateinit var binding: ActivityFavouritesBinding
    private lateinit var favouritesAdapter: GridFavListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFavouritesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        initObservers()
    }

    private fun initViews() = with(binding) {

        // search list
        val rowCount = getListsGridSize()
        val layoutManager = RtlGridLayoutManager(this@FavouritesActivity, rowCount)
        favouritesList.layoutManager = layoutManager
        favouritesList.itemAnimator = DefaultItemAnimator()
        favouritesList.setHasFixedSize(true)

        favouritesAdapter =
            GridFavListAdapter(favouritesList, onClick = { story ->
                StoryDetailsActivity.showStory(
                    this@FavouritesActivity,
                    story.entityId,
                    EventManager.StoryStationType.FROM_FAV_ACTIVITY
                )
            }, onUnFavClick = { story ->
                clickOnRemoveFavouriteStory(story)
            }).apply {
                loadStateListener {
                    when (val refreshState = it.refresh) {
                        is LoadState.Error -> {
                            handleStoryListErrorView(refreshState.error)
                        }
                        else -> {}
                    }
                }

                changeSkeletonTextLineSpacing(lineSpacing = R.dimen.margin_padding_xNormal)

                newPageLoading.observe(this@FavouritesActivity) { isLoading ->
                    binding.loading.changeState(isLoading)
                }
            }

        favouritesList.apply {
            setAdapter(favouritesAdapter)
            setLayoutManager(layoutManager)
            setHasFixedSize(true)
        }

        lifecycleScope.launch {
            viewModel.allStoriesPaging.collectLatest { data ->
                favouritesAdapter.submitData(data)
                initScrollDownloadView(favouritesAdapter.itemCount)
            }
        }
        btnBackFav.setStoryClickListener {
            finish()
        }

        btnScrollDown.setStoryClickListener {
            favouritesList.smoothScrollToPosition(
                (favouritesList.layoutManager as GridLayoutManager).findLastVisibleItemPosition() + 1
            )
        }
    }

    private fun initObservers() {
        viewModel.loading.observe(this) { isLoading ->
            if (isLoading)
                showLoadingDialog()
            else
                hideLoadingDialog()
        }

        viewModel.isNightMode.observe(this) { nightMode ->
            if (nightMode) {
                binding.bgFavorite.setImageResource(R.drawable.bg_base_circle_night)
                binding.bgFavoriteTree.setImageResource(R.drawable.bg_base_tree_night)
            } else {
                binding.bgFavorite.setImageResource(R.drawable.bg_base_circle_day)
                binding.bgFavoriteTree.setImageResource(R.drawable.bg_base_tree_day)
            }
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            messageEvent.showToast(this)
        }

        viewModel.unFavSuccess.observe(this) {
            AppLog.d("${ProfileActivity.SECTION_FAVOURITES} =>> unfav success, sending result")
            setResult(
                RESULT_OK,
                Intent().apply {
                    putExtra(ProfileActivity.EXTRA_PROFILE_LISTS_CHANGED, true)
                    putExtra(
                        ProfileActivity.EXTRA_CHANGED_SECTION,
                        ProfileActivity.SECTION_FAVOURITES
                    )
                }
            )
        }


    }

    private fun initScrollDownloadView(itemCount: Int) {
        if (itemCount > getListsGridSize()) {
            binding.btnScrollDown.show()
            YoYo.with(Techniques.Bounce).duration(500).playOn(binding.btnScrollDown)
        } else
            binding.btnScrollDown.gone()
    }

    private fun handleStoryListErrorView(error: Throwable) {
        binding.favouritesList.gone()
        when (error) {
            is Error.Internet -> showInternetError()
            is Error.EmptyResult -> showNoDataView()
            else -> showServerError()
        }
    }

    private fun showInternetError() {
        binding.favouritesNoData.setData(
            if (viewModel.isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
            NoData.ErrorType.INTERNET_ERROR,
            R.string.error_no_network,
            R.string.retry
        ) {
            hideNoData()
            viewModel.getAllFavouritesStories()
        }
        binding.favouritesNoData.show()
    }

    private fun showServerError() {
        binding.favouritesNoData.setData(
            if (viewModel.isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
            NoData.ErrorType.SERVER_ERROR,
            R.string.error_server_unknown,
            R.string.retry
        ) {
            hideNoData()
            viewModel.getAllFavouritesStories()
        }
        binding.favouritesNoData.show()
    }

    private fun showNoDataView() {
        binding.favouritesNoData.setData(
            R.drawable.ic_no_fav_story,
            R.string.favourites_not_found_error
        )
        binding.favouritesNoData.show()
    }

    private fun hideNoData() {
        binding.favouritesList.show()
        binding.favouritesNoData.gone()
    }

    override fun onResume() {
        super.onResume()

        if (applicationContext.isMyServiceRunning(
                MediaPlaybackService::class.java
            )
        ) {
            MusicManager.getInstance().muteMusic()
        }

        viewModel.sendScreenViewEvent(activityName())

        viewModel.updateNightMode()
    }

    private fun clickOnRemoveFavouriteStory(storyModel: StoryUiModel) {
        DialogManager.showConfirmationDialogNewDesign(
            this,
            message = getString(R.string.delete_story),
            onPositive = {
                viewModel.unFaveStory(storyModel)
            },
            onNegative = {},
            closeDialogWhenClickOutside = true,
            nightMode = viewModel.isNightMode()
        )
    }
}

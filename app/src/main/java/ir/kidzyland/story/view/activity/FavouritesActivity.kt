package ir.kidzyland.story.view.activity

import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.view.adapter.GridStoryListAdapter
import ir.kidzyland.story.view.utils.EndlessRecyclerViewScrollListener
import ir.kidzyland.story.view.utils.RtlGridLayoutManager
import ir.kidzyland.story.view.utils.extension.*
import ir.kidzyland.story.viewmodel.FavouritesViewModel
import kotlinx.android.synthetic.main.activity_favourites.*

@AndroidEntryPoint
class FavouritesActivity : BaseActivity() {

    private val viewModel: FavouritesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favourites)

        initViews()
        initObservers()
    }

    private fun initViews() {
        // noData
        favouritesNoData.setData(R.drawable.ic_no_video, R.string.favourites_not_found_error)

        // search list
        val rowCount = getListsGridSize()
        val layoutManager = RtlGridLayoutManager(this, rowCount)
        favouritesList.layoutManager = layoutManager
        favouritesList.itemAnimator = DefaultItemAnimator()
        favouritesList.setHasFixedSize(true)
        val itemWidth = (windowManager.defaultDisplay.width - rowCount * 2 * resources.getDimensionPixelSize(
            R.dimen.margin_padding_small
        ) - 2 * resources.getDimensionPixelOffset(
            R.dimen.margin_padding_xxxLarge
        )) / rowCount
        favouritesList.adapter = GridStoryListAdapter(itemWidth, arrayListOf(), onClick = { story ->
            StoryDetailsActivity.showStory(this, story)
        })
        favouritesList.addOnScrollListener(object :
            EndlessRecyclerViewScrollListener(layoutManager) {
            override fun onLoadMore() {
                viewModel.getFavouritesList()
            }
        })

        btnBack.setStoryClickListener {
            finish()
        }
    }

    private fun initObservers() {
        viewModel.loading.observe(this) { isLoading ->
            favouritesLoading.changeState(isLoading)
        }

        viewModel.storiesUpdated.observe(this) { videos ->
            favouritesList.adapter?.let { (it as GridStoryListAdapter).addAll(videos) }
        }

        viewModel.noStoriesFound.observe(this) {
            if (it) {
                favouritesNoData.unFade()
            } else {
                favouritesNoData.fade()
            }
        }
    }

    override fun onResume() {
        super.onResume()

        favouritesList.adapter?.let {
            (it as GridStoryListAdapter).clear()
        }

        viewModel.resetData()
    }
}
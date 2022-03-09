package ir.kidzyland.story.view.activity

import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityFavouritesBinding
import ir.kidzyland.story.view.adapter.GridStoryListAdapter
import ir.kidzyland.story.view.utils.RtlGridLayoutManager
import ir.kidzyland.story.view.utils.extension.*
import ir.kidzyland.story.viewmodel.FavouritesViewModel

@AndroidEntryPoint
class FavouritesActivity : BaseActivity() {

    private val viewModel: FavouritesViewModel by viewModels()
    private lateinit var binding: ActivityFavouritesBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFavouritesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        initObservers()
    }

    private fun initViews() {
        // noData
        binding.apply {
            favouritesNoData.setData(R.drawable.ic_no_fav_story, R.string.favourites_not_found_error)

            // search list
            val rowCount = getListsGridSize()
            val layoutManager = RtlGridLayoutManager(this@FavouritesActivity, rowCount)
            favouritesList.layoutManager = layoutManager
            favouritesList.itemAnimator = DefaultItemAnimator()
            favouritesList.setHasFixedSize(true)
            val itemWidth =
                (windowManager.defaultDisplay.width - rowCount * 2 * resources.getDimensionPixelSize(
                    R.dimen.margin_padding_small
                ) - 2 * resources.getDimensionPixelOffset(
                    R.dimen.margin_padding_xxxLarge
                )) / rowCount
            favouritesList.adapter =
                GridStoryListAdapter(itemWidth, arrayListOf(), onClick = { story ->
                    StoryDetailsActivity.showStory(this@FavouritesActivity, story)
                })

            btnBack.setStoryClickListener {
                finish()
            }
        }

    }

    private fun initObservers() {
        viewModel.loading.observe(this) { isLoading ->
            binding.favouritesLoading.changeState(isLoading)
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            messageEvent.showToast(this)
        }


        viewModel.storiesUpdated.observe(this) { videos ->
            binding.favouritesList.adapter?.let { (it as GridStoryListAdapter).addAll(videos) }
        }

        viewModel.noStoriesFound.observe(this) {
            if (it) {
                binding.favouritesNoData.unFade()
            } else {
                binding.favouritesNoData.fade()
            }
        }
    }

    override fun onResume() {
        super.onResume()

        binding.favouritesList.adapter?.let {
            (it as GridStoryListAdapter).clear()
        }
        viewModel.resetData()
    }
}
package ir.kidzyland.story.view.activity

import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityStoryListBinding
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.view.adapter.GridStoryListAdapter
import ir.kidzyland.story.view.utils.EndlessRecyclerViewScrollListener
import ir.kidzyland.story.view.utils.RtlGridLayoutManager
import ir.kidzyland.story.view.utils.extension.*
import ir.kidzyland.story.viewmodel.StoryListViewModel

@AndroidEntryPoint
class StoryListActivity : BaseActivity() {

    private lateinit var binding: ActivityStoryListBinding
    private val viewModel: StoryListViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStoryListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        initObservers()

    }

    override fun onResume() {
        super.onResume()
        viewModel.isMute.value = MusicManager.getInstance().isMute
        viewModel.getListOfStories()
        viewModel.getProfile()

    }


    private fun initViews() {

        // story list
        val rowCount = getListsGridSize()
        val layoutManager = RtlGridLayoutManager(this, rowCount)

        binding.apply {

            storyListNoData.setData(R.string.error_no_network, R.string.retry) {
                storyListNoData.gone()
                viewModel.getListOfStories()
            }


            storyList.layoutManager = layoutManager
            storyList.itemAnimator = DefaultItemAnimator()
            storyList.setHasFixedSize(true)
            val itemWidth =
                (windowManager.defaultDisplay.width - rowCount * 2 * resources.getDimensionPixelSize(
                    R.dimen.margin_padding_small
                ) - 2 * resources.getDimensionPixelOffset(
                    R.dimen.margin_padding_xxxLarge
                )) / rowCount
            storyList.adapter =
                GridStoryListAdapter(itemWidth, arrayListOf(), onClick = { story ->
                    //viewModel.sendClickOnStory(story.title)
                    StoryDetailsActivity.showStory(this@StoryListActivity, story)

                })
            storyList.addOnScrollListener(object :
                EndlessRecyclerViewScrollListener(layoutManager) {
                override fun onLoadMore() {
                    viewModel.getListOfStories()
                }
            })

            btnHome.setStoryClickListener {
                onBackPressed()
            }

            btnProfile.setStoryClickListener {
                //TODO
            }

            binding.btnScrollDown.setStoryClickListener {
                binding.storyList.smoothScrollToPosition(
                    (binding.storyList.layoutManager as GridLayoutManager).findLastCompletelyVisibleItemPosition() + 1
                )
            }

            // toggle bg song
            playMute.setStoryClickListener {
                viewModel.toggleMainIntro()
            }

        }
    }

    private fun initObservers() {
        viewModel.loading.observe(this) { isLoading ->
            binding.storyListNoData.gone()
            binding.ListLoading.changeState(isLoading)
        }

        viewModel.storiesUpdated.observe(this) { stories ->
            binding.storyList.adapter?.let {
                (it as GridStoryListAdapter).addAll(stories)
            }
        }

        viewModel.noConnectionError.observe(this) { noConnection ->
            if (noConnection) {
                if (!viewModel.isStoriesLoaded())
                    binding.storyListNoData.show()
            } else {
                // hide noData
                binding.storyListNoData.gone()
            }
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

/*        viewModel.noVideosFound.observe(this) {
            if (it) {
                binding.storyListNoData.unFade()
            } else {
                binding.storyListNoData.fade()
            }
        }*/

        viewModel.notLoggedIn.observe(this) { notLoggedIn ->
            if (notLoggedIn) {
                binding.btnProfile.setStoryClickListener {
                    showLoginActivity(true)
                }
            } else {
                binding.btnProfile.setStoryClickListener {
                    //TODO
                    //ProfileActivity.showProfile(this)
                }
            }
        }

        viewModel.isMute.observe(this, { isMute ->
            changeStateOfBgSongImage(isMute)
        })

    }

    private fun changeStateOfBgSongImage(isMute: Boolean) {
        if (isMute)
            binding.playMute.setImageResource(R.drawable.ic_mute_music)
        else
            binding.playMute.setImageResource(R.drawable.ic_play_music)
    }

    override fun onBackPressed() {
        showMainActivity()
    }

}
package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.GridLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityStoryListBinding
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.view.adapter.GridStoryListAdapter
import ir.kidzyland.story.view.utils.EndlessRecyclerViewScrollListener
import ir.kidzyland.story.view.utils.RtlGridLayoutManager
import ir.kidzyland.story.view.utils.extension.*
import ir.kidzyland.story.viewmodel.StoryListViewModel

@AndroidEntryPoint
class StoryListActivity : BaseActivity() {

    companion object {

        fun showList(context: Context) {
            context.startActivity(Intent(context, StoryListActivity::class.java))
        }

    }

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

            storyListNoData.setData(
                R.color.white_transparent_10,
                R.string.error_no_network,
                R.string.retry
            ) {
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
                showMainActivity()
            }

            btnScrollDown.setStoryClickListener {
                storyList.smoothScrollToPosition(
                    (storyList.layoutManager as GridLayoutManager).findLastVisibleItemPosition() + 1
                )
            }

            // toggle bg song
            playMute.setStoryClickListener {
                viewModel.toggleMainIntro()
            }

            btnProfileParent.setStoryClickListener {
                showLoginActivity(true, notLoginText = getString(R.string.error_not_login_profile))
            }

            userAvatarParent.setStoryClickListener {
                ProfileActivity.showProfile(this@StoryListActivity)
            }

        }
    }

    private fun initObservers() {
        viewModel.loading.observe(this) { isLoading ->
            binding.storyListNoData.gone()
            if (isLoading && viewModel.showLoading)
                showLoadingDialog()
            else
                hideLoadingDialog()
        }

        viewModel.storiesUpdated.observe(this) { stories ->
            binding.storyList.adapter?.let {
                (it as GridStoryListAdapter).addAll(stories)
            }
        }


        viewModel.storyListEmptyStateCause.observe(this) { state ->
            if (!viewModel.isStoriesLoaded())
                when (state) {
                    EmptyStateCause.Internet -> showInternetError()
                    EmptyStateCause.Data -> showNoDataView()
                    EmptyStateCause.None -> hideNoData()
                    else -> showServerError()
                }
            else
                hideNoData()
        }


        viewModel.profileUpdated.observe(this) { user ->
            binding.userAvatar.loadAvatar(user.avatar)
            if (viewModel.isLoggedIn()) {
                binding.btnProfileParent.visibility = View.INVISIBLE
                binding.userAvatarParent.show()
            } else {
                binding.userAvatarParent.visibility = View.INVISIBLE
                binding.btnProfileParent.show()
            }
        }

        viewModel.notLoggedIn.observe(this) { notLoggedIn ->
            if (notLoggedIn) {
                binding.userAvatarParent.visibility = View.INVISIBLE
                binding.btnProfileParent.show()
            } else {
                binding.btnProfileParent.visibility = View.INVISIBLE
                binding.userAvatarParent.show()
            }
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            messageEvent.showToast(this)
        }

/*        viewModel.noVideosFound.observe(this) {
            if (it) {
                binding.storyListNoData.unFade()
            } else {
                binding.storyListNoData.fade()
            }
        }*/

        viewModel.isMute.observe(this) { isMute ->
            changeStateOfBgSongImage(isMute)
        }

    }

    private fun changeStateOfBgSongImage(isMute: Boolean) {
        if (isMute)
            binding.playMute.setImageResource(R.drawable.ic_mute_music)
        else
            binding.playMute.setImageResource(R.drawable.ic_play_music)
    }

    private fun showInternetError() {
        binding.storyListNoData.setData(
            R.color.white_transparent_10,
            R.string.error_no_network,
            R.string.retry
        ) {
            binding.storyListNoData.gone()
            viewModel.getListOfStories()
        }
        binding.storyListNoData.show()
    }

    private fun showServerError() {
        binding.storyListNoData.setData(
            R.drawable.bg_server_error,
            R.string.error_server_unknown,
            R.string.retry
        ) {
            binding.storyListNoData.gone()
            viewModel.getListOfStories()
        }
        binding.storyListNoData.show()
    }

    private fun showNoDataView() {
        binding.storyListNoData.setData(
            R.drawable.ic_no_fav_story,
            R.string.favourites_not_found_error
        )
        binding.storyListNoData.show()
    }

    private fun hideNoData() {
        binding.storyListNoData.gone()
    }

    override fun onBackPressed() {
        showMainActivity()
    }

}
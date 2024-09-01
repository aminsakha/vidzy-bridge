package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.GridLayoutManager
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityFavouritesBinding
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.NightMode
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.util.services.MediaPlaybackService
import ir.kidzyland.story.view.adapter.GridFavListAdapter
import ir.kidzyland.story.view.utils.RtlGridLayoutManager
import ir.kidzyland.story.view.utils.extension.getListsGridSize
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.isMyServiceRunning
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.widget.NoData
import ir.kidzyland.story.viewmodel.FavouritesViewModel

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
                GridFavListAdapter(itemWidth, arrayListOf(), onClick = { story ->

                    StoryDetailsActivity.showStory(
                        this@FavouritesActivity,
                        story.entityId,
                        EventManager.StoryStationType.FROM_FAV_ACTIVITY
                    )
                })

            btnBack.setStoryClickListener {
                finish()
            }

            // toggle bg song
            playMute.setStoryClickListener {
                viewModel.toggleMainIntro()
            }

            btnScrollDown.setStoryClickListener {
                favouritesList.smoothScrollToPosition(
                    (favouritesList.layoutManager as GridLayoutManager).findLastVisibleItemPosition() + 1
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

        nightModeViewModel.nightMode.observe(this) { nightMode ->
            if (nightMode == NightMode.NIGHT.name) {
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


        viewModel.storiesUpdated.observe(this) { stories ->
            if (stories.size > getListsGridSize()) {
                binding.btnScrollDown.show()
                YoYo.with(Techniques.Bounce).duration(500).playOn(binding.btnScrollDown)
            } else
                binding.btnScrollDown.gone()
            if (!stories.isNullOrEmpty()) {
                binding.favouritesList.adapter?.let { (it as GridFavListAdapter).addAll(stories) }
            }
        }

        viewModel.favesListEmptyStateCause.observe(this) { state ->
            if (!viewModel.isFavStoriesLoaded())
                when (state) {
                    EmptyStateCause.Internet -> showInternetError()
                    EmptyStateCause.Data -> showNoDataView()
                    EmptyStateCause.None -> hideNoData()
                    else -> showServerError()
                }
            else
                hideNoData()
        }

        viewModel.isMute.observe(this) { isMute ->
            changeStateOfBgSongImage(isMute)
        }
    }

    private fun showInternetError() {
        binding.favouritesNoData.setData(
            if (isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
            NoData.ErrorType.INTERNET_ERROR,
            R.string.error_no_network,
            R.string.retry
        ) {
            binding.favouritesNoData.gone()
            viewModel.resetData()
        }
        binding.favouritesNoData.show()
    }

    private fun showServerError() {
        binding.favouritesNoData.setData(
            if (isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
            NoData.ErrorType.SERVER_ERROR,
            R.string.error_server_unknown,
            R.string.retry
        ) {
            binding.favouritesNoData.gone()
            viewModel.resetData()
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

        viewModel.isMute.value = MusicManager.getInstance().isMute
        binding.favouritesList.adapter?.let {
            (it as GridFavListAdapter).clear()
        }
        viewModel.resetData()
        viewModel.sendScreenViewEvent(activityName())
    }

    private fun changeStateOfBgSongImage(isMute: Boolean) {
        if (isMute)
            binding.playMute.setIcon(R.drawable.ic_mute_music)
        else
            binding.playMute.setIcon(R.drawable.ic_play_music)
    }
}
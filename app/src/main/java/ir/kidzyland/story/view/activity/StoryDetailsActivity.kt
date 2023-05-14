package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityStoryDetailsBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.view.utils.extension.createImageUrlFromHash
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.hide
import ir.kidzyland.story.view.utils.extension.loadImageWithRoundedCornersLarge
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.sharePost
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.utils.extension.start
import ir.kidzyland.story.view.utils.extension.stop
import ir.kidzyland.story.view.utils.extension.toErrorEvent
import ir.kidzyland.story.view.widget.NoData
import ir.kidzyland.story.viewmodel.StoryDetailsViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.net.URLEncoder

@AndroidEntryPoint
class StoryDetailsActivity : BaseActivity() {

    private lateinit var binding: ActivityStoryDetailsBinding
    private val viewModel: StoryDetailsViewModel by viewModels()

    companion object {
        private const val EXTRA_STORY = "extra_story"
        private const val EXTRA_STORY_ID = "extra_story_id"
        private const val EXTRA_OPEN_FROM_LIST = "extra_open_from_list"
        private const val EXTRA__OPEN_FROM_FAVE = "extra_open_from_fave"
        private const val EXTRA__OPEN_FROM_SEARCH = "extra_open_from_search"
        private const val EXTRA__OPEN_FROM_DOWNLOAD = "extra_open_from_download"

        fun showStory(
            context: Context,
            story: StoryModel,
            openFromList: Boolean = false,
            openFromFave: Boolean = false,
            openFromSearch: Boolean = false,
            openFromDownload: Boolean = false
        ) {
            val intent = Intent(context, StoryDetailsActivity::class.java)
            intent.putExtra(EXTRA_STORY, story)
            intent.putExtra(EXTRA_OPEN_FROM_LIST, openFromList)
            intent.putExtra(EXTRA__OPEN_FROM_FAVE, openFromFave)
            intent.putExtra(EXTRA__OPEN_FROM_SEARCH, openFromSearch)
            intent.putExtra(EXTRA__OPEN_FROM_DOWNLOAD, openFromDownload)
            context.startActivity(intent)
        }

        fun showStory(context: Context, entityId: Long) {
            val intent = Intent(context, StoryDetailsActivity::class.java)
            intent.putExtra(EXTRA_STORY_ID, entityId)
            context.startActivity(intent)
        }

    }

    private var btnOpenStoryClicked = false
    private val TIME_CLICK_DELAY: Long = 500

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStoryDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setStoryClickListener {
            finish()
        }
        handleIntent()
        initObservers()

    }

    override fun onResume() {
        super.onResume()
        viewModel.getProfile()
    }

    override fun onPause() {
        super.onPause()
        btnOpenStoryClicked = false
        lifecycleScope.launch {
            MusicManager.getInstance().stopStoryTitleSound(false)
        }
    }


    private fun initObservers() {
        viewModel.notLoggedIn.observe(this) { notLoggedIn ->
            initOpenStoryButton()
            if (notLoggedIn) {
                binding.btnFavStory.setStoryClickListener {
                    showLoginActivity(true)
                }
            } else {
                binding.btnFavStory.setStoryClickListener {
                    viewModel.story.value?.let { story ->
                        viewModel.favStory(story)
                    }
                }
            }
        }

        viewModel.story.observe(this) { story ->
            story?.let {
                initView()
                CoroutineScope(Dispatchers.IO).launch {
                    viewModel.getIsStoryDownloaded(story.entityId)

                    delay(500)
                    MusicManager.getInstance().playStoryTitle(story.audioTitle)
                }

                viewModel.getFavFromDb(it.id)
                if (viewModel.storyId != null) {
                    initView()
                }
            }
        }

        viewModel.isFav.observe(this) { isFav ->
            changeFavBtnUi(isFav)
        }

        viewModel.isDownloaded.observe(this) { isDownloaded ->
            if (isDownloaded) {
                binding.tagDownloaded.show()
//                viewModel.story.value?.downloadState = DownloadState.DOWNLOAD_COMPLETED
            } else {
                binding.tagDownloaded.hide()
//                viewModel.story.value?.downloadState = DownloadState.IS_DOWNLOADING
            }
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            when (errorEvent.textRes.toErrorEvent().textRes) {
                R.string.error_no_network -> {
                    showInternetError()
                }

                R.string.error_server_unknown -> {
                    showServerError()
                }

                else -> {
                    errorEvent.showToast(this)
                }
            }
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            messageEvent.showToast(this)
        }

        viewModel.loading.observe(this) { isLoading ->
            if (isLoading) {
                binding.loading.start()
            } else {
                binding.loading.stop()
            }
        }

    }

    private fun changeFavBtnUi(isFav: Boolean) {
        if (isFav)
            binding.btnFavStory.setIcon(R.drawable.ic_fav_star)
        else
            binding.btnFavStory.setIcon(R.drawable.ic_fav)
    }

    private fun initView() {
        binding.apply {
            storyTitle.text = viewModel.story.value?.persianName
            storyImage.loadImageWithRoundedCornersLarge(
                createImageUrlFromHash(viewModel.story.value?.previewImage),
                resources.getDimensionPixelOffset(R.dimen.story_details_corner_size)
            )

            btnOpenStory.setStoryClickListener {

                if (!btnOpenStoryClicked) {
                    btnOpenStoryClicked = true

                    if (viewModel.canPlayStory()) {
                        viewModel.story.value?.let { story ->
                            when (viewModel.openFromPage) {
                                StoryDetailsViewModel.OpenFromPage.LIST_PAGE -> {
                                    viewModel.sendOpenStoryFromListPageEvent(
                                        story.entityId,
                                        story.persianName.toString()
                                    )
                                }

                                StoryDetailsViewModel.OpenFromPage.SEARCH_PAGE -> {
                                    viewModel.sendPlayStoryFromSearchPageEvent(
                                        story.entityId,
                                        story.persianName.toString()
                                    )
                                }

                                StoryDetailsViewModel.OpenFromPage.FAVE_PAGE -> {

                                }

                                StoryDetailsViewModel.OpenFromPage.DOWNLOAD_PAGE -> {

                                }
                            }
                            SingleStoryActivity.playStory(
                                context = this@StoryDetailsActivity,
                                story
                            )
                        }
                    } else
                        showLoginActivity(
                            true,
                            notLoginText = getString(R.string.error_not_login_open_story)
                        )

                    MusicManager.getInstance().stopStoryTitleSound(false)

                    lifecycleScope.launch {
                        delay(TIME_CLICK_DELAY)
                        btnOpenStoryClicked = false
                    }
                }
            }


            btnShareStory.setStoryClickListener {
                viewModel.sendClickOnShare()
                sharePost(
                    getString(
                        R.string.story_share_description,
                        viewModel.story.value?.persianName
                    )
                            + "\r\n"
                            + shareUrl()
                )
            }

        }
    }

    private fun showInternetError() {

        binding.storyDetailsNoData.setData(
            R.drawable.bg_error,
            NoData.ErrorType.INTERNET_ERROR,
            R.string.error_no_network_try_again,
            R.string.retry
        ) {
            binding.storyDetailsNoData.gone()
            handleIntent()
        }
        binding.storyDetailsNoData.show()
    }

    private fun showServerError() {
        binding.storyDetailsNoData.setData(
            R.drawable.bg_error,
            NoData.ErrorType.SERVER_ERROR,
            R.string.error_server_unknown,
            R.string.retry
        ) {
            binding.storyDetailsNoData.gone()
            handleIntent()
        }
        binding.storyDetailsNoData.show()
    }

    private fun initOpenStoryButton() {
        if (viewModel.canPlayStory()) {
            binding.bgOpenStory.setImageResource(R.drawable.bg_open_story_button)
            binding.btnOpenStory.setIcon(R.drawable.ic_play_story)
        } else {
            binding.bgOpenStory.setImageResource(R.drawable.bg_open_story_button_white)
            binding.btnOpenStory.setIcon(R.drawable.ic_log_in)
        }
    }

    private fun handleIntent() {
        intent?.extras?.apply {
            if (containsKey(EXTRA_STORY)) {
                viewModel.story.value = intent.extras?.getParcelable(EXTRA_STORY)
                if (intent.extras?.getBoolean(EXTRA_OPEN_FROM_LIST, false) == true)
                    viewModel.openFromPage = StoryDetailsViewModel.OpenFromPage.LIST_PAGE
                else if (intent.extras?.getBoolean(EXTRA__OPEN_FROM_FAVE, false) == true)
                    viewModel.openFromPage = StoryDetailsViewModel.OpenFromPage.FAVE_PAGE
                else if (intent.extras?.getBoolean(EXTRA__OPEN_FROM_SEARCH, false) == true)
                    viewModel.openFromPage = StoryDetailsViewModel.OpenFromPage.SEARCH_PAGE
                else if (intent.extras?.getBoolean(EXTRA__OPEN_FROM_DOWNLOAD, false) == true)
                    viewModel.openFromPage = StoryDetailsViewModel.OpenFromPage.DOWNLOAD_PAGE
                else {
                    //nothing
                }
            } else if (containsKey(EXTRA_STORY_ID)) {
                viewModel.storyId = getLong(EXTRA_STORY_ID)
                viewModel.getOneStory(viewModel.storyId!!)
            }
        }
    }


    private fun shareUrl(): String {
        val marketUrl: String = URLEncoder.encode("https://kidzy.land/parandeh", "utf-8")
        return if (BuildConfig.DEBUG)
            getString(
                R.string.story_deep_link_url_debug,
                marketUrl
            ) + viewModel.story.value?.entityId
        else
            getString(
                R.string.story_deep_link_url,
                marketUrl
            ) + viewModel.story.value?.entityId
    }

}
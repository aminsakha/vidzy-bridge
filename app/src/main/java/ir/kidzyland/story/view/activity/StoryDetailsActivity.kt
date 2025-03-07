package ir.kidzyland.story.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.R.string.rating_title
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
    override fun activityName(): String = "StoryDetailsActivity"

    private lateinit var binding: ActivityStoryDetailsBinding
    private val viewModel: StoryDetailsViewModel by viewModels()

    companion object {
        private const val EXTRA_STORY = "extra_story"
        private const val EXTRA_STORY_ID = "extra_story_id"
        private const val EXTRA_STORY_STATION = "extra_story_station"
        private const val EXTRA_STORY_SUBMITTED = "extra_story_submitted"
        private const val EXTRA_STORY_CAMPAIGN = "extra_story_campaign"

        fun showStory(
            context: Context,
            story: StoryModel,
            storyStationType: EventManager.StoryStationType = EventManager.StoryStationType.FROM_LIST_ACTIVITY,
            submitted: Boolean? = false,
        ) {
            val intent = Intent(context, StoryDetailsActivity::class.java)
            intent.putExtra(EXTRA_STORY, story)
            intent.putExtra(EXTRA_STORY_STATION, storyStationType)
            submitted?.let {
                intent.putExtra(EXTRA_STORY_SUBMITTED, submitted)
            }
            context.startActivity(intent)
        }

        fun showStory(
            context: Context,
            entityId: Long,
            storyStationType: EventManager.StoryStationType = EventManager.StoryStationType.FROM_LIST_ACTIVITY,
            submitted: Boolean? = false,
            isCampaign: Boolean? = false,
        ) {
            val intent = Intent(context, StoryDetailsActivity::class.java)
            intent.putExtra(EXTRA_STORY_ID, entityId)
            intent.putExtra(EXTRA_STORY_STATION, storyStationType)
            submitted?.let {
                intent.putExtra(EXTRA_STORY_SUBMITTED, submitted)
            }
            submitted?.let {
                intent.putExtra(EXTRA_STORY_CAMPAIGN, isCampaign)
            }
            context.startActivity(intent)
        }
    }

    private var btnPlayStoryClicked = false
    private val TIME_CLICK_DELAY: Long = 500

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStoryDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setStoryClickListener {
            finish()
        }
        // make rating bar rtl
        binding.ratingbar.scaleX = -1f
        handleIntent()
        initObservers()
    }

    override fun onResume() {
        super.onResume()
        viewModel.getProfile()
        viewModel.story.value?.let {
            viewModel.getStoryRateById(viewModel.story.value!!.entityId)
        }
        viewModel.sendScreenViewEvent(activityName())
    }

    override fun onPause() {
        super.onPause()
        btnPlayStoryClicked = false
        lifecycleScope.launch {
            MusicManager.getInstance().stopStoryTitleSound(false)
        }
    }

    private fun initObservers() {
        nightModeViewModel.isNightMode.observe(this) { nightMode ->
            if (viewModel.isCampaign) {
                binding.bgDetails.setImageResource(R.mipmap.bg_details_campaign)

            } else if (nightMode) {
                binding.bgDetails.setImageResource(
                    if (viewModel.submitted) {
                        R.drawable.bg_details_submitted_night
                    } else {
                        R.drawable.bg_story_details_night
                    }
                )
                binding.narrator.setTextColor(resources.getColor(R.color.primary_color_100))

            } else {
                binding.bgDetails.setImageResource(
                    if (viewModel.submitted) {
                        R.drawable.bg_details_submitted_day
                    } else {
                        R.drawable.bg_story_details_day
                    }
                )
                binding.narrator.setTextColor(resources.getColor(R.color.primary_color_800))
            }
        }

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
                    viewModel.getStoryRateById(story.entityId)
                    delay(500)
                    MusicManager.getInstance()
                        .playStoryTitle(baseContext, story.audioTitle, story.isStoryDownloaded())
                }

                viewModel.getFavFromDb(it.id)
                if (viewModel.storyId != null) {
                    initView()
                }

                viewModel.sendOpenStoryByStationEvent(
                    story.persianName ?: "",
                    viewModel.storyStation
                )

                if (viewModel.isGuestClicked) {
                    viewModel.sendOpenStoryAsGuestEvent()
                }

                if (viewModel.submitted) {
                    viewModel.sendOpenSubmittedStoryEvent(story.persianName ?: "")
                }
            }
        }

        viewModel.isFav.observe(this) { isFav ->
            changeFavBtnUi(isFav)
        }

        viewModel.isDownloaded.observe(this) { isDownloaded ->
            if (isDownloaded) {
                binding.tagDownloaded.show()
            } else {
                binding.tagDownloaded.hide()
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

        viewModel.storyRate.observe(this) { rate ->
            val roundRate = Math.round(rate * 10) / 10f
            binding.ratingbar.rating = roundRate
            val title =
                if (rate == 0f) {
                    getString(
                        rating_title
                    )
                } else {
                    getString(
                        rating_title
                    ) + "  $roundRate"
                }
            binding.rateTitle.text = title
        }

        viewModel.totalStoryRate.observe(this) { totalStoryRate ->
            val title =
                if (totalStoryRate == 0) {
                    getString(
                        R.string.rating_user_count_zero
                    )
                } else {
                    "  $totalStoryRate  " + getString(
                        R.string.rating_user_count
                    )
                }

            binding.rateUserCount.text = title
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
        if (isFav) {
            binding.btnFavStory.setIcon(R.drawable.ic_fav_star)
        } else {
            binding.btnFavStory.setIcon(R.drawable.ic_fav)
        }
    }

    private fun initView() {
        binding.apply {
            storyTitle.text = viewModel.story.value?.persianName
            storyImage.loadImageWithRoundedCornersLarge(
                createImageUrlFromHash(viewModel.story.value?.previewImage),
                resources.getDimensionPixelOffset(R.dimen.story_details_corner_size)
            )

            viewModel.story.value?.narrators?.let {
                if (it.isBlank()) {
                    narratorParent.gone()
                } else {
                    narrator.text = it
                    narratorParent.show()
                }
            }

            btnPlayStory.setStoryClickListener {
                if (!btnPlayStoryClicked) {
                    btnPlayStoryClicked = true

                    if (viewModel.isUserLoggedIn()) {
                        viewModel.story.value?.let { story ->
                            story.submitted = viewModel.submitted
                            viewModel.sendPlayStoryByStationEvent(
                                story.persianName.toString(),
                                viewModel.storyStation
                            )
                            SingleStoryActivity.playStory(
                                context = this@StoryDetailsActivity,
                                story
                            )
                        }
                    } else {
                        viewModel.sendGuestOpenLoginPageFromStoryEvent()
                        if (viewModel.storyId != null) {
                            LoginActivity.openActivityWithStoryInfo(
                                this@StoryDetailsActivity,
                                viewModel.story.value!!
                            )
                        } else {
                            showLoginActivity(
                                true,
                                notLoginText = getString(R.string.error_not_login_open_story)
                            )
                        }
                    }

                    MusicManager.getInstance().stopStoryTitleSound(false)


                    if (viewModel.submitted) {
                        viewModel.sendOpenSubmittedStoryEvent(
                            viewModel.story.value?.persianName ?: ""
                        )
                    }

                    lifecycleScope.launch {
                        delay(TIME_CLICK_DELAY)
                        btnPlayStoryClicked = false
                    }
                }
            }

            btnShareStory.setStoryClickListener {
                viewModel.sendClickOnShare()
                sharePost(
                    getString(
                        R.string.story_share_description,
                        viewModel.story.value?.persianName
                    ) +
                            "\r\n" +
                            shareUrl()
                )
            }
        }
    }

    private fun showInternetError() {
        binding.storyDetailsNoData.setData(
            if (isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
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
            if (isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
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
        if (!viewModel.isUserLoggedIn()) {
            viewModel.prepareGuestClickEvent()
        }
    }

    private fun handleIntent() {
        intent?.extras?.apply {
            if (containsKey(EXTRA_STORY)) {
                viewModel.story.value = intent.extras?.getParcelable(EXTRA_STORY)
            } else if (containsKey(EXTRA_STORY_ID)) {
                viewModel.storyId = getLong(EXTRA_STORY_ID)
                viewModel.getOneStory(viewModel.storyId!!)
            }

            if (containsKey(EXTRA_STORY_STATION)) {
                viewModel.storyStation =
                    intent.extras?.getSerializable(EXTRA_STORY_STATION) as EventManager.StoryStationType
            }

            if (containsKey(EXTRA_STORY_SUBMITTED)) {
                viewModel.submitted =
                    intent.extras?.getBoolean(EXTRA_STORY_SUBMITTED)!!
            }

            if (containsKey(EXTRA_STORY_CAMPAIGN)) {
                viewModel.isCampaign =
                    intent.extras?.getBoolean(EXTRA_STORY_CAMPAIGN)!!
            }
        }
    }

    private fun shareUrl(): String {
        val marketUrl: String = URLEncoder.encode("https://kidzy.land/parandeh", "utf-8")
        return if (BuildConfig.DEBUG) {
            getString(
                R.string.story_deep_link_url_debug,
                marketUrl
            ) + viewModel.story.value?.entityId
        } else {
            getString(
                R.string.story_deep_link_url,
                marketUrl
            ) + viewModel.story.value?.entityId
        }
    }
}

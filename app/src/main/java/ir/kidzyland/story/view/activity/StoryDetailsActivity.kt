package ir.kidzyland.story.view.activity

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.R.string.rating_title
import ir.kidzyland.story.databinding.ActivityStoryDetailsBinding
import ir.kidzyland.story.model.story.StoryUiModel
import ir.kidzyland.story.playback.ui.activity.StoryPlaybackActivity
import ir.kidzyland.story.util.EventManager
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.utils.extension.createImageUrlFromHash
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.hide
import ir.kidzyland.story.view.utils.extension.loadRoundedImageWithRetry
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.sharePost
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.utils.extension.stop
import ir.kidzyland.story.view.utils.extension.toErrorEvent
import ir.kidzyland.story.view.widget.NoData
import ir.kidzyland.story.view.widget.Toaster
import ir.kidzyland.story.viewmodel.StoryDetailsViewModel
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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

        fun showStory(
            context: Context,
            story: StoryUiModel,
            storyStationType: EventManager.StoryStationType =
                EventManager.StoryStationType.FROM_LIST_ACTIVITY,
            submitted: Boolean? = false,
        ) {
            val intent = Intent(context, StoryDetailsActivity::class.java)
            intent.putExtra(EXTRA_STORY, story)
            intent.putExtra(EXTRA_STORY_STATION, storyStationType)
            submitted?.let { intent.putExtra(EXTRA_STORY_SUBMITTED, submitted) }
            context.startActivity(intent)
        }

        fun showStory(
            context: Context,
            entityId: Long,
            storyStationType: EventManager.StoryStationType =
                EventManager.StoryStationType.FROM_LIST_ACTIVITY,
            submitted: Boolean? = false,
        ) {
            val intent = Intent(context, StoryDetailsActivity::class.java)
            intent.putExtra(EXTRA_STORY_ID, entityId)
            intent.putExtra(EXTRA_STORY_STATION, storyStationType)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            submitted?.let { intent.putExtra(EXTRA_STORY_SUBMITTED, submitted) }
            context.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStoryDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        handleIntent()
        initView()
        initObservers()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent()
    }

    override fun onResume() {
        super.onResume()
        MusicManager.getInstance().muteMusic()
        viewModel.sendScreenViewEvent(activityName())

        viewModel.updateNightMode()
    }

    private fun initView() =
        with(binding) {

            // make rating bar rtl
            ratingbar.scaleX = -1f

            btnBack.setStoryClickListener { finish() }

            btnPlayStory.setStoryClickListener {
                viewModel.handleClickOnPlayStory()
                MusicManager.getInstance().stopStoryTitleSound(false)
            }

            btnFavStory.setStoryClickListener { viewModel.handleClickOnFavStory() }

            btnShareStory.setStoryClickListener {
                viewModel.sendClickOnShare()
                sharePost(
                    getString(
                        R.string.story_share_description,
                        viewModel.story.value?.persianName,
                    ) + "\r\n" + shareUrl()
                )
            }

            btnDownload.setStoryClickListener { handleClickOnDownloadButton() }
        }

    private fun initObservers() {
        viewModel.isNightMode.observe(this) { nightMode ->
            if (nightMode) {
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

        viewModel.notLoggedIn.observe(this) {
            if (it)
                showLoginActivity(
                    showToast = true,
                    notLoginText = getString(R.string.error_not_login_open_story),
                )
        }

        viewModel.storyIsReadyForPlaying.observe(this) { showPlayerActivity ->
            if (showPlayerActivity) showStoryPlaybackActivity()
        }

        viewModel.story.observe(this) { story -> initStoryView(story) }

        viewModel.isFav.observe(this) { isFav -> changeFavBtnUi(isFav) }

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

        viewModel.messageEvent.observe(this) { messageEvent -> messageEvent.showToast(this) }

        viewModel.loading.observe(this) { isLoading ->
            if (isLoading) {
                binding.loading.stop()
                showLoadingDialog()
            } else {
                hideLoadingDialog()
            }
        }

        viewModel.navigateToProfile.observe(this) { shouldNavigate ->
            if (shouldNavigate == true) {
                binding.root.postDelayed(
                    {
                        ProfileActivity.showProfile(
                            this@StoryDetailsActivity,
                            scrollToDownloads = true,
                        )
                        viewModel.onNavigateToProfileHandled()
                    },
                    200,
                )
            }
        }

        viewModel.storyDetailsLoading.observe(this) { isLoading ->
            if (isLoading) {
                // Hide instantly
                binding.ratingGroup.visibility = View.INVISIBLE
                binding.btnPlayStory.visibility = View.INVISIBLE
                binding.btnDownload.visibility = View.INVISIBLE
                binding.btnShareStory.visibility = View.INVISIBLE
                binding.btnFavStory.visibility = View.INVISIBLE
            } else {
                // Show with fade-in animation
                listOf(
                        binding.ratingGroup,
                        binding.btnPlayStory,
                        binding.btnDownload,
                        binding.btnShareStory,
                        binding.btnFavStory,
                    )
                    .forEach { view ->
                        view.alpha = 0f
                        view.visibility = View.VISIBLE
                        view.animate().alpha(1f).setDuration(300).start()
                    }
            }
        }

        viewModel.needDownloadConformation.observe(this) {
            if (it) showDownloadConfirmationDialog()
        }

        viewModel.isExistInPausedDownloadList.observe(this) { isExist ->
            if (isExist) showContinueDownloadConfirmationDialog()
        }
        viewModel.isExistInDownloadingDownloadList.observe(this) { isExist ->
            if (isExist) showStopDownloadConfirmationDialog()
        }

        viewModel.storyDownloadState.observe(this) { handleIsDownloadedViews(it.isDownloaded()) }
    }

    private fun handleIsDownloadedViews(downloaded: Boolean) =
        with(binding) {
            if (downloaded) {
                tagDownloaded.show()
                btnDownload.gone()
            } else {
                tagDownloaded.hide()
            }
        }

    override fun onPause() {
        super.onPause()
        lifecycleScope.launch { MusicManager.getInstance().stopStoryTitleSound(false) }
    }

    override fun onStop() {
        if (!musicPreferenceViewModel.isBackgroundMusicMuted()) {
            MusicManager.getInstance().unMuteMusic()
        }
        super.onStop()
    }

    private fun showStoryPlaybackActivity() {
        viewModel.getStoryModel()?.let { storyModel ->
            StoryPlaybackActivity.playStory(context = this@StoryDetailsActivity, storyModel)
        }
    }

    private fun initStoryView(story: StoryUiModel) =
        with(binding) {

            // play story title
            lifecycleScope.launch(Dispatchers.IO) {
                delay(500)
                MusicManager.getInstance().playStoryTitle(story.audioTitle)
            }

            storyTitle.text = viewModel.story.value?.persianName
            storyImage.loadRoundedImageWithRetry(
                imageUrl = createImageUrlFromHash(imageHash = viewModel.story.value?.previewImage),
                cornerInPixel =
                    resources.getDimensionPixelOffset(R.dimen.story_details_corner_size),
                placeholder = R.drawable.ic_image_placeholder_small,
            )

            story.narrators?.let {
                if (it.isBlank()) {
                    narratorParent.gone()
                } else {
                    narrator.text = it
                    narratorParent.show()
                }
            }

            setRateView(story.rate, story.rateCount)

            changeFavBtnUi(story.isFaved)
        }

    private fun changeFavBtnUi(isFav: Boolean) {
        if (isFav) {
            binding.btnFavStory.setIcon(R.drawable.ic_fav_star)
        } else {
            binding.btnFavStory.setIcon(R.drawable.ic_fav)
        }
    }

    private fun handleClickOnStartDownload() {
        viewModel.getStoryModel()?.let {
            Toaster.message(this, R.string.single_download_is_started)
            viewModel.startDownload()
        }
    }

    private fun showDownloadConfirmationDialog() {
        DialogManager.showConfirmationDialog(
            context = this@StoryDetailsActivity,
            message = getString(R.string.want_to_download_story),
            onPositive = { handleClickOnStartDownload() },
            onNegative = {},
            closeDialogWhenClickOutside = true,
            nightMode = viewModel.isNightMode(),
        )
    }

    private fun showContinueDownloadConfirmationDialog() {
        DialogManager.showConfirmationDialog(
            context = this,
            message = getString(R.string.single_activity_is_downloading_description),
            onPositive = {
                viewModel.getStoryModel()?.let {
                    Toaster.message(this, R.string.single_download_is_started)
                    viewModel.resumeDownload()
                }
            },
            onNegative = {},
            closeDialogWhenClickOutside = false,
            nightMode = viewModel.isNightMode(),
        )
    }

    private fun showStopDownloadConfirmationDialog() {
        DialogManager.showConfirmationDialog(
            context = this,
            message = getString(R.string.single_activity_is_paused_description),
            onPositive = { viewModel.getStoryModel()?.let { viewModel.pauseDownload() } },
            onNegative = {},
            closeDialogWhenClickOutside = false,
            nightMode = viewModel.isNightMode(),
        )
    }

    private fun handleClickOnDownloadButton() {

        // check android 13+ notification
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED
            ) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }

        viewModel.handleClickOnDownloadButton()
    }

    private val requestNotificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean
            ->
            if (isGranted) {
                // User granted the permission
                showDownloadConfirmationDialog()
                return@registerForActivityResult
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                openNotificationSettings()
            }
        }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun openNotificationSettings() {
        val settingsIntent: Intent =
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        startActivity(settingsIntent)
    }

    private fun showInternetError() {
        binding.storyDetailsNoData.setData(
            if (viewModel.isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
            NoData.ErrorType.INTERNET_ERROR,
            R.string.error_no_network_try_again,
            R.string.retry,
        ) {
            binding.storyDetailsNoData.gone()
            handleIntent()
        }
        binding.storyDetailsNoData.show()
    }

    private fun showServerError() {
        binding.storyDetailsNoData.setData(
            if (viewModel.isNightMode()) R.drawable.bg_error_night else R.drawable.bg_error_day,
            NoData.ErrorType.SERVER_ERROR,
            R.string.error_server_unknown,
            R.string.retry,
        ) {
            binding.storyDetailsNoData.gone()
            handleIntent()
        }
        binding.storyDetailsNoData.show()
    }

    private fun setRateView(rate: Float, totalStoryRate: Int) {
        if (totalStoryRate == 0) {
            binding.ratingGroup.gone()
        } else {
            binding.ratingGroup.show()
            binding.rateUserCount.text =
                "  $totalStoryRate  " + getString(R.string.rating_user_count)
        }

        binding.ratingbar.rating = rate
        val title =
            if (rate == 0f) {
                getString(rating_title)
            } else {
                getString(rating_title) + "  ${String.format("%.1f", rate)}"
            }
        binding.rateTitle.text = title
    }

    private fun handleIntent() {
        intent?.extras?.apply {
            if (containsKey(EXTRA_STORY)) {
                intent.extras?.getParcelable<StoryUiModel>(EXTRA_STORY)?.let { story ->
                    viewModel.setStoryModel(story)
                }
            } else if (containsKey(EXTRA_STORY_ID)) {
                viewModel.storyId = getLong(EXTRA_STORY_ID)
                viewModel.getOneStory(viewModel.storyId!!)
            }

            if (containsKey(EXTRA_STORY_STATION)) {
                viewModel.storyStation =
                    intent.extras?.getSerializable(EXTRA_STORY_STATION)
                        as EventManager.StoryStationType
            }

            if (containsKey(EXTRA_STORY_SUBMITTED)) {
                viewModel.submitted = intent.extras?.getBoolean(EXTRA_STORY_SUBMITTED)!!
            }
        }
    }

    private fun shareUrl(): String {
        val marketUrl: String = URLEncoder.encode("https://kidzy.land/parandeh", "utf-8")
        return "https://kidzy.land/deeplink?schema=parandeh&forceOpenApp=true&market=$marketUrl&redirectUrl=/details?productId=" +
            viewModel.story.value?.entityId
    }
}

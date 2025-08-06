package ir.kidzyland.story.view.activity

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.support.v4.media.MediaBrowserCompat
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.MediaMetadataCompat.METADATA_KEY_YEAR
import android.support.v4.media.session.MediaControllerCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import android.text.TextUtils
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewOutlineProvider
import android.view.Window
import android.view.WindowManager
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DefaultItemAnimator
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.google.android.exoplayer2.PlaybackException.ERROR_CODE_TIMEOUT
import com.google.android.exoplayer2.PlaybackException.ERROR_CODE_UNSPECIFIED
import com.google.android.exoplayer2.ui.TimeBar
import dagger.hilt.android.AndroidEntryPoint
import eightbitlab.com.blurview.RenderScriptBlur
import ir.kidzy.logger.Logger
import ir.kidzygame.slider.model.Slide
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivitySingleStoryBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.util.downloader.DownloadConstants
import ir.kidzyland.story.util.downloader.DownloadForegroundService
import ir.kidzyland.story.util.downloader.TitleDownloadManager
import ir.kidzyland.story.util.messageHandler.ErrorEvent
import ir.kidzyland.story.util.messageHandler.MessageEvent
import ir.kidzyland.story.util.services.MediaPlaybackConstants
import ir.kidzyland.story.util.services.MediaPlaybackConstants.IS_LOADING_FALSE
import ir.kidzyland.story.util.services.MediaPlaybackConstants.IS_LOADING_TRUE
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_COMMAND_KEY_DOWNLOADED_STORY
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_COMMAND_KEY_ONLINE_STORY
import ir.kidzyland.story.util.services.MediaPlaybackConstants.REGISTER_ERROR_FALSE
import ir.kidzyland.story.util.services.MediaPlaybackConstants.REGISTER_ERROR_TRUE
import ir.kidzyland.story.util.services.MediaPlaybackConstants.REGISTER_NO_LINK_FALSE
import ir.kidzyland.story.util.services.MediaPlaybackConstants.REGISTER_NO_LINK_TRUE
import ir.kidzyland.story.util.services.MediaPlaybackConstants.STORY_ENDED
import ir.kidzyland.story.util.services.MediaPlaybackConstants.STORY_PLAY_INTERNET_ERROR
import ir.kidzyland.story.util.services.MediaPlaybackConstants.STORY_PLAY_SOURCE_ERROR
import ir.kidzyland.story.util.services.MediaPlaybackConstants.STORY_PLAY_SOURCE_ERROR_NOT_FOUND
import ir.kidzyland.story.util.services.MediaPlaybackConstants.STORY_PLAY_UNKNOWN_ERROR
import ir.kidzyland.story.util.services.MediaPlaybackService
import ir.kidzyland.story.view.activity.SingleStoryActivity.TextType.STORY_INFO
import ir.kidzyland.story.view.activity.SingleStoryActivity.TextType.STORY_TEXT
import ir.kidzyland.story.view.adapter.SuggestedStoryAdapter
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.utils.RtlGridLayoutManager
import ir.kidzyland.story.view.utils.extension.createImageUrlFromHash
import ir.kidzyland.story.view.utils.extension.disableKeepScreenOn
import ir.kidzyland.story.view.utils.extension.fade
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.hide
import ir.kidzyland.story.view.utils.extension.htmlToString
import ir.kidzyland.story.view.utils.extension.isFade
import ir.kidzyland.story.view.utils.extension.isMyServiceRunning
import ir.kidzyland.story.view.utils.extension.isVisible
import ir.kidzyland.story.view.utils.extension.keepScreenOn
import ir.kidzyland.story.view.utils.extension.loadStoryImage
import ir.kidzyland.story.view.utils.extension.millisToTimeString
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.utils.extension.start
import ir.kidzyland.story.view.utils.extension.stop
import ir.kidzyland.story.view.utils.extension.unFade
import ir.kidzyland.story.view.widget.Toaster
import ir.kidzyland.story.viewmodel.MainViewModel
import ir.kidzyland.story.viewmodel.SingleStoryViewModel
import ir.kidzyland.story.viewmodel.SingleStoryViewModel.Companion.downloadStartTime
import ir.kidzyland.story.viewmodel.SingleStoryViewModel.Companion.storyRegisterStartTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.io.File

@AndroidEntryPoint
class SingleStoryActivity : BaseActivity() {
    override fun activityName(): String = "SingleStoryActivity"

    private var isPermitToRunTimer: Boolean = true
    private lateinit var binding: ActivitySingleStoryBinding

    companion object {
        private const val EXTRA_STORY = "story_extra"
        private const val EXTRA_STORY_ID = "story_extra_id"
        private const val EXTRA_GUEST_MODE = "story_extra_guest"

        var isFirstPlay = true

        fun playStory(context: Context?, story: StoryModel, guestMode: Boolean = false) {
            context?.let {
                val intent = Intent(context, SingleStoryActivity::class.java)
                intent.putExtra(EXTRA_STORY, story)
                intent.putExtra(EXTRA_GUEST_MODE, guestMode)
                it.startActivity(intent)
            }
        }

        fun playStory(context: Context?, entityId: Long, guestMode: Boolean = false) {
            context?.let {
                val intent = Intent(context, SingleStoryActivity::class.java)
                intent.putExtra(EXTRA_STORY_ID, entityId)
                intent.putExtra(EXTRA_GUEST_MODE, guestMode)
                it.startActivity(intent)
            }
        }
    }

    private val viewModel: SingleStoryViewModel by viewModels()
    private var backedOnce = false
    private var storyHasText = false
    private var storyHasInfo = false
    private var guestMode = false

    private var sliderJob: Job? = null
    private var timerJob: Job? = null

    private var isShowingState = true
    private val INTERVAL_HIDING_SLIDER: Long = 10000

    private val mediaBrowserConnectionCallback = MediaBrowserConnectionCallback(this)
    private lateinit var mediaBrowser: MediaBrowserCompat
    private lateinit var mediaController: MediaControllerCompat

    // Create the timer flow
    val timer = (0..Int.MAX_VALUE)
        .asSequence()
        .asFlow()
        .onEach { delay(1_000) } // specify delay

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySingleStoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        mediaBrowser = MediaBrowserCompat(
            this,
            ComponentName(this, MediaPlaybackService::class.java),
            mediaBrowserConnectionCallback, null
        ).apply {
            connect()
        }

        handleIntentData()
        initObservers()

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    handleBackPressed()
                }
            }
        )
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            val isServiceRunning = applicationContext.isMyServiceRunning(
                DownloadForegroundService::class.java
            )
            viewModel.downloadStory(isServiceRunning)
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val settingsIntent: Intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                startActivity(settingsIntent)
            }
        }
    }

    private fun handleBackPressed() {
        if (binding.storyTextParent.isVisible()) {
            animateStoryTextParent()
        } else if (!backedOnce && viewModel.isSuggestedStoriesLoaded()) {
            viewModel.showSuggested()
            Toaster.message(this, getString(R.string.play_story_exit_description))
            backedOnce = true
        } else {
            showMainActivity()
        }
    }

    private fun handleIntentData() {
        // get story data from intent
        intent?.extras?.apply {
            if (containsKey(EXTRA_GUEST_MODE)) {
                guestMode = getBoolean(EXTRA_GUEST_MODE)
            }

            if (containsKey(EXTRA_STORY)) {
                viewModel.setStory(getParcelable(EXTRA_STORY)!!)
            } else if (containsKey(EXTRA_STORY_ID)) {
                viewModel.getOneStory(getLong(EXTRA_STORY_ID))
            }
        }
    }

    private fun resetPlayer(isSuggestedStory: Boolean) {
        if (mediaBrowser.isConnected) {
            if (isSuggestedStory) {
                reset()
            } else {
                mediaController.metadata?.let { metadata ->
                    metadata.description?.let { description ->
                        description.title?.let { title ->
                            if (title != viewModel.story.value!!.persianName) {
                                reset()
                            } else {
                                durationIsSet = false
                                viewModel.storyDuration.value = 0
                            }
                        }
                    }
                }
            }
        }
    }

    private fun reset() {
        mediaController.transportControls.seekTo(0)
        mediaController.transportControls.stop()
        binding.exoProgress.setPosition(0)
        binding.exoDuration.text = "00:00"
        binding.exoPosition.text = "00:00"
        durationIsSet = false
        viewModel.storyDuration.value = 0
        binding.exoPlay.setImageResource(R.drawable.ic_play)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
    }

    private fun initViews() {
        binding.apply {
            blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
            blurView.clipToOutline = true
            blurView.setupWith(playerParent)
                .setBlurAlgorithm(RenderScriptBlur(this@SingleStoryActivity))
                .setBlurRadius(20f)
                .setBlurAutoUpdate(true)

            retryBlurView.outlineProvider = ViewOutlineProvider.BACKGROUND
            retryBlurView.clipToOutline = true
            retryBlurView.setupWith(retryBlurView)
                .setBlurAlgorithm(RenderScriptBlur(this@SingleStoryActivity))
                .setBlurRadius(20f)
                .setBlurAutoUpdate(true)

            blurView.setOnClickListener {
                toggleShowingPlayMode(!isShowingState)
                if (isShowingState) {
                    createDelayForHidingSlider()
                }
            }

            storyTextParent.setOnClickListener {
                toggleShowingPlayMode(true)
                createDelayForHidingSlider()
            }
            storyText.setOnClickListener {
                toggleShowingPlayMode(true)
                createDelayForHidingSlider()
            }

            // set image to background
            val picture = viewModel.storyModel.previewImage
            if (!picture.isNullOrEmpty()) {
                binding.storyImage.loadStoryImage(createImageUrlFromHash(picture))
            }

            val displayWidth = resources.displayMetrics.widthPixels
            val paddingPix = (displayWidth / 3)
            storiesSlider.setSlidePadding(paddingPix / 2)

            val width = resources.displayMetrics.widthPixels - paddingPix
            val height = (width / 18) * 9

            val params = storiesSlider.layoutParams
            params.height = height
            storiesSlider.layoutParams = params

            storyTitle.text = viewModel.getStoryTitle()

            btnStoryText.setStoryClickListener {
                showTextLayer(STORY_TEXT)
                viewModel.sendShowStoryTextEvent()
            }

            btnStoryInfo.setStoryClickListener {
                showTextLayer(STORY_INFO)
                viewModel.sendShowStoryInfoEvent()
            }

            storyText.movementMethod = ScrollingMovementMethod()

            btnBack.setStoryClickListener {
                onBackPressed()
            }

            btnDownload.setStoryClickListener {
                if (!viewModel.isLoading()) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        val isServiceRunning = applicationContext.isMyServiceRunning(
                            DownloadForegroundService::class.java
                        )
                        viewModel.downloadStory(isServiceRunning)
                    }
                }
            }

            storiesSlider.setOnPageChanged {
                if (viewModel.isUserSlides) {
                    viewModel.updateUserSliderTimerWaitingCount()
                } else {
                    viewModel.isUserSlides = true
                }

                viewModel.calculateNextSlideTime(currentPlayerPosition)
            }

            if (!guestMode) {
                val rowCount = 5
                val layoutManager = RtlGridLayoutManager(this@SingleStoryActivity, rowCount)
                suggestedStoriesList.layoutManager = layoutManager
                suggestedStoriesList.itemAnimator = DefaultItemAnimator()
                suggestedStoriesList.setHasFixedSize(true)
                val itemWidth =
                    (
                            windowManager.defaultDisplay.width - rowCount * 2 * resources.getDimensionPixelSize(
                                R.dimen.margin_padding_small
                            ) - resources.getDimensionPixelOffset(
                                R.dimen.margin_padding_xxxLarge
                            ) - resources.getDimensionPixelOffset(
                                R.dimen.margin_padding_xxLarge
                            )
                            ) / rowCount
                suggestedStoriesList.adapter =
                    SuggestedStoryAdapter(itemWidth, arrayListOf(), onClick = { story ->
                        playSuggestedStory(story)
                    })
            }

            storiesSlider.setItemClickListener { adapterView, view, i, l ->
                toggleShowingPlayMode(!isShowingState)
                if (isShowingState) {
                    createDelayForHidingSlider()
                }
            }

            storiesSlider.setOnViewPagerClicked {
                toggleShowingPlayMode(!isShowingState)
                if (isShowingState) {
                    createDelayForHidingSlider()
                }
            }
        }

        binding.exoProgress.addListener(object : TimeBar.OnScrubListener {
            override fun onScrubMove(timeBar: TimeBar, position: Long) {
                // User is changing the seek position
            }

            override fun onScrubStart(timeBar: TimeBar, position: Long) {
                // User has started seeking
                updatePlayerPosition(position)
            }

            override fun onScrubStop(timeBar: TimeBar, position: Long, canceled: Boolean) {
                // User has finished seeking
                updatePlayerPosition(position)
            }
        })
    }

    private fun playSuggestedStory(story: StoryModel) {
        resetPlayer(true)
        hideSuggestedStories()
        toggleShowingPlayMode(true)
        removeSystemUi(window)
        viewModel.sendPlayStoryByStationEvent(
            story.persianName.toString(),
            EventManager.StoryStationType.FROM_PLAYER_ACTIVITY_SUGGESTED_LIST
        )
        viewModel.setStory(story)
        viewModel.getStory()
    }

    private var selectedType: TextType? = null
    private fun showTextLayer(textType: TextType) {
        checkAlignment(textType)

        if (binding.storyTextParent.isVisible() && selectedType == textType) {
            animateStoryTextParent()
            toggleShowingPlayMode(true)
            createDelayForHidingSlider()

            selectedType = null
        } else if (binding.storyTextParent.isVisible()) {
            when (textType) {
                STORY_INFO -> {
                    if (!TextUtils.isEmpty(viewModel.getStoryInfo())) {
                        Log.d("INFO_TEXT", viewModel.getStoryInfo())

                        viewModel.getStoryInfo().let { info ->
                            binding.storyText.text = info
                        }
                    }
                }

                STORY_TEXT -> {
                    if (!TextUtils.isEmpty(viewModel.getStoryText())) {
                        viewModel.getStoryText()?.let { text ->
                            binding.storyText.text = text.htmlToString()
                        }
                    }
                }
            }

            selectedType = textType
        } else {
            animateStoryTextParent()
            toggleShowingPlayMode(true)
            createDelayForHidingSlider()

            when (textType) {
                STORY_INFO -> {
                    if (!TextUtils.isEmpty(viewModel.getStoryInfo())) {
                        viewModel.getStoryInfo().let { info ->
                            binding.storyText.text = info
                        }
                    }
                }

                STORY_TEXT -> {
                    if (!TextUtils.isEmpty(viewModel.getStoryText())) {
                        viewModel.getStoryText()?.let { text ->
                            binding.storyText.text = text.htmlToString()
                        }
                    }
                }
            }
            selectedType = textType
        }
    }

    private fun downloadAndSaveStory() {
        viewModel.saveStoryModel()

        val downloadIntent =
            Intent(
                this@SingleStoryActivity,
                DownloadForegroundService::class.java
            )

        downloadIntent.putExtra(
            DownloadConstants.DOWNLOAD_COMMAND_KEY,
            DownloadConstants.DOWNLOAD_COMMAND_START
        )
        downloadIntent.putExtra(
            DownloadConstants.DOWNLOAD_STORY_MODEL_KEY,
            viewModel.storyModel
        )

        downloadIntent.putExtra(
            DownloadConstants.DOWNLOAD_STORY_MODEL_DOWNLOAD_SIZE,
            viewModel.downloadSizeLiveData.value
        )
        downloadIntent.putExtra(
            DownloadConstants.DOWNLOAD_STORY_MODEL_DOWNLOAD_LINK,
            viewModel.downloadLinkLiveData.value
        )
        downloadIntent.putExtra(
            DownloadConstants.DOWNLOAD_STORY_MODEL_DOWNLOADED_BYTES,
            0L
        )

        // Specify the service type for android 14
        downloadIntent.putExtra("service_type", "generic")

        ContextCompat.startForegroundService(
            this@SingleStoryActivity,
            downloadIntent
        )
    }

    private fun playStoryInBackground(
        storyType: String,
        entityId: Long,
        hash: String? = null,
    ) {
        MainViewModel.playingStoryType = storyType
        resetPlayer(false)

        viewModel.sendPlayStoryEvent()
        if (isFirstPlay) {
            viewModel.sendFromEnterToFirstPlayDurationEvent()
            isFirstPlay = false
        }

        val playStoryInBackgroundIntent =
            Intent(
                this@SingleStoryActivity,
                MediaPlaybackService::class.java
            )
        playStoryInBackgroundIntent.putExtra(
            MediaPlaybackConstants.PLAYBACK_COMMAND_KEY,
            storyType
        )
        playStoryInBackgroundIntent.putExtra(
            MediaPlaybackConstants.PLAYBACK_STORY_ENTITY_ID,
            entityId
        )

        hash?.let {
            playStoryInBackgroundIntent.putExtra(
                MediaPlaybackConstants.PLAYBACK_STORY_MODEL_HASH,
                hash
            )
        }

        viewModel.story.value?.submitted?.let {
            playStoryInBackgroundIntent.putExtra(
                MediaPlaybackConstants.PLAYBACK_STORY_MODEL_SUBMITTED,
                viewModel.story.value!!.submitted
            )
        }

        playStoryInBackgroundIntent.putExtra(
            MediaPlaybackConstants.PLAYBACK_STORY_REGISTER_START_TIME,
            storyRegisterStartTime
        )

        playStoryInBackgroundIntent.putExtra(
            MediaPlaybackConstants.PLAYBACK_STORY_NAME,
            viewModel.story.value?.persianName
        )
        playStoryInBackgroundIntent.putExtra(
            MediaPlaybackConstants.PLAYBACK_STORY_NARRATOR,
            viewModel.story.value?.narrators
        )

        playStoryInBackgroundIntent.putExtra(
            MediaPlaybackConstants.PLAYBACK_STORY_COVER_IMAGE_URL,
            BuildConfig.IMAGE_BASE_URL + viewModel.getStoryImage()
        )

        ContextCompat.startForegroundService(
            this@SingleStoryActivity,
            playStoryInBackgroundIntent
        )
    }

    private fun animateStoryTextParent() {
        if (binding.storyTextParent.isFade()) {
            binding.storyTextParent.show()
            binding.storiesSlider.fade()
            binding.suggestedStoriesList.gone()
            YoYo.with(Techniques.FadeInUp).duration(500).playOn(binding.storyTextParent)
        } else {
            YoYo.with(Techniques.FadeOutDown).duration(500).playOn(binding.storyTextParent)
            binding.storyTextParent.gone()
            if (!viewModel.suggestedIsShow) {
                binding.storiesSlider.unFade()
            } else {
                binding.suggestedStoriesList.show()
            }
        }
    }

    private fun hideStoryTextParent() {
        if (binding.storyTextParent.isVisible()) {
            YoYo.with(Techniques.FadeOutDown).duration(500).playOn(binding.storyTextParent)
            binding.storyTextParent.gone()
        }
    }

    private fun setStory(story: StoryModel?) {
        story?.let {
            createDelayForHidingSlider()
            backedOnce = false
            viewModel.updateStory(it)
            binding.storyTitle.text = viewModel.getStoryTitle()

            // set image to background
            val picture = viewModel.storyModel.previewImage
            if (!picture.isNullOrEmpty()) {
                binding.storyImage.loadStoryImage(createImageUrlFromHash(picture))
            }

            if (!viewModel.getStorySlides().isNullOrEmpty()) {
                viewModel.slideIsLoading.value = true

                viewModel.getStorySlides()?.let { slides ->
                    binding.storiesSlider.removeAllViews()
                    binding.storiesSlider.addSlides(
                        slides.map { imageHash ->
                            Slide(createImageUrlFromHash(imageHash))
                        }
                    )

                    YoYo.with(Techniques.ZoomIn).duration(1000).delay(0)
                        .playOn(binding.storiesSlider)
                    binding.storiesSlider.unFade()
                    viewModel.slideIsLoading.value = false
                }

                if (binding.storiesSlider.slideCount > 1) {
                    viewModel.hasSliderMoreThanOneSlide = true
                } else {
                    viewModel.hasSliderMoreThanOneSlide = false
                    return@let
                }

                if (viewModel.getStorySlidersTime() != null && !viewModel.getStorySlidersTime()!![0].isNullOrEmpty()) { // check slider Images have time

                    viewModel.getStorySlidersTime()?.let { times ->

                        viewModel.sliderItemsStartTimes = times.map { timeMillis ->
                            try {
                                timeMillis.toInt()
                            } catch (e: java.lang.Exception) {
                                0
                            }
                        }.sorted().toMutableList()

                        viewModel.sliderItemsStartTimes!![0] = 0
                    }
                    return@let
                }
            } else {
                // slider has no slide and use cover image
                viewModel.getStoryImage()?.let { image ->
                    val imageList = listOf(image)
                    binding.storiesSlider.removeAllViews()
                    binding.storiesSlider.addSlides(
                        imageList.map {
                            Slide(createImageUrlFromHash(image))
                        }
                    )
                    YoYo.with(Techniques.ZoomIn).duration(1000).delay(0)
                        .playOn(binding.storiesSlider)
                    binding.storiesSlider.unFade()
                }
            }
        }
        removeSystemUi(window)
    }

    private fun evaluateSlidesStartTimes(duration: Int, slideCount: Int): ArrayList<Int> {
        val list = arrayListOf<Int>()
        val chunk = duration / slideCount
        for (c in 0 until slideCount) {
            list.add(c * chunk)
        }
        return list
    }

    /**
     * find that text is persian or english
     * will check title first char
     */
    private fun checkAlignment(textType: TextType) {
        if (viewModel.getStoryTitle().isNotEmpty() &&
            (
                    (viewModel.getStoryTitle()[0].toInt() in 65..90) ||
                            (viewModel.getStoryTitle()[0].toInt() in 97..122)
                    ) &&
            textType == STORY_TEXT
        ) {
            binding.storyText.gravity = Gravity.LEFT
        } else {
            binding.storyText.gravity = Gravity.RIGHT
        }
    }

    /**
     * Observers
     */
    private fun initObservers() {
        viewModel.showDownloadDialog.observe(this) { show ->
            if (show) {
                DialogManager.showConfirmationDialogNewDesign(
                    this@SingleStoryActivity,
                    resources.getString(R.string.want_to_download_story),
                    onPositive = {
                        viewModel.startDownloadEvent()
                        downloadStartTime = System.currentTimeMillis()

                        if (viewModel.getStoryAudioTitle().isEmpty()) {
                            downloadAndSaveStory()
                        } else {
                            val titleDownloadManager =
                                TitleDownloadManager(this@SingleStoryActivity)
                            val audioUrl: String =
                                BuildConfig.STORY_BASE_URL + viewModel.getStoryAudioTitle()
                            titleDownloadManager.downloadTitle(
                                audioUrl,
                                viewModel.getStoryAudioTitle(),
                                object : TitleDownloadManager.DownloadListener {
                                    override fun onDownloadComplete(file: File) {
                                        Log.d("DOWNLOAD", "Title download completed")
                                        downloadAndSaveStory()
                                    }

                                    override fun onDownloadFailed(errorMessage: String?) {
                                        Log.d("DOWNLOAD", "File download failed")
                                    }
                                }
                            )
                        }
                    },
                    onNegative = {},
                    true,
                    nightMode = isNightMode()
                )
            }
        }

        viewModel.showDownloadLimitToast.observe(this) { freeDownloadLimitCount ->
            viewModel.messageEvent.value = MessageEvent(
                getString(
                    R.string.more_than_allowed_download_count,
                    freeDownloadLimitCount.toString()
                )
            )
        }

        viewModel.downloadStoryModel.observe(this) { it ->
            it?.let {
                it.audioFile?.let { audioFile ->
                    if (!isTheSameMusicIsPlaying(it)) {
                        MainViewModel.selectedStoryModel = it
                        playStoryInBackground(
                            PLAYBACK_COMMAND_KEY_DOWNLOADED_STORY,
                            it.entityId,
                            audioFile
                        )
                    }
                }
            }
        }

        viewModel.onlineStoryModel.observe(this) {
            it?.let {
                it.audioFile?.let { audioFile ->
                    if (!isTheSameMusicIsPlaying(it)) {
                        MainViewModel.selectedStoryModel = it
                        playStoryInBackground(
                            PLAYBACK_COMMAND_KEY_ONLINE_STORY,
                            it.entityId,
                            audioFile
                        )
                    }
                }
            }
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

        viewModel.registerError.observe(this) { registerError ->
//            if (registerError) {
//                binding.retryBlurView.setOnClickListener {
//                    viewModel.registerStory(
//                        entityId = viewModel.storyModel.entityId
//                    )
//                }
//                binding.retryBlurView.show()
//            } else {
//                binding.retryBlurView.gone()
//            }
        }

        viewModel.emptyHLSLinkError.observe(this) { emptyHLSLinkError ->
            Log.d("NEW_TEST", "emptyHLSLinkError.observe -> $emptyHLSLinkError")

            if (emptyHLSLinkError) {
                binding.retryBlurView.setOnClickListener {
                    retryPlaying()
                }
                binding.exoPlay.setOnClickListener {
                    retryPlaying()
                }
                viewModel.loading.value = false
                binding.retryBlurView.show()
                MainViewModel.selectedStoryModel = null
                Log.d("NEW_TEST", "emptyHLSLinkError.observe -> retryBlurView.show")
            } else {
                binding.retryBlurView.gone()
                Log.d("NEW_TEST", "emptyHLSLinkError.observe -> retryBlurView.gone")
            }
        }

        viewModel.getStoryError.observe(this) { getStoryError ->
            Log.d("NEW_TEST", "getStoryError.observe -> $getStoryError")

            if (getStoryError) {
                binding.retryBlurView.setOnClickListener {
                    viewModel.getStory()
                    Log.d("NEW_TEST", "getStoryError.observe -> get story call")
                }
                binding.retryBlurView.show()
                Log.d("NEW_TEST", "getStoryError.observe -> retryBlurView.show")
            } else if (viewModel.emptyHLSLinkError.value != true) {
                binding.retryBlurView.gone()

                Log.d(
                    "NEW_TEST",
                    "getStoryError.observe -> emptyHLSLinkError === ${viewModel.emptyHLSLinkError.value}"
                )
                Log.d("NEW_TEST", "getStoryError.observe -> retryBlurView.gone")
            }
        }

        viewModel.messageEvent.observe(this) { messageEvent ->
            messageEvent.showToast(this)
        }

        viewModel.storyIsLoading.observe(this) { isLoading ->
            Log.d("LOADINGGGG", "storyIsLoading $isLoading")

            if (isLoading) {
                binding.loading.start()
            } else {
                binding.loading.stop()
                removeSystemUi(window)
            }
        }

        viewModel.slideIsLoading.observe(this) { isLoading ->
            Log.d("LOADINGGGG", "slideIsLoading $isLoading")

            if (isLoading == true) {
                binding.loading.start()
            } else if (isLoading == false) {
                binding.loading.stop()
                removeSystemUi(window)
            }
        }

        viewModel.loading.observe(this) { isLoading ->
            Log.d("LOADINGGGG", "loading $isLoading")

            if (isLoading) {
                binding.loading.start()
            } else {
                binding.loading.stop()
                removeSystemUi(window)
            }
        }

        viewModel.showSuggestedView.observe(this) { isShow ->
            if (isShow && !guestMode) {
                binding.suggestedStoriesList.adapter?.let {
                    if (viewModel.isSuggestedStoriesLoaded()) {
                        (it as SuggestedStoryAdapter).clear()
                        it.addAll(viewModel.suggestedStories)
                    }
                }
                hideStoryTextParent()
                showSuggestedStories()
            }
        }

        viewModel.storyIsPlaying.observe(this) { isPlaying ->
            Logger.d("Story is Playing : $isPlaying")
            if (isPlaying) {
                if (!guestMode) {
                    hideSuggestedStories()
                }
                keepScreenOn()
                createDelayForHidingSlider()
            } else {
                disableKeepScreenOn()
            }
        }

        viewModel.story.observe(this) {
            initViews()
            setStory(it)
        }

        viewModel.storyDuration.observe(this) {
            if (it > 0 && binding.storiesSlider.slideCount > 1 && viewModel.sliderItemsStartTimes == null) {
                viewModel.sliderItemsStartTimes =
                    evaluateSlidesStartTimes(
                        (it / 1000).toInt(),
                        binding.storiesSlider.slideCount
                    )
                viewModel.calculateNextSlideTime(0)
            }
        }

        viewModel.downloadSizeLiveData.observe(this) { downloadSize ->
            viewModel.storyModel.size = downloadSize
        }

        viewModel.downloadLinkLiveData.observe(this) { downloadLink ->
            downloadLink?.let {
                viewModel.showDownloadDialog.postValue(true)
            }
        }

        viewModel.showDownloadIcon.observe(this) { showIcon ->
            if (showIcon) binding.btnDownload.show() else binding.btnDownload.hide()
        }

        viewModel.showTextIcon.observe(this) { showTextIcon ->
            storyHasText = showTextIcon
            if (showTextIcon) binding.btnStoryText.show() else binding.btnStoryText.hide()
        }

        viewModel.showInfoIcon.observe(this) { showInfoIcon ->
            storyHasInfo = showInfoIcon
            if (showInfoIcon) binding.btnStoryInfo.show() else binding.btnStoryInfo.gone()
        }
    }

    /*private fun retryPlaying() {
        viewModel.onlineStoryModel.value?.let {
            it.audioFile?.let { audioFile ->
                MainViewModel.selectedStoryModel = it
                Log.d("NEW_TEST", "emptyHLSLinkError.observe -> playStoryInBackground")
                playStoryInBackground(
                    PLAYBACK_COMMAND_KEY_ONLINE_STORY,
                    it.entityId,
                    audioFile
                )
            }
        }
    }*/

    private fun isTheSameMusicIsPlaying(story: StoryModel): Boolean {
        return (mediaBrowser.isConnected &&
                MainViewModel.playingStoryType == PLAYBACK_COMMAND_KEY_ONLINE_STORY &&
                story.entityId == (MainViewModel.selectedStoryModel?.entityId ?: 0)
                && mediaController.playbackState.state == PlaybackStateCompat.STATE_PLAYING)
    }

    private fun showSuggestedStories() {
        viewModel.suggestedIsShow = true
        try {
            if (binding.suggestedStoriesList.isFade() && !binding.suggestedStoriesList.isVisible() && viewModel.isSuggestedStoriesLoaded()) {
                binding.suggestedStoriesList.show()
                binding.storiesSlider.fade()
                YoYo.with(Techniques.FadeInUp).duration(500)
                    .playOn(binding.suggestedStoriesList)
            }
        } catch (e: Exception) {
        }
        removeSystemUi(window)
    }

    private fun hideSuggestedStories() {
        viewModel.suggestedIsShow = false
        try {
            if (binding.suggestedStoriesList.isVisible()) {
                YoYo.with(Techniques.FadeOutDown).duration(500)
                    .playOn(binding.suggestedStoriesList)
                binding.suggestedStoriesList.gone()
                binding.storiesSlider.unFade()
            }
        } catch (e: Exception) {
        }
    }

    override fun onStart() {
        super.onStart()
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            delay(100)
            MusicManager.getInstance().pauseMusic()
        }
        if (viewModel.storyModelIsInitialized() && !viewModel.storyIsInitialized()) {
            viewModel.getStory()
        }

        if (MainViewModel.selectedStoryModel != null && viewModel.storyIsInitialized()) {
            if (MainViewModel.selectedStoryModel!!.entityId != viewModel.story.value!!.entityId) {
                viewModel.story.value = MainViewModel.selectedStoryModel
            }
        }

        if (mediaBrowser.isConnected) {
            startTimer()
        }

        viewModel.sendScreenViewEvent(activityName())
    }

    override fun onPause() {
        super.onPause()
        timerJob?.cancel()
        playerWentBackground()
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaBrowser.disconnect()
    }

    private fun playerWentBackground() {
        val playerWentBackgroundIntent =
            Intent(
                this@SingleStoryActivity,
                MediaPlaybackService::class.java
            )

        playerWentBackgroundIntent.putExtra(
            MediaPlaybackConstants.PLAYER_WENT_BACKGROUND,
            true
        )

        ContextCompat.startForegroundService(
            this@SingleStoryActivity,
            playerWentBackgroundIntent
        )
    }

    private fun showRatingDialog() {
        DialogManager.showRateStoryDialog(
            this@SingleStoryActivity,
            getString(R.string.rating_dialog_text),
            onPositive = { rate ->
                viewModel.rateStory(viewModel.story.value!!.postId?.toInt() ?: 0, rate)
                viewModel.sendRateStoryEvent(viewModel.story.value?.persianName ?: "")
            },
            onDismiss = {
            },
            true,
            viewModel.isNightMode()
        )
    }

    private fun initializeSliderItemsStartTimes(duration: Long) {
        if (duration > 0 && binding.storiesSlider.slideCount > 1 && viewModel.sliderItemsStartTimes == null) {
            viewModel.sliderItemsStartTimes =
                evaluateSlidesStartTimes(
                    (duration / 1000).toInt(),
                    binding.storiesSlider.slideCount
                )
            viewModel.calculateNextSlideTime(0)
            Log.d("SLIDERR", "initializeSliderItemsStartTimes ------>duration: $duration ")
        }
    }

    private var lastPlayerPosition = 0
    private var currentPlayerPosition = 0
    private var durationIsSet = false

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = CoroutineScope(Dispatchers.Main).launch {
            timer.collect {
                if (mediaBrowser.isConnected) {
                    currentPlayerPosition =
                        (mediaController.playbackState.position / 1000).toInt()
                    Log.d("PLAYS_TATE", "currentPlayerPosition: $currentPlayerPosition ")
                    Log.d(
                        "PLAYS_TATE",
                        "mediaController.playbackState: ${mediaController.playbackState} "
                    )

                    mediaController.metadata?.let {
                        it.getLong(
                            MediaMetadataCompat.METADATA_KEY_DURATION
                        ).let { duration ->
                            if (duration > 0 && duration != viewModel.storyDuration.value) {
                                binding.exoDuration.text = duration.millisToTimeString()
                                binding.exoProgress.setDuration(duration)
                                viewModel.storyDuration.value = duration
                                durationIsSet = true
                                if (viewModel.slideIsLoading.value != true) {
                                    viewModel.storyIsLoading.value = false
                                }
                                initializeSliderItemsStartTimes(duration)
                            }
                        }
                    }

                    if (durationIsSet) {
                        // calculate rating dialog show time
                        if (
                            viewModel.isLoggedIn() &&
                            viewModel.story.value?.isStoryDownloaded() != true &&
                            viewModel.story.value?.isRated == false
                        ) {
                            viewModel.storyDuration.value?.let {
                                if (
                                    (mediaController.playbackState.position > (viewModel.storyDuration.value!! - 15000)
                                            ) && !viewModel.dialogRatingShowed
                                ) {
                                    showRatingDialog()
                                    viewModel.dialogRatingShowed = true
                                }
                            }
                        }

                        binding.exoPosition.text =
                            mediaController.playbackState.position.millisToTimeString()
                        binding.exoProgress.setBufferedPosition(mediaController.playbackState.bufferedPosition)
                        binding.exoProgress.setPosition(mediaController.playbackState.position)

                        if (!viewModel.getStorySlides()
                                .isNullOrEmpty() && viewModel.getStorySlides()?.size!! > 1
                        ) {
                            // check if seekbar changed mannualy
                            if (Math.abs(currentPlayerPosition - lastPlayerPosition) > 3) {
                                viewModel.calculateNextSlideTime(currentPlayerPosition)
                                viewModel.userSlideChangeTimer = 0
                            }

                            lastPlayerPosition = currentPlayerPosition

                            if (viewModel.userSlideChangeTimer > 0) {
                                if (viewModel.userSlideChangeTimer == 1) {
                                    viewModel.sendUserChangedStorySliderEvent()
                                    viewModel.calculateNextSlideTime(currentPlayerPosition)
                                }
                                viewModel.userSlideChangeTimer--
                                return@collect
                            }

                            if (binding.storiesSlider.getCurrentPosition() != viewModel.currentCalculatedPageNumber) {
                                viewModel.isUserSlides = false
                                binding.storiesSlider.slide(viewModel.currentCalculatedPageNumber)
                                return@collect
                            }

                            if (lastPlayerPosition >= (viewModel.nextSlideTime)) {
                                viewModel.isUserSlides = false
                                viewModel.currentCalculatedPageNumber =
                                    viewModel.nextCalculatedPageNumber
                                binding.storiesSlider.slide(viewModel.nextCalculatedPageNumber)
                            }
                        }
                    }
                } else {
                    lastPlayerPosition = 0
                    currentPlayerPosition = 0
                }
            }
        }
    }

    private fun updatePlayerPosition(position: Long) {
        if (durationIsSet) {
            mediaController.transportControls.seekTo(position)
            viewModel.userSlideChangeTimer = 0
        }
    }

    private fun toggleShowingPlayMode(show: Boolean) {
        resizeSlider(binding.storiesSlider, show)
        if (show) {
            isShowingState = true
            binding.btnBack.show()
            binding.controlLayout.show()
            binding.storyTitle.show()
            binding.backGroundBottom.show()
            binding.backGroundTop.show()
            if (storyHasText) {
                binding.btnStoryText.show()
            }
            if (storyHasInfo) {
                binding.btnStoryInfo.show()
            }
            if (viewModel.isDownloadReady() && !guestMode) {
                binding.btnDownload.show()
            }
        } else {
            isShowingState = false
            binding.btnBack.gone()
            binding.controlLayout.gone()
            binding.storyTitle.gone()
            binding.backGroundBottom.gone()
            binding.backGroundTop.gone()
            if (viewModel.isDownloadReady() && !guestMode) {
                binding.btnDownload.gone()
            }
            if (storyHasText) {
                binding.btnStoryText.hide()
            }

            if (storyHasInfo) {
                binding.btnStoryInfo.gone()
            }
        }
        removeSystemUi(window)
    }

    fun removeSystemUi(window: Window) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    // resize slider view
    private fun resizeSlider(view: View, showState: Boolean) {
        var scaleX = 1.2f
        var scaleY = 1.2f
        if (showState) {
            scaleX = 1f
            scaleY = 1f
        }
        // Set the pivot point to the center of the view
        view.pivotX = view.width / 2f
        view.pivotY = view.height / 2f
        view.animate().scaleX(scaleX).scaleY(scaleY)
    }

    // create delay for hiding slider after INTERVAL_HIDING_SLIDER seconds
    private fun createDelayForHidingSlider() {
        if (isPermitToRunTimer) {
            isPermitToRunTimer = false
            sliderJob = lifecycleScope.launch {
                delay(INTERVAL_HIDING_SLIDER)
                isPermitToRunTimer = true
                // do your work
                toggleShowingPlayMode(false)
            }
        } else {
            sliderJob?.cancel()
            isPermitToRunTimer = true
            createDelayForHidingSlider()
        }
    }

    private inner class MediaBrowserConnectionCallback(private val context: Context) :
        MediaBrowserCompat.ConnectionCallback() {
        /**
         * Invoked after [MediaBrowserCompat.connect] when the request has successfully
         * completed.
         */
        override fun onConnected() {
            // Get a MediaController for the MediaSession.
            Log.d("PLAY_BACK", "onConnected method called")
            mediaController = MediaControllerCompat(context, mediaBrowser.sessionToken).apply {
                registerCallback(MediaControllerCallback())
            }

            if (mediaController.playbackState.state == PlaybackStateCompat.STATE_PLAYING) {
                // Update your UI to reflect the new state
                binding.exoPlay.setImageResource(R.drawable.ic_pause)
                binding.exoPlay.setOnClickListener {
                    mediaController.transportControls.pause()
                }
            } else {
                binding.exoPlay.setImageResource(R.drawable.ic_play)
                binding.exoPlay.setOnClickListener {
                    mediaController.transportControls.play()
                }
            }

            viewModel.downloadStoryModel.value?.let {
                mediaController.transportControls.playFromMediaId(it.audioFile.toString(), null)
            }

            //it will observe playing state to keep screen On
            mediaController.playbackState?.let { playbackState ->
                val isPlaying = playbackState.state == PlaybackStateCompat.STATE_PLAYING
                updateKeepScreenOn(isPlaying)
            }

            startTimer()
        }

        /**
         * Invoked when the client is disconnected from the media browser.
         */
        override fun onConnectionSuspended() {
            Log.d("PLAY_BACK", "onConnectionSuspended method called")
        }

        /**
         * Invoked when the connection to the media browser failed.
         */
        override fun onConnectionFailed() {
            Log.d("PLAY_BACK", "onConnectionFailed method called")
        }
    }

    private inner class MediaControllerCallback : MediaControllerCompat.Callback() {

        override fun onPlaybackStateChanged(state: PlaybackStateCompat?) {
            Log.d("PLAY_BACK", "onPlaybackStateChanged method called ----------------> $state")

            binding.exoPlay.setOnClickListener {
                // Since this is a play/pause button, you'll need to test the current state
                // and choose the action accordingly
                if (state?.state == PlaybackStateCompat.STATE_PLAYING) {
                    mediaController.transportControls.pause()
                } else {
                    mediaController.transportControls.play()
                }
            }

            when (state?.state) {
                PlaybackStateCompat.STATE_PLAYING -> {
                    // Update your UI to reflect the new state
                    binding.exoPlay.setImageResource(R.drawable.ic_pause)
                    viewModel.storyIsLoading.value = false
                    Log.d("LOADING", "Story is Loading false STATE_PLAYING")

                    retryPosition = 0
                    binding.retryBlurView.gone()
                }

                PlaybackStateCompat.STATE_PAUSED -> {
                    // Update your UI to reflect the new state
                    binding.exoPlay.setImageResource(R.drawable.ic_play)
                }

                PlaybackStateCompat.STATE_STOPPED -> {
                    // Update your UI to reflect the new state
                    binding.exoPlay.setImageResource(R.drawable.ic_play)
                }

                PlaybackStateCompat.STATE_BUFFERING -> {
                    binding.exoPlay.setImageResource(R.drawable.ic_pause)
                }

                PlaybackStateCompat.STATE_ERROR -> {
                    Log.e("PLAY_BACK", "Activity - onPlaybackStateChanged : STATE_ERROR")

                    configForPlayerError()
                }

                PlaybackStateCompat.STATE_NONE -> {
                    Log.e(
                        "PLAY_BACK",
                        "Activity - onPlaybackStateChanged : STATE_NONE  -->>  onplay"
                    )
                    configAfterRemoveNotification()
                }

                else -> {
                    Log.e("PLAY_BACK", "state ==== - onPlaybackStateChanged : ${state?.state}")

                }
            }
        }

        override fun onMetadataChanged(metadata: MediaMetadataCompat?) {
            // When ExoPlayer stops we will receive a callback with "empty" metadata. This is a
            // metadata object which has been instantiated with default values. The default value
            // for media ID is null so we assume that if this value is null we are not playing
            // anything.

            // we use METADATA_KEY_YEAR for mediaSource error
            metadata?.bundle?.let {
                if (it.getLong(METADATA_KEY_YEAR, 0).toInt() == 0) {
                    // nothing to do
                } else if (it.getLong(METADATA_KEY_YEAR, 0).toInt() == ERROR_CODE_TIMEOUT) {
                    viewModel.errorEvent.postValue(ErrorEvent(textRes = R.string.error_no_network_try_again))
                } else if (it.getLong(METADATA_KEY_YEAR, 0)
                        .toInt() == ERROR_CODE_UNSPECIFIED
                ) {
//                    viewModel.errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_unknown_error))
                } else if (it.getLong(METADATA_KEY_YEAR, 0) == STORY_ENDED) {
                    reset()
                    MainViewModel.nextStoryModel?.let {
                        viewModel.story.value = MainViewModel.nextStoryModel
                        viewModel.dialogRatingShowed = false
                    }

                    DialogManager.cancelRatingDialog(this@SingleStoryActivity)
                } else if (it.getLong(METADATA_KEY_YEAR, 0) == IS_LOADING_TRUE) {
                    viewModel.storyIsLoading.value = true
                    Logger.d("LOADING", "Story is Loading true METADATA_KEY_YEAR")
                } else if (it.getLong(METADATA_KEY_YEAR, 0) == IS_LOADING_FALSE) {
                    viewModel.storyIsLoading.value = false
                    Log.d("LOADING", "Story is Loading false METADATA_KEY_YEAR")
                } else if (it.getLong(METADATA_KEY_YEAR, 0) == REGISTER_ERROR_TRUE) {
                    viewModel.registerError.value = true
                } else if (it.getLong(METADATA_KEY_YEAR, 0) == REGISTER_ERROR_FALSE) {
                    viewModel.registerError.value = false
                } else if (it.getLong(
                        METADATA_KEY_YEAR,
                        0
                    ) == STORY_PLAY_SOURCE_ERROR_NOT_FOUND
                ) {
                    viewModel.errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_source_error_not_found))
                } else if (it.getLong(METADATA_KEY_YEAR, 0) == REGISTER_NO_LINK_TRUE) {
                    Log.d("NEW_TEST", "onMetadataChanged -> Metadata(REGISTER_NO_LINK_TRUE)")

                    viewModel.errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_unknown_error))
                    viewModel.emptyHLSLinkError.value = true
                } else if (it.getLong(METADATA_KEY_YEAR, 0) == REGISTER_NO_LINK_FALSE) {
                    Log.d("NEW_TEST", "onMetadataChanged -> Metadata(REGISTER_NO_LINK_FALSE)")
                    viewModel.emptyHLSLinkError.value = false
                } else if (it.getLong(METADATA_KEY_YEAR, 0) == STORY_PLAY_INTERNET_ERROR) {
                    Log.e("PLAY_BACK", "Activity - onMetadataChanged : STORY_PLAY_INTERNET_ERROR")

                    viewModel.errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_source_error))

                } else if (it.getLong(METADATA_KEY_YEAR, 0) == STORY_PLAY_UNKNOWN_ERROR) {
                    viewModel.errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_unknown_error))
                    viewModel.storyIsLoading.value = false
                } else if (it.getLong(METADATA_KEY_YEAR, 0) == STORY_PLAY_SOURCE_ERROR) {
                    viewModel.errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_unknown_error))
                    viewModel.storyIsLoading.value = false

                } else {
                }
            }
        }

        override fun onQueueChanged(queue: MutableList<MediaSessionCompat.QueueItem>?) {
            Log.d("PLAY_BACK", "onQueueChanged method called")
        }

        override fun onSessionEvent(event: String?, extras: Bundle?) {
            super.onSessionEvent(event, extras)
            when (event) {
//                NETWORK_FAILURE -> networkFailure.postValue(true)
            }
        }

        /**
         * Normally if a [MediaBrowserServiceCompat] drops its connection the callback comes via
         * [MediaControllerCompat.Callback] (here). But since other connection status events
         * are sent to [MediaBrowserCompat.ConnectionCallback], we catch the disconnect here and
         * send it on to the other callback.
         */
        override fun onSessionDestroyed() {
            mediaBrowserConnectionCallback.onConnectionSuspended()
            Log.d("PLAY_BACK", "onSessionDestroyed method called")
        }
    }

    private fun configForPlayerError() {
        viewModel.loading.value = false
        retryPosition = mediaController.playbackState.position
        Log.e(
            "PLAY_BACK",
            "configForPlayerError ------------>>>   retryPosition = ${retryPosition}"
        )

        binding.exoPlay.setImageResource(R.drawable.ic_play)
        binding.retryBlurView.show()
        binding.retryBlurView.setOnClickListener {
            retryPlaying()
        }
//        binding.exoPlay.setOnClickListener {
//            retryPlaying()
//        }
    }

    private fun configAfterRemoveNotification() {
        binding.exoPlay.setImageResource(R.drawable.ic_play)
        binding.exoPlay.setOnClickListener {
            retryPlaying()
        }
    }

    // Keep screen on while playing
    private fun updateKeepScreenOn(playWhenReady: Boolean) {
        if (playWhenReady) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    enum class TextType {
        STORY_INFO,
        STORY_TEXT
    }

    // متغیر برای ذخیره موقعیت هنگام خطا
    private var retryPosition: Long = 0L

    private fun retryPlaying() {
        // چک اتصال اینترنت
        /*if (!isNetworkConnected()) {
            showNoInternetError()
            return
        }
*/
        // ارسال موقعیت ذخیره شده به سرویس
        Log.e("PLAY_BACK", "retryPlaying() ->> retryPosition = ${retryPosition}")
        mediaController.transportControls.seekTo(retryPosition)
        mediaController.transportControls.play()

        // یا اگر نیاز به راه اندازی مجدد سرویس است:
        viewModel.onlineStoryModel.value?.let { story ->
            val intent = Intent(this, MediaPlaybackService::class.java).apply {
                putExtra(
                    MediaPlaybackConstants.PLAYBACK_COMMAND_KEY,
                    PLAYBACK_COMMAND_KEY_ONLINE_STORY
                )
                putExtra(MediaPlaybackConstants.PLAYBACK_STORY_ENTITY_ID, story.entityId)
                putExtra(MediaPlaybackConstants.PLAYBACK_LAST_POSITION, retryPosition)
            }
            ContextCompat.startForegroundService(this, intent)
        }
    }
}
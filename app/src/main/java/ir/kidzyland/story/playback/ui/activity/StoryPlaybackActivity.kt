package ir.kidzyland.story.playback.ui.activity

import android.content.*
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.*
import android.webkit.URLUtil
import android.widget.ImageButton
import androidx.activity.*
import androidx.annotation.OptIn
import androidx.core.content.FileProvider
import androidx.core.view.*
import androidx.lifecycle.*
import androidx.media3.common.*
import androidx.media3.common.Player.STATE_ENDED
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.recyclerview.widget.DefaultItemAnimator
import com.bumptech.glide.Glide
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.google.common.util.concurrent.ListenableFuture
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.PlayStoryProgress
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityStoryPlaybackBinding
import ir.kidzyland.story.model.story.StoryUiModel
import ir.kidzyland.story.playback.ui.service.MediaPlaybackService
import ir.kidzyland.story.playback.ui.service.StoryPlaybackService
import ir.kidzyland.story.slider.model.Slide
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.view.activity.BaseActivity
import ir.kidzyland.story.view.activity.HomeActivity
import ir.kidzyland.story.view.adapter.SuggestedStoryAdapter
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.utils.RtlGridLayoutManager
import ir.kidzyland.story.view.utils.extension.*
import kotlinx.coroutines.*
import kotlinx.coroutines.guava.await
import java.io.File
import kotlin.time.Duration.Companion.seconds

@AndroidEntryPoint
class StoryPlaybackActivity : BaseActivity() {
    private lateinit var binding: ActivityStoryPlaybackBinding
    private val viewModel: StoryPlaybackViewModel by viewModels()
    private lateinit var controllerFuture: ListenableFuture<MediaController>
    private var controller: MediaController? = null
    private var mediaItemBuilder: MediaItem.Builder? = null
    private var sliderPositionCheckJob: Job? = null
    private var controllerShowingJob: Job? = null
    private var isShowingControllers = true
    private var currentPlaybackState: StoryPlaybackState = StoryPlaybackState.Idle
    private var loadedCoverImageUrl: String? = null
    private var emitted25 = false
    private var emitted50 = false
    private var emitted75 = false
    private var emitted80 = false

    override fun activityName(): String = this.javaClass.simpleName

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        handleIntentData()

        binding = ActivityStoryPlaybackBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initViews()
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            delay(100)
            MusicManager.getInstance().pauseMusic()
        }
    }

    private fun handleIntentData() {
        intent?.extras?.apply {
            if (containsKey(STORY_MODEL)) {
                (getParcelable(STORY_MODEL) as? StoryUiModel)?.let { viewModel.setStoryModel(it) }
            } else if (containsKey(STORY_ID)) {
                getLong(STORY_ID).let { viewModel.storyEntityId = it }
            }
        }
    }

    private fun initViews() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        binding.blurView.apply {
            outlineProvider = ViewOutlineProvider.BACKGROUND
            clipToOutline = true
            setupWith(binding.blurTarget)
            setBlurRadius(15f)
        }
        initSentenceView()
        binding.retryRoot.setOnClickListener { viewModel.loadStory() }
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    handleBackPressed()
                }
            },
        )
        binding.back.setStoryClickListener {
            if (
                viewModel.playbackState.value == StoryPlaybackState.Info ||
                    viewModel.playbackState.value == StoryPlaybackState.Sentence
            ) {
                viewModel.changePlaybackState(state = StoryPlaybackState.Playing)
            } else {
                onBackPressed()
            }
        }

        binding.showSentence.setStoryClickListener {
            if (viewModel.playbackState.value == StoryPlaybackState.Sentence) {
                viewModel.changePlaybackState(state = StoryPlaybackState.Playing)
            } else {
                viewModel.changePlaybackState(state = StoryPlaybackState.Sentence)
            }
        }
        binding.showInfo.setStoryClickListener {
            if (viewModel.playbackState.value == StoryPlaybackState.Info) {
                viewModel.changePlaybackState(state = StoryPlaybackState.Playing)
            } else {
                viewModel.changePlaybackState(state = StoryPlaybackState.Info)
            }
        }
        binding.sentence.setOnTouchListener { _, event ->
            if (isTouchOnControllerStrip(event)) {
                forwardTouchToController(event)
                true
            } else {
                false
            }
        }
        binding.slider.setOnPageChanged {
            viewModel.sliderPageChanged()
            toggleShowingControllingItems(overrideShow = false)
        }
        binding.slider.setItemClickListener { _, _, _, _ -> toggleShowingControllingItems() }
        binding.slider.setOnViewPagerClicked { toggleShowingControllingItems() }
        initSuggestionsView()
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                try {
                    initializeController()
                    retrieveEntityIdFromControllerIfAvailable()
                    initObservers()
                    setupPlayer()
                    addControllerListener()
                    awaitCancellation()
                } finally {
                    binding.playerView.player = null
                    releaseController()
                }
            }
        }
    }

    private fun initSentenceView() {
        binding.sentence.movementMethod = ScrollingMovementMethod.getInstance()
        binding.sentence.isVerticalScrollBarEnabled = true
    }

    private fun setSentenceText(text: CharSequence) {
        binding.sentence.text = text
        binding.sentence.scrollTo(0, 0)
    }

    private fun isTouchOnControllerStrip(event: MotionEvent): Boolean {
        val playerLocation = IntArray(2)
        binding.playerView.getLocationOnScreen(playerLocation)
        val controllerTop =
            playerLocation[1] + binding.playerView.height -
                resources.getDimensionPixelSize(R.dimen.bg_single_shadow_bottom_height) -
                resources.getDimensionPixelSize(R.dimen.margin_padding_xLarge)
        return event.rawY >= controllerTop
    }

    private fun forwardTouchToController(event: MotionEvent) {
        val controllerView =
            binding.playerView.findViewById<View>(androidx.media3.ui.R.id.exo_controller)
                ?: binding.playerView
        val controllerLocation = IntArray(2)
        controllerView.getLocationOnScreen(controllerLocation)
        val controllerEvent = MotionEvent.obtain(event)
        controllerEvent.setLocation(
            event.rawX - controllerLocation[0],
            event.rawY - controllerLocation[1],
        )
        controllerView.dispatchTouchEvent(controllerEvent)
        controllerEvent.recycle()
    }

    private fun retrieveEntityIdFromControllerIfAvailable() {
        if (viewModel.isStoryIdNotSet() && controller != null) {
            getStoryId(controller?.currentMediaItem)?.let {
                if (viewModel.storyEntityId != it) {
                    viewModel.storyEntityId = it
                }
            }
        }
    }

    private fun initSuggestionsView() =
        with(binding) {
            closeSuggestion.setOnClickListener { finish() }
            repeatBackground.setOnClickListener {
                viewModel.changePlaybackState(state = StoryPlaybackState.Playing)
                if (slider.size > 0) {
                    slider.slide(0)
                }
                controller?.seekTo(0)
                controller?.play()
            }
            val rowCount = resources.getInteger(R.integer.suggested_story_row_count)
            val layoutManager = RtlGridLayoutManager(this@StoryPlaybackActivity, rowCount)
            suggestionsList.layoutManager = layoutManager
            suggestionsList.itemAnimator = DefaultItemAnimator()
            suggestionsList.setHasFixedSize(true)
            suggestionsList.adapter =
                SuggestedStoryAdapter(
                    arrayListOf(),
                    onClick = { story ->
                        viewModel.changePlaybackState(state = StoryPlaybackState.Playing)
                        viewModel.setStoryModel(story)
                    },
                )
        }

    @OptIn(UnstableApi::class)
    private fun toggleShowingControllingItems(overrideShow: Boolean? = null) {
        val showControllers = overrideShow ?: !isShowingControllers
        resizeSlider(showControllers.not())
        isShowingControllers = showControllers
        binding.title.visibleOrInvisible(showControllers)
        binding.back.visibleOrInvisible(showControllers)
        binding.showSentence.visibleOrInvisible(showControllers && viewModel.hasStorySentence())
        binding.showInfo.visibleOrGone(showControllers && viewModel.hasStoryInfo())
        binding.playerView.apply {
            if (showControllers) {
                showController()
            } else {
                hideController()
            }
        }
        removeSystemUi(window)
        if (showControllers) {
            updateControllersShowingTimeout()
        }
    }

    private fun resizeSlider(scale: Boolean) {
        val scaleX = if (scale) 1.2f else 1f
        val scaleY = if (scale) 1.2f else 1f
        binding.slider.apply {
            pivotX = width / 2f
            pivotY = height / 2f
            binding.slider.animate().scaleX(scaleX).scaleY(scaleY)
        }
    }

    fun checkSliderNewPosition() {
        sliderPositionCheckJob?.cancel()
        sliderPositionCheckJob =
            lifecycleScope.launch {
                while (true) {
                    if (binding.playerView.player?.isPlaying == true) {
                        val currentPlayerPosition = binding.playerView.player?.currentPosition ?: 0
                        val mediaDuration = binding.playerView.player?.duration ?: 0
                        val currentSliderPosition = binding.slider.getCurrentPosition()
                        viewModel.checkSliderNewPosition(
                            currentSliderPosition = currentSliderPosition,
                            mediaDuration = mediaDuration,
                            currentPlayerPosition = currentPlayerPosition,
                        )
                        viewModel.checkToShowRatingDialog(
                            mediaDuration = mediaDuration,
                            currentPlayerPosition = currentPlayerPosition,
                        )
                    }
                    delay(1.seconds)
                }
            }
    }

    private fun updateControllersShowingTimeout() {
        if (controllerShowingJob?.isActive == true) {
            controllerShowingJob?.cancel()
        }
        controllerShowingJob =
            lifecycleScope.launch {
                delay(10.seconds)
                toggleShowingControllingItems(overrideShow = false)
            }
    }

    private suspend fun initializeController() {
        controllerFuture =
            MediaController.Builder(
                    this,
                    SessionToken(this, ComponentName(this, StoryPlaybackService::class.java)),
                )
                .buildAsync()
        controller = controllerFuture.await()
    }

    @OptIn(UnstableApi::class)
    private fun setupPlayer() {
        binding.playerView.player = controller
        binding.playerView.controllerAutoShow = false
        binding.playerView.controllerHideOnTouch = false
        binding.playerView.controllerShowTimeoutMs = 0
        binding.playerView.showController()
        binding.playerView.videoSurfaceView?.apply { visibility = View.GONE }
        binding.playerView.player.apply {
            val fastForwardButton = findViewById<ImageButton>(R.id.exo_ffwd_custom)
            val rewindButton = findViewById<ImageButton>(R.id.exo_rew_custom)
            fastForwardButton.setOnClickListener {
                val newPosition = (this?.currentPosition?.plus(10_000))?.coerceAtMost(duration)
                newPosition?.let { this.seekTo(newPosition) }
            }

            rewindButton.setOnClickListener {
                val newPosition = (this?.currentPosition?.minus(10_000))?.coerceAtMost(duration)
                newPosition?.let { this.seekTo(newPosition) }
            }
        }
    }

    private fun getStoryId(currentMediaItem: MediaItem?): Long? {
        return currentMediaItem?.mediaMetadata?.extras?.let { extras ->
            if (extras.containsKey(STORY_ID)) extras.getLong(STORY_ID) else null
        } ?: currentMediaItem?.mediaId?.toLongOrNull()
    }

    @OptIn(UnstableApi::class)
    private fun preparePlayer(mediaItemBuilder: MediaItem.Builder?) {
        if (mediaItemBuilder == null) return
        val isSameItem = controller?.currentMediaItem?.mediaId == viewModel.storyEntityId.toString()
        if (controller?.isPlaying == true && isSameItem) {
            return
        }
        val story = viewModel.storyModel.value
        val entityId = viewModel.storyEntityId.takeIf { it != NOT_SET } ?: story?.entityId ?: 0L
        val metadata =
            MediaMetadata.Builder()
                .apply {
                    setTitle(story?.persianName)
                    setArtist(story?.author)
                    setAlbumTitle(story?.collectionPersianName)
                    setDescription(story?.aboutStory)
                    setExtras(Bundle().apply { putLong(STORY_ID, entityId) })
                }
                .build()
        val mediaItem =
            mediaItemBuilder.setMediaId(entityId.toString()).setMediaMetadata(metadata).build()
        story?.previewImage?.let { image ->
            viewModel.viewModelScope.launch {
                val artworkUri =
                    createArtworkUri(
                        storyEntityId = story.entityId,
                        bitmapProvider = {
                            loadBitmap(
                                context = applicationContext,
                                imageUrl = createImageUrlFromHash(image),
                            )
                        },
                    )
                val updatedMetadata =
                    mediaItem.mediaMetadata.buildUpon().setArtworkUri(artworkUri).build()
                controller?.setMediaItem(
                    mediaItem.buildUpon().setMediaMetadata(updatedMetadata).build()
                )
            }
        }
        controller?.setMediaItem(mediaItem)
        controller?.playWhenReady = false
        controller?.prepare()
        if (viewModel.playbackState.value != StoryPlaybackState.Suggestions) {
            viewModel.changePlaybackState(StoryPlaybackState.Playing)
            controller?.play()
        }
    }

    private suspend fun createArtworkUri(
        storyEntityId: Long,
        bitmapProvider: suspend () -> Bitmap,
    ): Uri? {
        val file = File(cacheDir, "artwork_${storyEntityId}.jpg")

        if (file.exists().not()) {
            file.outputStream().use {
                bitmapProvider().compress(Bitmap.CompressFormat.JPEG, 50, it)
            }
        }

        val artworkUri = FileProvider.getUriForFile(this, "${this.packageName}.fileprovider", file)
        return artworkUri
    }

    private fun addControllerListener() {
        controller?.addListener(
            object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    viewModel.sendStoryPlayFailedEvent(error.message ?: error.errorCodeName)
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    /**
                     * Playback state. One of {@link #STATE_IDLE}, {@link #STATE_BUFFERING},
                     * {@link #STATE_READY} or {@link #STATE_ENDED}.
                     */
                    if (playbackState == STATE_ENDED) {
                        viewModel.showSuggestionsIfAvailable()
                    }
                    super.onPlaybackStateChanged(playbackState)
                }

                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    if (isPlaying) {
                        observePlayerProgress(controller!!)
                    }
                    super.onIsPlayingChanged(isPlaying)
                }
            }
        )
    }

    private fun observePlayerProgress(player: Player) {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.startTrackingPlayerProgress(player).collect { (pos, dur) ->
                    if (dur == 0L) return@collect

                    val percent = (pos * 100f) / dur

                    when {
                        percent >= 25 && !emitted25 -> {
                            emitted25 = true
                            viewModel.sendStoryPlayedEvent(PlayStoryProgress.STORY_25_PERCENT)
                        }

                        percent >= 50 && !emitted50 -> {
                            emitted50 = true
                            viewModel.sendStoryPlayedEvent(PlayStoryProgress.STORY_50_PERCENT)
                        }

                        percent >= 75 && !emitted75 -> {
                            emitted75 = true
                            viewModel.sendStoryPlayedEvent(PlayStoryProgress.STORY_75_PERCENT)
                        }

                        percent > 80 && !emitted80 -> {
                            emitted80 = true
                            viewModel.sendStoryCompletedEvent()
                        }
                    }
                }
            }
        }
    }

    private fun releaseController() {
        MediaController.releaseFuture(controllerFuture)
    }

    @OptIn(UnstableApi::class)
    private fun initObservers() {
        viewModel.loading.observe(this) { isLoading ->
            binding.loadingRoot.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.loading.changeState(isLoading)
            if (!isLoading) removeSystemUi(window)
        }

        viewModel.messageEvent.observe(this) { messageEvent -> messageEvent.showToast(this) }

        viewModel.errorEvent.observe(this) { errorEvent -> errorEvent.showToast(this) }

        viewModel.showRetry.observe(this) { binding.retryRoot.visibleOrGone(it) }

        viewModel.storyModel.observe(this) { storyModel ->
            binding.title.text = storyModel.persianName
            val picture = storyModel.previewImage
            if (!picture.isNullOrEmpty()) {
                val coverImageUrl = createImageUrlFromHash(picture)
                if (loadedCoverImageUrl != coverImageUrl) {
                    loadedCoverImageUrl = coverImageUrl
                    loadCoverImage(coverImageUrl)
                }
            }
            if (storyModel.imagesGallery.isNullOrEmpty()) {
                storyModel.coverImage?.let { image ->
                    val imageList = listOf(image)
                    val slideList = imageList.map { Slide(createImageUrlFromHash(image)) }
                    addSlides(slideList)
                }
            } else {
                val slides = storyModel.imagesGallery
                val slideList = slides.map { imageHash -> Slide(createImageUrlFromHash(imageHash)) }
                addSlides(slideList)
                checkSliderNewPosition()
            }
            viewModel.sliderPageChanged()
        }

        viewModel.sliderNewPosition.observe(this) { binding.slider.slide(it) }

        viewModel.notLoggedIn.observe(this) {
            if (it)
                showLoginActivity(
                    showToast = true,
                    notLoginText = getString(R.string.error_not_login_open_story),
                    finish = true,
                )
        }

        viewModel.playbackState.observe(this) { newPlaybackState ->
            binding.suggestionsRoot.gone()
            binding.sentence.gone()
            var fadeInTarget: View? = null
            var fadeOutTarget: View? = null

            when (newPlaybackState) {
                StoryPlaybackState.Idle -> {
                    // do nothing
                }

                StoryPlaybackState.Playing -> {
                    fadeInTarget = if (binding.slider.alpha == 1f) null else binding.slider
                    fadeOutTarget = binding.sentence
                    toggleShowingControllingItems(overrideShow = true)
                }

                StoryPlaybackState.Suggestions -> {
                    setDataToSuggestedView()
                    fadeInTarget = binding.suggestionsRoot
                    fadeOutTarget = binding.sentence
                    binding.suggestionsRoot.show()
                    toggleShowingControllingItems(overrideShow = false)
                }

                StoryPlaybackState.Info -> {
                    setSentenceText(viewModel.getStoryInfo(context = applicationContext))
                    binding.sentence.show()
                    fadeInTarget = binding.sentence
                    fadeOutTarget =
                        if (currentPlaybackState != StoryPlaybackState.Sentence) binding.slider
                        else null
                    toggleShowingControllingItems(overrideShow = false)
                }

                StoryPlaybackState.Sentence -> {
                    val text = viewModel.getStorySentence()
                    setSentenceText(text.htmlToString())
                    binding.sentence.show()
                    fadeInTarget = binding.sentence
                    fadeOutTarget =
                        if (currentPlaybackState != StoryPlaybackState.Info) binding.slider
                        else null
                    toggleShowingControllingItems(overrideShow = false)
                    binding.playerView.showController()
                }
            }

            try {
                fadeInTarget?.let {
                    YoYo.with(Techniques.FadeInUp).duration(500).playOn(fadeInTarget)
                }
                fadeOutTarget?.let {
                    YoYo.with(Techniques.FadeOutDown).duration(500).playOn(fadeOutTarget)
                }
            } catch (e: Exception) {}
            removeSystemUi(window)
            currentPlaybackState = newPlaybackState
        }
        viewModel.showRatingDialog.observe(this) { showDialog ->
            if (showDialog) {
                showRatingDialog()
            }
        }
        lifecycleScope.launch {
            viewModel.hlsLinkState.collect {
                if (it.isBlank()) {
                    return@collect
                }
                mediaItemBuilder =
                    MediaItem.Builder().setUri(it).setMimeType(MimeTypes.APPLICATION_M3U8)
                preparePlayer(mediaItemBuilder)
            }
        }
        lifecycleScope.launch {
            viewModel.audioFilePath.collect {
                if (it.isBlank()) {
                    return@collect
                }
                mediaItemBuilder = MediaItem.Builder().setUri(it)
                preparePlayer(mediaItemBuilder)
            }
        }
    }

    private fun loadCoverImage(imageUrl: String) {
        Glide.with(this)
            .load(imageUrl)
            .placeholder(R.drawable.ic_image_placeholder)
            .error(R.drawable.ic_image_placeholder)
            .dontAnimate()
            .into(binding.coverImage)
    }

    private fun addSlides(slideList: List<Slide>) {
        binding.slider.removeAllViews()
        binding.slider.addSlides(slideList)
        YoYo.with(Techniques.ZoomIn).duration(1000).delay(0).playOn(binding.slider)
    }

    private fun setDataToSuggestedView() {
        binding.suggestionsList.adapter?.let {
            (it as SuggestedStoryAdapter).clear()
            it.addAll(viewModel.storySuggestions)
        }
    }

    fun handleBackPressed() {
        if (openExitRedirectIfNeeded()) return
        if (isTaskRoot) {
            startActivity(Intent(this, HomeActivity::class.java))
        }
        finish()
    }

    private fun openExitRedirectIfNeeded(): Boolean {
        if (viewModel.isExitRedirectConsumed) return false
        val redirectUrl =
            intent
                .getStringExtra(EXIT_REDIRECT_URL)
                ?.trim()
                ?.let(URLUtil::guessUrl)
                ?.takeIf(URLUtil::isNetworkUrl)
                ?: return false
        val redirectUri = Uri.parse(redirectUrl)

        viewModel.isExitRedirectConsumed = true
        val (durationSeconds, listenTimeSeconds) =
            MediaPlaybackService.getCurrentStoryPlaybackTimesSeconds()
        val url =
            redirectUri
                .buildUpon()
                .appendQueryParameter(DURATION_QUERY_PARAMETER, durationSeconds.toString())
                .appendQueryParameter(LISTEN_TIME_QUERY_PARAMETER, listenTimeSeconds.toString())
                .build()
                .toString()
        openUrlInBrowser(url)
        return true
    }

    fun removeSystemUi(window: Window) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    private fun showRatingDialog() {
        DialogManager.showRateStoryDialog(
            context = this,
            title = getString(R.string.rating_dialog_text),
            onPositive = { rate -> viewModel.rateStory(rate = rate) },
            onDismiss = { viewModel.ratingDialogDismissed() },
            closeDialogWhenClickOutside = true,
            nightMode = viewModel.isNightMode(),
        )
    }

    companion object {
        private const val NOT_SET = -1L
        private const val STORY_MODEL = "STORY_EXTRA"
        private const val STORY_ID = "STORY_ID_EXTRA"
        private const val EXIT_REDIRECT_URL = "EXIT_REDIRECT_URL_EXTRA"
        private const val DURATION_QUERY_PARAMETER = "duration"
        private const val LISTEN_TIME_QUERY_PARAMETER = "listenTime"

        fun playStory(context: Context?, story: StoryUiModel) {
            context?.let {
                val intent = Intent(context, StoryPlaybackActivity::class.java)
                intent.putExtra(STORY_MODEL, story)
                it.startActivity(intent)
            }
        }

        fun playStory(context: Context?, entityId: Long, exitRedirectUrl: String? = null) {
            context?.let {
                val intent = Intent(context, StoryPlaybackActivity::class.java)

                intent.putExtra(STORY_ID, entityId)
                Log.d("playStory", "playStory: link is $exitRedirectUrl")
                exitRedirectUrl?.let { intent.putExtra(EXIT_REDIRECT_URL, it) }
                it.startActivity(intent)
            }
        }
    }
}

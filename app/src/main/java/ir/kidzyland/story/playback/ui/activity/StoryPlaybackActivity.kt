package ir.kidzyland.story.playback.ui.activity

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.View
import android.view.Window
import android.widget.ImageButton
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.OptIn
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.size
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.common.Player.EVENT_MEDIA_ITEM_TRANSITION
import androidx.media3.common.Player.EVENT_MEDIA_METADATA_CHANGED
import androidx.media3.common.Player.EVENT_TIMELINE_CHANGED
import androidx.media3.common.Player.EVENT_TRACKS_CHANGED
import androidx.media3.common.Player.STATE_ENDED
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.recyclerview.widget.DefaultItemAnimator
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.google.common.util.concurrent.ListenableFuture
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzygame.slider.model.Slide
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityStoryPlaybackBinding
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.playback.ui.service.StoryPlaybackService
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.view.activity.BaseActivity
import ir.kidzyland.story.view.activity.HomeActivity
import ir.kidzyland.story.view.adapter.SuggestedStoryAdapter
import ir.kidzyland.story.view.utils.RtlGridLayoutManager
import ir.kidzyland.story.view.utils.extension.applyBlur
import ir.kidzyland.story.view.utils.extension.changeState
import ir.kidzyland.story.view.utils.extension.createImageUrlFromHash
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.htmlToString
import ir.kidzyland.story.view.utils.extension.loadBitmap
import ir.kidzyland.story.view.utils.extension.loadStoryImage
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.utils.extension.unFade
import ir.kidzyland.story.view.utils.extension.visibleOrGone
import ir.kidzyland.story.view.utils.extension.visibleOrInvisible
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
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
                (getParcelable(STORY_MODEL) as? StoryModel)?.let {
                    viewModel.setStoryModel(it)
                }

            } else if (containsKey(STORY_ID)) {
                getLong(STORY_ID).let {
                    viewModel.storyEntityId = it
                }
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
            applyBlur(
                context = this@StoryPlaybackActivity,
                rootView = binding.root,
                autoUpdate = false
            )
        }
        binding.retryRoot.apply {
            applyBlur(
                context = this@StoryPlaybackActivity,
                rootView = binding.retryRoot,
                autoUpdate = false
            )
        }
        binding.retryRoot.setOnClickListener {
            viewModel.loadStory()
        }
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    handleBackPressed()
                }
            }
        )
        binding.back.setStoryClickListener {
            if (viewModel.playbackState.value == StoryPlaybackState.Info
                || viewModel.playbackState.value == StoryPlaybackState.Sentence
            ) {
                viewModel.changePlaybackState(mode = StoryPlaybackState.Playing)
            } else {
                onBackPressed()
            }
        }
        binding.sentence.movementMethod = ScrollingMovementMethod()
        binding.showSentence.setStoryClickListener {
            if (viewModel.playbackState.value == StoryPlaybackState.Sentence) {
                viewModel.changePlaybackState(mode = StoryPlaybackState.Playing)
            } else {
                viewModel.changePlaybackState(mode = StoryPlaybackState.Sentence)
            }
        }
        binding.showInfo.setStoryClickListener {
            if (viewModel.playbackState.value == StoryPlaybackState.Info) {
                viewModel.changePlaybackState(mode = StoryPlaybackState.Playing)
            } else {
                viewModel.changePlaybackState(mode = StoryPlaybackState.Info)
            }
        }
        binding.slider.setOnPageChanged {
            viewModel.sliderPageChanged()
            toggleShowingControllingItems(forceVisibility = false)
        }
        binding.slider.setItemClickListener { _, _, _, _ ->
            toggleShowingControllingItems()
        }
        binding.slider.setOnViewPagerClicked {
            toggleShowingControllingItems()
        }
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

    private fun retrieveEntityIdFromControllerIfAvailable() {
        if (viewModel.isStoryIdNotSet() && controller != null) {
            getStoryId(controller?.currentMediaItem)?.let {
                if (viewModel.storyEntityId != it) {
                    viewModel.storyEntityId = it
                }
            }
        }
    }

    private fun initSuggestionsView() = with(binding) {
        closeSuggestion.setOnClickListener {
            finish()
        }
        repeatBackground.setOnClickListener {
            viewModel.changePlaybackState(mode = StoryPlaybackState.Playing)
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
            SuggestedStoryAdapter(arrayListOf(), onClick = { story ->
                viewModel.changePlaybackState(mode = StoryPlaybackState.Playing)
                viewModel.setStoryModel(story)
            })
    }

    @OptIn(UnstableApi::class)
    private fun toggleShowingControllingItems(forceVisibility: Boolean? = null) {
        val showControllers = forceVisibility ?: !isShowingControllers
        resizeSlider(showControllers.not())
        isShowingControllers = showControllers
        binding.title.visibleOrInvisible(showControllers)
        binding.back.visibleOrInvisible(showControllers)
        binding.showSentence.visibleOrInvisible(showControllers && viewModel.hasStorySentence())
        binding.showInfo.visibleOrInvisible(showControllers && viewModel.hasStoryInfo())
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
        sliderPositionCheckJob = lifecycleScope.launch {
            while (true) {
                if (binding.playerView.player?.isPlaying == true) {
                    viewModel.checkSliderNewPosition(
                        currentSliderPosition = binding.slider.getCurrentPosition(),
                        mediaDuration = binding.playerView.player?.duration ?: 0,
                        currentPlayerPosition = binding.playerView.player?.currentPosition ?: 0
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
        controllerShowingJob = lifecycleScope.launch {
            delay(10.seconds)
            toggleShowingControllingItems(forceVisibility = false)
        }
    }

    private suspend fun initializeController() {
        controllerFuture = MediaController.Builder(
            this,
            SessionToken(this, ComponentName(this, StoryPlaybackService::class.java))
        ).buildAsync()
        controller = controllerFuture.await()
    }

    @OptIn(UnstableApi::class)
    private fun setupPlayer() {
        binding.playerView.player = controller
        binding.playerView.controllerAutoShow = false
        binding.playerView.controllerHideOnTouch = false
        binding.playerView.controllerShowTimeoutMs = 0
        binding.playerView.showController()
        binding.playerView.videoSurfaceView?.apply {
            visibility = View.GONE
        }
        binding.playerView.player.apply {
            val fastForwardButton = findViewById<ImageButton>(R.id.exo_ffwd_custom)
            val rewindButton = findViewById<ImageButton>(R.id.exo_rew_custom)
            fastForwardButton.setOnClickListener {
                val newPosition =
                    (this?.currentPosition?.plus(10_000))?.coerceAtMost(duration)
                newPosition?.let {
                    this.seekTo(newPosition)
                }
            }

            rewindButton.setOnClickListener {
                val newPosition =
                    (this?.currentPosition?.minus(10_000))?.coerceAtMost(duration)
                newPosition?.let {
                    this.seekTo(newPosition)
                }
            }
        }
    }

    private fun getStoryId(currentMediaItem: MediaItem?): Long? {
        return currentMediaItem?.mediaMetadata?.extras?.let {
            if (it.containsKey(STORY_ID)) {
                it.getLong(STORY_ID)
            } else {
                null
            }
        }
    }

    @OptIn(UnstableApi::class)
    private fun preparePlayer(mediaItemBuilder: MediaItem.Builder?) {
        if (mediaItemBuilder == null)
            return
        val isSameItem = controller?.currentMediaItem?.mediaId == viewModel.storyEntityId.toString()
        if (controller?.isPlaying == true && isSameItem) {
            return
        }
        val mediaItem = createMediaItem(
            mediaItemBuilder = mediaItemBuilder,
            story = viewModel.storyModel.value,
        )
        controller?.setMediaItem(mediaItem)
        controller?.playWhenReady = false
        controller?.prepare()
        if (viewModel.playbackState.value != StoryPlaybackState.Suggestions) {
            viewModel.changePlaybackState(StoryPlaybackState.Playing)
            controller?.play()
        }
    }

    private fun createMediaItem(
        mediaItemBuilder: MediaItem.Builder,
        story: StoryModel?,
    ): MediaItem {
        val metadata = createMediaMetadata(story)
        val mediaItem = mediaItemBuilder.setMediaId(story?.entityId.toString())
            .setMediaMetadata(metadata)
            .build()
        return mediaItem
    }

    private fun createMediaMetadata(story: StoryModel?): MediaMetadata =
        MediaMetadata.Builder().apply {
            setTitle(story?.persianName)
            setArtist(story?.author)
            setAlbumTitle(story?.collectionPersianName)
            setDescription(story?.aboutStory)
            setExtras(Bundle().apply { putLong(STORY_ID, story?.entityId ?: 0L) })
            story?.previewImage?.let { image ->
                runBlocking {
                    val artworkUri = createArtworkUri(
                        storyEntityId = story.entityId,
                        bitmapProvider = {
                            loadBitmap(
                                context = applicationContext,
                                hash = image
                            )
                        }
                    )
                    setArtworkUri(artworkUri)
                }
            }
        }.build()

    private suspend fun createArtworkUri(
        storyEntityId: Long,
        bitmapProvider: suspend () -> Bitmap
    ): Uri? {
        val file = File(cacheDir, "artwork_${storyEntityId}.jpg")

        if (file.exists().not()) {
            file.outputStream().use {
                bitmapProvider().compress(Bitmap.CompressFormat.JPEG, 90, it)
            }
        }

        val artworkUri =
            FileProvider.getUriForFile(this, "${this.packageName}.fileprovider", file)
        return artworkUri
    }

    private fun addControllerListener() {
        controller?.addListener(
            object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    /**
                     * Playback state. One of {@link #STATE_IDLE}, {@link #STATE_BUFFERING}, {@link #STATE_READY} or
                     * {@link #STATE_ENDED}.
                     */
                    Log.d(
                        TAG,
                        "onPlaybackStateChanged() called with: playbackState = $playbackState"
                    )
                    if (playbackState == STATE_ENDED) {
                        viewModel.showSuggestionsIfAvailable()
                    }
                    super.onPlaybackStateChanged(playbackState)
                }

                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    Log.d(TAG, "onIsPlayingChanged() called with: isPlaying = $isPlaying")
                    super.onIsPlayingChanged(isPlaying)
                }

                override fun onEvents(player: Player, events: Player.Events) {
                    if (events.contains(EVENT_TRACKS_CHANGED)) {
                        Log.d(TAG, "onEvents: EVENT_TRACKS_CHANGED")
                    }
                    if (events.contains(EVENT_TIMELINE_CHANGED)) {
                        Log.d(TAG, "onEvents: EVENT_TIMELINE_CHANGED")
                    }
                    if (events.contains(EVENT_MEDIA_METADATA_CHANGED)) {
                        Log.d(TAG, "onEvents: EVENT_MEDIA_METADATA_CHANGED")
                    }
                    if (events.contains(EVENT_MEDIA_ITEM_TRANSITION)) {
                        Log.d(TAG, "onEvents: EVENT_MEDIA_ITEM_TRANSITION")
                    }
                }
            }
        )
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

        viewModel.messageEvent.observe(this) { messageEvent ->
            messageEvent.showToast(this)
        }

        viewModel.errorEvent.observe(this) { errorEvent ->
            errorEvent.showToast(this)
        }

        viewModel.showRetry.observe(this) {
            binding.retryRoot.visibleOrGone(it)
        }

        viewModel.storyModel.observe(this) { storyModel ->
            binding.title.text = storyModel.persianName
            val picture = storyModel.previewImage
            if (!picture.isNullOrEmpty()) {
                binding.coverImage.loadStoryImage(createImageUrlFromHash(picture))
            }
            if (storyModel.imagesGallery.isNullOrEmpty()) {
                storyModel.coverImage?.let { image ->
                    val imageList = listOf(image)
                    binding.slider.removeAllViews()
                    binding.slider.addSlides(
                        imageList.map {
                            Slide(createImageUrlFromHash(image))
                        }
                    )
                    YoYo.with(Techniques.ZoomIn).duration(1000).delay(0)
                        .playOn(binding.slider)
                    binding.slider.unFade()
                }
            } else {
                val slides = storyModel.imagesGallery
                binding.slider.removeAllViews()
                binding.slider.addSlides(
                    slides.map { imageHash ->
                        Slide(createImageUrlFromHash(imageHash))
                    }
                )
                YoYo.with(Techniques.ZoomIn).duration(1000).delay(0)
                    .playOn(binding.slider)
                binding.slider.unFade()

                checkSliderNewPosition()
            }
            viewModel.sliderPageChanged()
        }

        viewModel.sliderNewPosition.observe(this) {
            binding.slider.slide(it)
        }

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
            toggleShowingControllingItems(forceVisibility = false)
            var fadeInTarget: View? = null
            var fadeOutTarget: View? = null


            when (newPlaybackState) {
                StoryPlaybackState.Idle -> {
                    // do nothing
                }

                StoryPlaybackState.Playing -> {
                    fadeInTarget = binding.slider
                    fadeOutTarget = binding.sentence
                    toggleShowingControllingItems(forceVisibility = true)
                }

                StoryPlaybackState.Suggestions -> {
                    setDataToSuggestedView()
                    fadeInTarget = binding.suggestionsRoot
                    fadeOutTarget = binding.sentence
                    binding.suggestionsRoot.show()
                }

                StoryPlaybackState.Info -> {
                    binding.sentence.text = viewModel.getStoryInfo(context = applicationContext)
                    binding.sentence.show()
                    fadeInTarget = binding.sentence
                    fadeOutTarget =
                        if (currentPlaybackState != StoryPlaybackState.Sentence) binding.slider else null
                }

                StoryPlaybackState.Sentence -> {
                    val text = viewModel.getStorySentence()
                    binding.sentence.text = text.htmlToString()
                    binding.sentence.show()
                    fadeInTarget = binding.sentence
                    fadeOutTarget =
                        if (currentPlaybackState != StoryPlaybackState.Info) binding.slider else null
                }
            }


            try {
                fadeInTarget?.let {
                    YoYo.with(Techniques.FadeInUp).duration(500)
                        .playOn(fadeInTarget)
                }
                fadeOutTarget?.let {
                    YoYo.with(Techniques.FadeOutDown).duration(500)
                        .playOn(fadeOutTarget)
                }
            } catch (e: Exception) {
            }
            removeSystemUi(window)
            currentPlaybackState = newPlaybackState
        }
        lifecycleScope.launch {
            viewModel.hlsLinkState.collect {
                if (it.isBlank()) {
                    return@collect
                }
                mediaItemBuilder = MediaItem.Builder()
                    .setUri(it)
                    .setMimeType(MimeTypes.APPLICATION_M3U8)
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


    private fun setDataToSuggestedView() {
        binding.suggestionsList.adapter?.let {
            (it as SuggestedStoryAdapter).clear()
            it.addAll(viewModel.storySuggestions)
        }
    }


    fun handleBackPressed() {
        if (isTaskRoot) {
            startActivity(Intent(this, HomeActivity::class.java))
        }
        finish()
    }

    fun removeSystemUi(window: Window) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    companion object {
        const val TAG = "StoryPlaybackActivity"
        private const val STORY_MODEL = "STORY_EXTRA"
        private const val STORY_ID = "STORY_ID_EXTRA"

        fun playStory(context: Context?, story: StoryModel) {
            context?.let {
                val intent = Intent(context, StoryPlaybackActivity::class.java)
                intent.putExtra(STORY_MODEL, story)
                it.startActivity(intent)
            }
        }

        fun playStory(context: Context?, entityId: Long) {
            context?.let {
                val intent = Intent(context, StoryPlaybackActivity::class.java)

                intent.putExtra(STORY_ID, entityId)
                it.startActivity(intent)
            }
        }
    }
}

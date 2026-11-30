@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package ir.kidzyland.story.feature.player

import androidx.annotation.OptIn
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.story.DownloadEntry.Status
import ir.kidzyland.domain.models.story.HLSItem
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.domain.usecases.auth.IsUserLoggedInUseCase
import ir.kidzyland.domain.usecases.favorite.SetFavoriteUseCase
import ir.kidzyland.domain.usecases.story.GetHLSUrlUsecase
import ir.kidzyland.domain.usecases.story.GetStoryUsecase
import ir.kidzyland.domain.usecases.story.GetSuggestedStoriesUsecase
import ir.kidzyland.domain.usecases.story.RateStoryUsecase
import ir.kidzyland.story.R
import ir.kidzyland.story.di.ApplicationScope
import ir.kidzyland.story.feature.crashrecovery.CrashReportContext
import ir.kidzyland.story.feature.player.model.toDetailsPresentation
import ir.kidzyland.story.feature.player.model.toSlides
import ir.kidzyland.story.playback.StoryPlaybackController
import ir.kidzyland.story.util.compose.toUiText
import ir.kidzyland.story.util.downloader.DownloadController
import ir.kidzyland.story.util.downloader.DownloadMetadata
import ir.kidzyland.story.util.downloader.resolveDownloadThumbnail
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel(assistedFactory = PlayerViewModel.Factory::class)
class PlayerViewModel
@AssistedInject
constructor(
    @Assisted private val storyId: Long,
    @Assisted startPositionMs: Long?,
    private val getSuggestedStoriesUseCase: GetSuggestedStoriesUsecase,
    private val getStoryUseCase: GetStoryUsecase,
    private val getHLSUrlUseCase: GetHLSUrlUsecase,
    private val isUserLoggedInUseCase: IsUserLoggedInUseCase,
    private val setFavoriteUseCase: SetFavoriteUseCase,
    private val rateStoryUseCase: RateStoryUsecase,
    private val playbackController: StoryPlaybackController,
    private val downloads: DownloadController,
    @ApplicationScope private val applicationScope: CoroutineScope,
) :
    MviViewModel<PlayerContract.State, PlayerContract.Action, PlayerContract.Effect>(
        initialUiState = PlayerContract.State()
    ) {
    private val playbackErrorChannel = Channel<UiText>(Channel.BUFFERED)
    val playbackErrors = playbackErrorChannel.receiveAsFlow()

    private var story: Story? = null
    private var hasRemoteStory = false
    private var playJob: Job? = null
    private var registerJob: Deferred<Result<HLSItem>>? = null
    private var favoriteJob: Job? = null
    private var confirmedFavorite = false
    private var hlsUrl: String? = null
    private var resumePositionMs = startPositionMs?.takeIf { it >= 0L }
    private val ratingPostId: Int?
        get() = story?.postId?.takeIf { it in 1..Int.MAX_VALUE.toLong() }?.toInt()

    private var ratingPromptHandled = false

    init {
        viewModelScope.launch {
            playbackController.events
                .filter { it.storyId == null || it.storyId == storyId }
                .collect(::onPlaybackEvent)
        }
        viewModelScope.launch {
            playbackController.state.collect(::updatePlaybackState)
        }
        viewModelScope.launch {
            downloads.downloads.collect { result ->
                val status = result?.getOrNull()?.firstOrNull { it.entityId == storyId }?.status
                updateUiState { copy(downloadStatus = status) }
            }
        }
        loadStory()
        loadSuggestedStories()
    }

    override fun onAction(action: PlayerContract.Action) {
        when (action) {
            PlayerContract.Action.ScreenPaused -> {
                clearAudioTitle()
                playJob?.cancel()
            }
            PlayerContract.Action.RetryClicked -> if (!uiState.value.isGalleryLoading) loadStory()

            PlayerContract.Action.SuggestedStoriesRetryClicked ->
                if (!uiState.value.isSuggestedStoriesLoading) loadSuggestedStories()

            is PlayerContract.Action.StoryClicked ->
                if (action.storyId != storyId) {
                    playJob?.cancel()
                    updateUiState { copy(showRatingDialog = false) }
                    emitSideEffect(PlayerContract.Effect.NavigateToStory(action.storyId))
                }

            PlayerContract.Action.BackClicked -> {
                clearAudioTitle()
                playJob?.cancel()
                updateUiState { copy(showRatingDialog = false) }
                emitSideEffect(PlayerContract.Effect.NavigateBack)
            }

            PlayerContract.Action.PlayClicked -> {
                clearAudioTitle()
                play()
            }
            PlayerContract.Action.DownloadClicked -> handleDownloadClick()
            PlayerContract.Action.DownloadConfirmed -> startDownload()
            PlayerContract.Action.DownloadDismissed ->
                updateUiState { copy(showDownloadConfirmation = false) }
            is PlayerContract.Action.SeekChanged ->
                playbackController.seekTo(storyId, action.positionMs)
            is PlayerContract.Action.SeekByClicked ->
                playbackController.seekBy(storyId, action.offsetMs)

            PlayerContract.Action.FavoriteClicked -> toggleFavorite()
            PlayerContract.Action.LoginClicked -> {
                updateUiState { copy(showLoginRequiredDialog = false) }
                playJob?.cancel()
                emitSideEffect(PlayerContract.Effect.NavigateToLogin)
            }

            PlayerContract.Action.LoginDialogDismissed ->
                updateUiState { copy(showLoginRequiredDialog = false) }

            PlayerContract.Action.ShareClicked ->
                uiState.value.details?.let { details ->
                    emitSideEffect(
                        PlayerContract.Effect.ShareStory(
                            storyId,
                            UiText.StringResource(R.string.story_share_description, details.title),
                        )
                    )
                }

            PlayerContract.Action.DescriptionToggleClicked ->
                updateUiState { copy(isDescriptionExpanded = !isDescriptionExpanded) }

            PlayerContract.Action.RatingDialogDismissed ->
                updateUiState { copy(showRatingDialog = false) }
            is PlayerContract.Action.RatingSubmitted -> submitRating(action.rating)
        }
    }

    private suspend fun onPlaybackEvent(event: StoryPlaybackController.Event) {
        when (event) {
            is StoryPlaybackController.Event.Completed -> {
                if (
                    !ratingPromptHandled &&
                        story?.isRated == false &&
                        ratingPostId != null &&
                        isUserLoggedInUseCase()
                ) {
                    ratingPromptHandled = true
                    updateUiState { copy(showRatingDialog = true) }
                }
            }
            is StoryPlaybackController.Event.Failed -> {
                updateUiState {
                    copy(playWhenReady = false, isBuffering = false, showRatingDialog = false)
                }
                playbackErrorChannel.send(Error.Unknown.toUiText())
            }
        }
    }

    private fun updatePlaybackState(playback: StoryPlaybackController.State) {
        val current = playback.storyId == storyId
        updateUiState {
            if (!playback.connected) {
                copy(
                    isControllerConnected = false,
                    playWhenReady = false,
                    isBuffering = false,
                    canSeek = false,
                )
            } else {
                val duration = if (current) playback.durationMs else 0L
                val playing = current && playback.playWhenReady
                copy(
                    isControllerConnected = true,
                    positionMs = if (current) playback.positionMs else 0L,
                    durationMs = duration,
                    gallerySnapToPage = current && playback.snapToPage,
                    playWhenReady = playing,
                    isBuffering = current && playback.isBuffering,
                    canSeek = current && playback.canSeek,
                    showRatingDialog = showRatingDialog && !playing && duration > 0L,
                )
            }
        }
    }

    private fun loadStory() {
        playbackController.connectIfNeeded()
        updateUiState { copy(isGalleryLoading = true, galleryErrorMessage = null) }
        viewModelScope.launch {
            val offline = downloads.completedRequest(storyId)
            if (offline != null && story == null) {
                val metadata = DownloadMetadata.fromRequestData(offline.data)
                showStory(
                    Story(
                        id = storyId,
                        entityId = storyId,
                        persianName = metadata?.title ?: "",
                        previewImage = metadata?.thumbnail.resolveDownloadThumbnail(),
                        episode = metadata?.episode,
                        rate = metadata?.rate ?: 0f,
                        rateCount = metadata?.rateCount ?: 0,
                    )
                )
            } else if (offline == null && isUserLoggedInUseCase()) {
                registerHls()
            }
            val result =
                try {
                    getStoryUseCase(storyId)
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Exception) {
                    Result.Error(Error.Unknown)
                }
            when (result) {
                is Result.Success -> {
                    val titleHash = result.data.audioTitle
                        ?.takeIf { it.isNotBlank() && !hasRemoteStory && canPlayTitle() }
                    hasRemoteStory = true
                    confirmedFavorite = result.data.isFaved
                    showStory(result.data, titleHash)
                }
                is Result.Error ->
                    updateUiState {
                        copy(
                            isGalleryLoading = false,
                            galleryErrorMessage = result.error.toUiText().takeIf { story == null },
                        )
                    }
            }
        }
    }

    internal fun canPlayTitle(): Boolean = !playbackController.state.value.playWhenReady

    internal fun clearAudioTitle() = updateUiState { copy(audioTitle = null) }

    private fun showStory(value: Story, titleHash: String? = null) {
        story = value
        updateUiState {
            copy(
                slides = value.toSlides(),
                details = value.toDetailsPresentation(),
                audioTitle = titleHash,
                isGalleryLoading = false,
                galleryErrorMessage = null,
            )
        }
    }

    private fun play() {
        CrashReportContext.recordAction("player_play_clicked")
        if (playJob?.isActive == true) return
        playJob = viewModelScope.launch {
            val selectedStory = story ?: return@launch
            if (!playbackController.awaitConnection()) return@launch
            val download = downloads.completedRequest(storyId)
            var url = hlsUrl
            if (download == null && !playbackController.isCurrentStory(storyId) && url == null) {
                if (!isUserLoggedInUseCase()) {
                    updateUiState { copy(showLoginRequiredDialog = true) }
                    return@launch
                }
                val result = registerHls().await()
                url = (result as? Result.Success)?.data?.m3U8Link
                if (url == null) {
                    handleActionError((result as? Result.Error)?.error ?: Error.Unknown)
                    return@launch
                }
            }
            val start = resumePositionMs?.takeIf { !uiState.value.playWhenReady && isUserLoggedInUseCase() }
            if (start == null) {
                playbackController.togglePlayback(selectedStory, url, download)
            } else if (playbackController.play(selectedStory, url, download, start)) {
                resumePositionMs = null
            }
        }
    }

    private fun handleDownloadClick() {
        if (uiState.value.isDownloadStarting) return
        when (uiState.value.downloadStatus) {
            Status.Queued,
            Status.Downloading ->
                emitSideEffect(
                    PlayerContract.Effect.ShowDownloadInfo(
                        UiText.StringResource(R.string.downloads_in_progress)
                    )
                )
            Status.Completed,
            Status.Paused,
            Status.Failed -> emitSideEffect(PlayerContract.Effect.NavigateToDownloads)
            null ->
                when {
                    !isUserLoggedInUseCase() ->
                        updateUiState { copy(showLoginRequiredDialog = true) }
                    hasRemoteStory -> updateUiState { copy(showDownloadConfirmation = true) }
                    else ->
                        emitSideEffect(
                            PlayerContract.Effect.ShowMessage(Error.Unknown.toUiText())
                        )
                }
        }
    }

    private fun startDownload() {
        CrashReportContext.recordAction("download_confirmed")
        val selectedStory = story ?: return
        if (!uiState.value.showDownloadConfirmation || uiState.value.isDownloadStarting) return
        updateUiState { copy(showDownloadConfirmation = false, isDownloadStarting = true) }
        viewModelScope.launch {
            try {
                when (val result = downloads.startDownload(selectedStory)) {
                    is Result.Success -> emitSideEffect(PlayerContract.Effect.NavigateToDownloads)
                    is Result.Error -> handleActionError(result.error)
                }
            } finally {
                updateUiState { copy(isDownloadStarting = false) }
            }
        }
    }

    private fun registerHls(): Deferred<Result<HLSItem>> {
        registerJob?.takeIf { it.isActive }?.let { return it }
        updateUiState { copy(isRegistering = true) }
        return viewModelScope.async {
            try {
                getHLSUrlUseCase(storyId).also { result ->
                    hlsUrl = (result as? Result.Success)?.data?.m3U8Link
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                hlsUrl = null
                Result.Error(Error.Unknown)
            } finally {
                updateUiState { copy(isRegistering = false) }
            }
        }.also { registerJob = it }
    }

    private fun toggleFavorite() {
        val details = uiState.value.details ?: return
        if (!hasRemoteStory) return
        if (!isUserLoggedInUseCase()) {
            updateUiState { copy(showLoginRequiredDialog = true) }
            return
        }
        val isFavorite = !details.isFavorite
        favoriteJob?.cancel()
        updateUiState { copy(details = this.details?.copy(isFavorite = isFavorite)) }
        favoriteJob = applicationScope.launch {
            val result =
                try {
                    setFavoriteUseCase(details.favoritePostId, isFavorite)
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Exception) {
                    Result.Error(Error.Unknown)
                }
            withContext(Dispatchers.Main.immediate) {
                when (result) {
                    is Result.Success -> confirmedFavorite = isFavorite

                    is Result.Error -> {
                        updateUiState {
                            copy(details = this.details?.copy(isFavorite = confirmedFavorite))
                        }
                        handleActionError(result.error)
                    }
                }
            }
        }
    }

    private fun handleActionError(error: Error) {
        if (error == Error.NotLoggedIn) {
            updateUiState { copy(showLoginRequiredDialog = true) }
        } else {
            emitSideEffect(PlayerContract.Effect.ShowMessage(error.toUiText()))
        }
    }

    private fun submitRating(rating: Int) {
        val postId = ratingPostId ?: return
        if (!uiState.value.showRatingDialog || rating !in 1..5) return
        updateUiState { copy(showRatingDialog = false) }
        emitSideEffect(
            PlayerContract.Effect.ShowMessage(
                UiText.StringResource(R.string.player_rating_submitted),
                isError = false,
            )
        )
        viewModelScope.launch {
            try {
                val result = rateStoryUseCase(postId, rating)
                if (result is Result.Success && result.data) story = story?.copy(isRated = true)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {}
        }
    }

    private fun loadSuggestedStories() {
        updateUiState { copy(isSuggestedStoriesLoading = true, errorMessage = null) }
        viewModelScope.launch {
            when (val result = getSuggestedStoriesUseCase(storyId)) {
                is Result.Success ->
                    updateUiState {
                        copy(
                            suggestedStories = result.data.take(MAX_SUGGESTED_STORIES),
                            isSuggestedStoriesLoading = false,
                        )
                    }

                is Result.Error ->
                    updateUiState {
                        copy(
                            suggestedStories = emptyList(),
                            isSuggestedStoriesLoading = false,
                            errorMessage = result.error.toUiText(),
                        )
                    }
            }
        }
    }

    private companion object {
        const val MAX_SUGGESTED_STORIES = 5
    }

    @AssistedFactory
    interface Factory {
        fun create(storyId: Long, startPositionMs: Long?): PlayerViewModel
    }
}

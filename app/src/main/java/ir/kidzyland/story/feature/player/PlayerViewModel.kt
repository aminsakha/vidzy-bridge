package ir.kidzyland.story.feature.player

import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.domain.usecases.auth.IsUserLoggedInUseCase
import ir.kidzyland.domain.usecases.favorite.FavoritePostUseCase
import ir.kidzyland.domain.usecases.favorite.UnFavoritePostUseCase
import ir.kidzyland.domain.usecases.story.GetHLSUrlUsecase
import ir.kidzyland.domain.usecases.story.GetStoryUsecase
import ir.kidzyland.domain.usecases.story.GetSuggestedStoriesUsecase
import ir.kidzyland.domain.usecases.story.RateStoryUsecase
import ir.kidzyland.story.R
import ir.kidzyland.story.di.ApplicationScope
import ir.kidzyland.story.feature.player.model.toDetailsPresentation
import ir.kidzyland.story.feature.player.model.toSlides
import ir.kidzyland.story.mapper.toUiText
import ir.kidzyland.story.playback.StoryPlaybackController
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URI

@HiltViewModel(assistedFactory = PlayerViewModel.Factory::class)
class PlayerViewModel
@AssistedInject
constructor(
    @Assisted private val storyId: Long,
    private val getSuggestedStoriesUseCase: GetSuggestedStoriesUsecase,
    private val getStoryUseCase: GetStoryUsecase,
    private val getHLSUrlUseCase: GetHLSUrlUsecase,
    private val isUserLoggedInUseCase: IsUserLoggedInUseCase,
    private val favoritePostUseCase: FavoritePostUseCase,
    private val unFavoritePostUseCase: UnFavoritePostUseCase,
    private val rateStoryUseCase: RateStoryUsecase,
    val playbackController: StoryPlaybackController,
    @ApplicationScope private val applicationScope: CoroutineScope,
) : MviViewModel<PlayerContract.State, PlayerContract.Action, PlayerContract.Effect>(
    initialUiState = PlayerContract.State(),
) {
    val playbackEvents = playbackController.events
        .filter { it.storyId == null || it.storyId == storyId }
        .onCompletion { playAfterRegistration = false }

    private var story: Story? = null
    private var registerJob: Job? = null
    private var favoriteJob: Job? = null
    private var confirmedFavorite = false
    private var playAfterRegistration = false
    private var hlsUrl: String? = null
    private var ratingPostId: Int? = null
    private var isStoryRated = false
    private var ratingPromptHandled = false

    init {
        viewModelScope.launch {
            playbackController.state.collect(::updatePlaybackState)
        }
        loadStory()
        loadSuggestedStories()
        if (isUserLoggedInUseCase()) registerHls()
    }

    override fun onAction(action: PlayerContract.Action) {
        when (action) {
            PlayerContract.Action.RetryClicked ->
                if (!uiState.value.isGalleryLoading) loadStory()

            PlayerContract.Action.SuggestedStoriesRetryClicked ->
                if (!uiState.value.isSuggestedStoriesLoading) loadSuggestedStories()

            is PlayerContract.Action.StoryClicked -> if (action.storyId != storyId) {
                playAfterRegistration = false
                updateUiState { copy(showRatingDialog = false) }
                emitSideEffect(PlayerContract.Effect.NavigateToStory(action.storyId))
            }

            PlayerContract.Action.BackClicked -> {
                playAfterRegistration = false
                updateUiState { copy(showRatingDialog = false) }
                emitSideEffect(PlayerContract.Effect.NavigateBack)
            }

            PlayerContract.Action.PlayClicked -> play()
            is PlayerContract.Action.SeekChanged -> playbackController.seekTo(storyId, action.positionMs)
            is PlayerContract.Action.SeekByClicked -> playbackController.seekBy(storyId, action.offsetMs)

            PlayerContract.Action.FavoriteClicked -> toggleFavorite()
            PlayerContract.Action.LoginClicked -> {
                updateUiState { copy(showLoginRequiredDialog = false) }
                playAfterRegistration = false
                emitSideEffect(PlayerContract.Effect.NavigateToLogin)
            }

            PlayerContract.Action.LoginDialogDismissed -> updateUiState {
                copy(showLoginRequiredDialog = false)
            }

            PlayerContract.Action.ShareClicked -> uiState.value.details?.let { details ->
                emitSideEffect(
                    PlayerContract.Effect.ShareStory(
                        storyId,
                        UiText.StringResource(R.string.story_share_description, details.title),
                    )
                )
            }

            PlayerContract.Action.DescriptionToggleClicked -> updateUiState {
                copy(isDescriptionExpanded = !isDescriptionExpanded)
            }

            PlayerContract.Action.RatingDialogDismissed -> updateUiState { copy(showRatingDialog = false) }
            is PlayerContract.Action.RatingSubmitted -> submitRating(action.rating)
        }
    }

    fun onPlaybackEvent(event: StoryPlaybackController.Event) {
        when (event) {
            is StoryPlaybackController.Event.Completed -> {
                if (!ratingPromptHandled && !isStoryRated && ratingPostId != null && isUserLoggedInUseCase()) {
                    ratingPromptHandled = true
                    updateUiState { copy(showRatingDialog = true) }
                }
            }
            is StoryPlaybackController.Event.Failed -> {
                updateUiState { copy(playWhenReady = false, isBuffering = false, showRatingDialog = false) }
                emitSideEffect(PlayerContract.Effect.ShowMessage(Error.Unknown.toUiText()))
            }
        }
    }

    private fun updatePlaybackState(playback: StoryPlaybackController.State) {
        val current = playback.storyId == storyId
        updateUiState {
            if (!playback.connected) {
                copy(isControllerConnected = false, playWhenReady = false, isBuffering = false, canSeek = false)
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
        updateUiState { copy(isGalleryLoading = true, galleryErrorMessage = null) }
        viewModelScope.launch {
            when (val result = getStoryUseCase(storyId)) {
                is Result.Success -> {
                    story = result.data
                    val slides = result.data.toSlides()
                    confirmedFavorite = result.data.isFaved
                    ratingPostId = result.data.postId?.takeIf { it in 1..Int.MAX_VALUE.toLong() }?.toInt()
                    isStoryRated = result.data.isRated
                    updateUiState {
                        copy(
                            slides = slides,
                            details = result.data.toDetailsPresentation(),
                            isGalleryLoading = false,
                            galleryErrorMessage = null,
                        )
                    }
                }

                is Result.Error -> updateUiState {
                    copy(isGalleryLoading = false, galleryErrorMessage = result.error.toUiText())
                }
            }
        }
    }

    private fun play() {
        val url = hlsUrl
        if (!playbackController.isCurrentStory(storyId) && url == null) {
            registerHls(playOnSuccess = true)
        } else {
            story?.let { playbackController.togglePlayback(it, url) }
        }
    }

    private fun startPlayback(url: String?) {
        story?.let { playbackController.play(it, url) }
    }

    private fun registerHls(playOnSuccess: Boolean = false) {
        if (!isUserLoggedInUseCase()) {
            if (playOnSuccess) updateUiState { copy(showLoginRequiredDialog = true) }
            return
        }
        playAfterRegistration = playAfterRegistration || playOnSuccess
        if (registerJob?.isActive == true) return
        updateUiState { copy(isRegistering = true) }
        registerJob = viewModelScope.launch {
            val result = try {
                getHLSUrlUseCase(storyId)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                Result.Error(Error.Unknown)
            }
            val url = (result as? Result.Success)?.data?.m3U8Link?.takeIf { value ->
                runCatching {
                    URI(value).let {
                        (it.scheme.equals("https", ignoreCase = true) || it.scheme.equals(
                            "http",
                            ignoreCase = true
                        )) &&
                                !it.host.isNullOrBlank()
                    }
                }
                    .getOrDefault(false)
            }
            hlsUrl = url
            updateUiState { copy(isRegistering = false) }
            val shouldPlay = playAfterRegistration
            playAfterRegistration = false
            if (url != null) {
                if (shouldPlay) startPlayback(url)
            } else if (shouldPlay) {
                val error = (result as? Result.Error)?.error ?: Error.Unknown
                if (error == Error.NotLoggedIn) {
                    updateUiState { copy(showLoginRequiredDialog = true) }
                } else {
                    emitSideEffect(PlayerContract.Effect.ShowMessage(error.toUiText()))
                }
            }
        }
    }

    private fun toggleFavorite() {
        val details = uiState.value.details ?: return
        if (!isUserLoggedInUseCase()) {
            updateUiState { copy(showLoginRequiredDialog = true) }
            return
        }
        val isFavorite = !details.isFavorite
        favoriteJob?.cancel()
        updateUiState { copy(details = this.details?.copy(isFavorite = isFavorite)) }
        favoriteJob = applicationScope.launch {
            val result = try {
                if (isFavorite) favoritePostUseCase(details.favoritePostId)
                else unFavoritePostUseCase(details.favoritePostId)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                Result.Error(Error.Unknown)
            }
            withContext(Dispatchers.Main.immediate) {
                when (result) {
                    is Result.Success -> confirmedFavorite = isFavorite

                    is Result.Error -> {
                        updateUiState { copy(details = this.details?.copy(isFavorite = confirmedFavorite)) }
                        if (result.error == Error.NotLoggedIn) {
                            updateUiState { copy(showLoginRequiredDialog = true) }
                        } else {
                            emitSideEffect(PlayerContract.Effect.ShowMessage(result.error.toUiText()))
                        }
                    }
                }
            }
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
            ),
        )
        viewModelScope.launch {
            try {
                val result = rateStoryUseCase(postId, rating)
                if (result is Result.Success && result.data) isStoryRated = true
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
            }
        }
    }

    private fun loadSuggestedStories() {
        updateUiState {
            copy(
                isSuggestedStoriesLoading = true,
                errorMessage = null,
            )
        }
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
        fun create(storyId: Long): PlayerViewModel
    }
}

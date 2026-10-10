package ir.kidzyland.story.feature.player

import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.story.GetStoryUsecase
import ir.kidzyland.domain.usecases.story.GetSuggestedStoriesUsecase
import ir.kidzyland.story.feature.player.model.toPresentation
import ir.kidzyland.story.feature.player.model.toSlides
import ir.kidzyland.story.mapper.toUiText
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = PlayerViewModel.Factory::class)
class PlayerViewModel
@AssistedInject
constructor(
    @Assisted private val storyId: Long,
    private val getSuggestedStoriesUsecase: GetSuggestedStoriesUsecase,
    private val getStoryUsecase: GetStoryUsecase,
) : MviViewModel<PlayerContract.State, PlayerContract.Action, PlayerContract.Effect>(
        initialUiState = PlayerContract.State(),
    ) {
    init {
        loadStory()
        loadSuggestedStories()
    }

    override fun onAction(action: PlayerContract.Action) {
        when (action) {
            PlayerContract.Action.RetryClicked ->
                if (!uiState.value.isGalleryLoading) loadStory()
            PlayerContract.Action.SuggestedStoriesRetryClicked ->
                if (!uiState.value.isLoading) loadSuggestedStories()
            is PlayerContract.Action.StoryClicked ->
                emitSideEffect(PlayerContract.Effect.NavigateToStory(action.storyId))
            PlayerContract.Action.BackClicked ->
                emitSideEffect(PlayerContract.Effect.NavigateBack)
            is PlayerContract.Action.PlaybackPositionChanged -> updateUiState {
                copy(
                    galleryPositionMs = action.positionMs,
                    galleryDurationMs = action.durationMs,
                    gallerySnapToPage = action.snapToPage,
                )
            }
        }
    }

    private fun loadStory() {
        updateUiState { copy(isGalleryLoading = true, galleryErrorMessage = null) }
        viewModelScope.launch {
            when (val result = getStoryUsecase(storyId)) {
                is Result.Success -> {
                    val slides = result.data.toSlides()
                    updateUiState {
                        copy(
                            slides = slides,
                            title = result.data.persianName.orEmpty(),
                            isGalleryLoading = false,
                            galleryErrorMessage = if (slides.isEmpty()) Error.EmptyResult.toUiText() else null,
                        )
                    }
                }
                is Result.Error -> updateUiState {
                    copy(isGalleryLoading = false, galleryErrorMessage = result.error.toUiText())
                }
            }
        }
    }

    private fun loadSuggestedStories() {
        updateUiState {
            copy(
                isLoading = true,
                errorMessage = null,
            )
        }
        viewModelScope.launch {
            when (val result = getSuggestedStoriesUsecase(storyId)) {
                is Result.Success ->
                    updateUiState {
                        copy(
                            suggestedStories =
                                result.data
                                    .take(MAX_SUGGESTED_STORIES)
                                    .map { story -> story.toPresentation() },
                            isLoading = false,
                        )
                    }

                is Result.Error ->
                    updateUiState {
                        copy(
                            suggestedStories = emptyList(),
                            isLoading = false,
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

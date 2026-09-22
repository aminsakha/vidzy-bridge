package ir.kidzyland.story.feature.player

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.story.GetSuggestedStoriesUsecase
import ir.kidzyland.story.feature.player.model.toPresentation
import ir.kidzyland.story.mapper.toUiText
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel
@Inject
constructor(
    private val getSuggestedStoriesUsecase: GetSuggestedStoriesUsecase,
) : MviViewModel<PlayerContract.State, PlayerContract.Action, PlayerContract.Effect>(
        initialUiState = PlayerContract.State(),
    ) {

    override fun onAction(action: PlayerContract.Action) {
        when (action) {
            is PlayerContract.Action.Started -> loadSuggestedStories(action.storyId)
            PlayerContract.Action.RetryClicked ->
                uiState.value.storyId?.let(::loadSuggestedStories)

            is PlayerContract.Action.StoryClicked ->
                emitSideEffect(PlayerContract.Effect.NavigateToStory(action.storyId))
        }
    }

    private fun loadSuggestedStories(storyId: Long) {
        val currentState = uiState.value
        if (currentState.isLoading) return
        if (
            currentState.storyId == storyId &&
                currentState.suggestedStories.isNotEmpty() &&
                currentState.errorMessage == null
        ) {
            return
        }

        updateUiState {
            copy(
                storyId = storyId,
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
}

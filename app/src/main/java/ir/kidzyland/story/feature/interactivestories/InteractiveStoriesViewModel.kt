package ir.kidzyland.story.feature.interactivestories

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.story.GetInteractiveStoriesUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.interactivestories.model.toPresentation
import ir.kidzyland.story.feature.interactivestories.web.validatedStoryUrl
import ir.kidzyland.story.mapper.toUiText
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InteractiveStoriesViewModel @Inject constructor(
    private val getInteractiveStories: GetInteractiveStoriesUseCase,
) : MviViewModel<InteractiveStoriesContract.State, InteractiveStoriesContract.Action, InteractiveStoriesContract.Effect>(
    initialUiState = InteractiveStoriesContract.State(),
) {
    init {
        loadStories()
    }

    override fun onAction(action: InteractiveStoriesContract.Action) {
        when (action) {
            InteractiveStoriesContract.Action.BackClicked -> emitSideEffect(InteractiveStoriesContract.Effect.NavigateBack)
            InteractiveStoriesContract.Action.RetryClicked -> loadStories()
            is InteractiveStoriesContract.Action.StoryClicked -> {
                val story = uiState.value.stories.firstOrNull { it.id == action.storyId } ?: return
                val url = story.link.validatedStoryUrl()
                emitSideEffect(
                    if (url == null) InteractiveStoriesContract.Effect.ShowMessage(
                        UiText.StringResource(R.string.interactive_story_invalid_link),
                    ) else InteractiveStoriesContract.Effect.NavigateToStory(url, story.name),
                )
            }
        }
    }

    private fun loadStories() {
        if (uiState.value.isLoading) return
        updateUiState { copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            when (val result = getInteractiveStories()) {
                is Result.Success -> updateUiState {
                    copy(stories = result.data.map { it.toPresentation() }, isLoading = false)
                }
                is Result.Error -> updateUiState {
                    copy(isLoading = false, errorMessage = result.error.toUiText())
                }
            }
        }
    }
}

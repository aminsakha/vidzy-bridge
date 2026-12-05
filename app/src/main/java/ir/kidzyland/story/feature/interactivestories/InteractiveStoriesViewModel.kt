package ir.kidzyland.story.feature.interactivestories

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.BannerType
import ir.kidzyland.domain.usecases.auth.IsUserLoggedInUseCase
import ir.kidzyland.domain.usecases.base_info.GetRemoteConfigUseCase
import ir.kidzyland.domain.usecases.profile.GetUserProfileUseCase
import ir.kidzyland.domain.usecases.story.GetBannersUseCase
import ir.kidzyland.domain.usecases.story.GetInteractiveStoriesUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.interactivestories.model.toPresentation
import ir.kidzyland.story.feature.interactivestories.web.validatedStoryUrl
import ir.kidzyland.story.util.compose.toUiText
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InteractiveStoriesViewModel @Inject constructor(
    private val getInteractiveStories: GetInteractiveStoriesUseCase,
    private val getBanners: GetBannersUseCase,
    private val isUserLoggedIn: IsUserLoggedInUseCase,
    private val getUserProfile: GetUserProfileUseCase,
    getRemoteConfig: GetRemoteConfigUseCase,
) : MviViewModel<InteractiveStoriesContract.State, InteractiveStoriesContract.Action, InteractiveStoriesContract.Effect>(
    initialUiState = InteractiveStoriesContract.State(isFeatureEnabled = null),
) {
    private var openStoryJob: Job? = null

    init {
        viewModelScope.launch {
            val config = (getRemoteConfig() as? Result.Success)?.data
            val enabled = config?.interactiveStoriesEnable != false
            updateUiState { copy(isFeatureEnabled = enabled) }
            if (enabled) {
                loadStories()
                loadBanner()
            }
        }
    }

    override fun onAction(action: InteractiveStoriesContract.Action) {
        when (action) {
            InteractiveStoriesContract.Action.BackClicked -> emitSideEffect(InteractiveStoriesContract.Effect.NavigateBack)
            InteractiveStoriesContract.Action.RetryClicked -> {
                loadStories()
                loadBanner()
            }
            is InteractiveStoriesContract.Action.BannerClicked ->
                emitSideEffect(InteractiveStoriesContract.Effect.OpenBannerLink(action.link))
            is InteractiveStoriesContract.Action.StoryClicked -> openStory(action.storyId)
            InteractiveStoriesContract.Action.LoginClicked -> {
                updateUiState { copy(dialog = null) }
                emitSideEffect(InteractiveStoriesContract.Effect.NavigateToLogin)
            }
            InteractiveStoriesContract.Action.DialogDismissed -> updateUiState { copy(dialog = null) }
        }
    }

    private fun openStory(storyId: Long) {
        if (openStoryJob?.isActive == true) return
        val story = uiState.value.stories.firstOrNull { it.id == storyId } ?: return
        if (!isUserLoggedIn()) {
            updateUiState { copy(dialog = InteractiveStoriesContract.Dialog.LoginRequired) }
            return
        }
        openStoryJob = viewModelScope.launch {
            if (!getUserProfile.isAuthorizedChild()) {
                updateUiState { copy(dialog = InteractiveStoriesContract.Dialog.ChildRequired) }
                return@launch
            }
            val url = story.link.validatedStoryUrl()
            emitSideEffect(
                if (url == null) InteractiveStoriesContract.Effect.ShowMessage(
                    UiText.StringResource(R.string.interactive_story_invalid_link),
                ) else InteractiveStoriesContract.Effect.NavigateToStory(story.id, url, story.name),
            )
        }
    }

    private fun loadBanner() {
        viewModelScope.launch {
            val result = getBanners(BannerType.InteractiveStory)
            if (result is Result.Success) updateUiState { copy(banner = result.data.firstOrNull()) }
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

package ir.kidzyland.story.feature.interactivestories.web

import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.story.R
import java.net.URI
import java.net.URISyntaxException
import javax.inject.Inject

@HiltViewModel
class InteractiveStoryWebViewModel @Inject constructor() :
    MviViewModel<InteractiveStoryWebContract.State, InteractiveStoryWebContract.Action, InteractiveStoryWebContract.Effect>(
        initialUiState = InteractiveStoryWebContract.State(),
    ) {
    private var pageUrl: String? = null

    override fun onAction(action: InteractiveStoryWebContract.Action) {
        when (action) {
            InteractiveStoryWebContract.Action.BackClicked -> emitSideEffect(
                if (uiState.value.canGoBack) InteractiveStoryWebContract.Effect.GoBack
                else InteractiveStoryWebContract.Effect.NavigateBack,
            )

            is InteractiveStoryWebContract.Action.RetryClicked -> {
                if (pageUrl == null && action.originalUrl.validatedStoryUrl() == null) return
                updateUiState { copy(isLoading = true, errorMessage = null) }
                pageUrl?.let { emitSideEffect(InteractiveStoryWebContract.Effect.Reload(it)) }
            }

            is InteractiveStoryWebContract.Action.PageStarted -> {
                pageUrl = action.url
                updateUiState { copy(isLoading = true, errorMessage = null) }
            }

            is InteractiveStoryWebContract.Action.PageCommitVisible -> if (action.url == pageUrl && uiState.value.errorMessage == null) {
                updateUiState { copy(isLoading = false) }
            }

            is InteractiveStoryWebContract.Action.PageFinished -> if (action.url == pageUrl) {
                updateUiState { copy(isLoading = false, canGoBack = action.canGoBack) }
            }

            is InteractiveStoryWebContract.Action.HistoryChanged -> updateUiState {
                copy(canGoBack = action.canGoBack)
            }

            is InteractiveStoryWebContract.Action.PageError -> if (pageUrl == null || action.url == pageUrl) {
                updateUiState {
                    copy(
                        isLoading = false,
                        errorMessage = UiText.StringResource(R.string.interactive_story_web_error)
                    )
                }
            }

            InteractiveStoryWebContract.Action.RendererGone -> {
                pageUrl = null
                updateUiState {
                    copy(
                        isLoading = false,
                        errorMessage = UiText.StringResource(R.string.interactive_story_web_error),
                        canGoBack = false,
                    )
                }
            }

            InteractiveStoryWebContract.Action.NavigationBlocked -> updateUiState {
                copy(
                    isLoading = false,
                    errorMessage = UiText.StringResource(R.string.interactive_story_invalid_link)
                )
            }
        }
    }
}

internal fun String?.validatedStoryUrl(): String? {
    val value = this?.trim() ?: return null
    return try {
        val uri = URI(value)
        if (uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank() &&
            uri.rawUserInfo == null && (uri.port == -1 || uri.port in 1..65535) &&
            value.none(Char::isISOControl)
        ) uri.toASCIIString() else null
    } catch (_: URISyntaxException) {
        null
    }
}

package ir.kidzyland.story.feature.interactivestories.web

import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.usecases.story.SendInteractiveStoryProgressUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.di.ApplicationScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.net.URI
import java.net.URISyntaxException
import kotlin.time.Duration
import kotlin.time.TimeMark
import kotlin.time.TimeSource

@HiltViewModel(assistedFactory = InteractiveStoryWebViewModel.Factory::class)
class InteractiveStoryWebViewModel @AssistedInject constructor(
    @Assisted private val entityId: Long,
    private val sendInteractiveStoryProgress: SendInteractiveStoryProgressUseCase,
    @ApplicationScope private val applicationScope: CoroutineScope,
) : MviViewModel<InteractiveStoryWebContract.State, InteractiveStoryWebContract.Action, InteractiveStoryWebContract.Effect>(
    initialUiState = InteractiveStoryWebContract.State(),
) {

    @AssistedFactory
    interface Factory {
        fun create(entityId: Long): InteractiveStoryWebViewModel
    }

    internal var timeSource: TimeSource = TimeSource.Monotonic

    private var pageUrl: String? = null
    private var resumedAt: TimeMark? = null
    private var accumulatedDuration: Duration = Duration.ZERO

    override fun onAction(action: InteractiveStoryWebContract.Action) {
        when (action) {
            InteractiveStoryWebContract.Action.ScreenResumed -> if (resumedAt == null) {
                resumedAt = timeSource.markNow()
            }

            InteractiveStoryWebContract.Action.ScreenPaused -> resumedAt?.let {
                accumulatedDuration += it.elapsedNow()
                resumedAt = null
            }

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

    override fun onCleared() {
        val totalDuration = accumulatedDuration + (resumedAt?.elapsedNow() ?: Duration.ZERO)
        resumedAt = null
        val durationSeconds = totalDuration.inWholeSeconds.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        if (durationSeconds >= 1) {
            applicationScope.launch {
                try {
                    sendInteractiveStoryProgress(
                        entityId = entityId,
                        interactDurationSeconds = durationSeconds,
                    )
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Exception) {
                    // Fire-and-forget reporting ignores errors.
                }
            }
        }
        super.onCleared()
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

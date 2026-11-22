package ir.kidzyland.story.feature.downloads

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.story.DownloadEntry.Status
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.downloads.DownloadsContract.Action
import ir.kidzyland.story.feature.downloads.DownloadsContract.Effect
import ir.kidzyland.story.feature.downloads.DownloadsContract.State
import ir.kidzyland.story.util.compose.toUiText
import ir.kidzyland.story.util.downloader.DownloadController
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DownloadsViewModel @Inject constructor(
    private val controller: DownloadController,
) : MviViewModel<State, Action, Effect>(State()) {
    init {
        viewModelScope.launch {
            controller.downloads.collect { result ->
                if (result == null) {
                    updateUiState { State(isLoading = true) }
                    return@collect
                }
                updateUiState {
                    val latestItems = result.getOrNull()
                    copy(
                        items = latestItems ?: items,
                        isLoading = false,
                        hasError = result.isFailure,
                        pendingDeleteId = pendingDeleteId?.takeIf { id ->
                            latestItems == null || latestItems.any { it.id == id }
                        },
                    )
                }
            }
        }
    }

    override fun onAction(action: Action) {
        when (action) {
            Action.BackClicked -> emitSideEffect(Effect.NavigateBack)
            Action.RefreshClicked -> viewModelScope.launch { controller.refreshDownloads() }
            is Action.PlayClicked -> uiState.value.items
                .firstOrNull { it.id == action.id && it.status == Status.Completed }
                ?.entityId?.let { emitSideEffect(Effect.OpenStory(it)) }

            is Action.PauseClicked -> runCommand(action.id, controller::pauseDownload)
            is Action.ResumeClicked -> runCommand(action.id, controller::resumeDownload)
            is Action.RetryClicked -> runCommand(action.id, controller::retryDownload)
            is Action.DeleteClicked -> requestDelete(action.id)
            Action.DeleteConfirmed -> {
                val id = uiState.value.pendingDeleteId ?: return
                updateUiState { copy(pendingDeleteId = null) }
                remove(id)
            }

            Action.DeleteDismissed -> updateUiState { copy(pendingDeleteId = null) }
        }
    }

    private fun requestDelete(id: String) {
        val item = uiState.value.items.firstOrNull { it.id == id } ?: return
        when (item.status) {
            Status.Queued, Status.Downloading -> remove(id)
            else -> updateUiState { copy(pendingDeleteId = id) }
        }
    }

    private fun remove(id: String) {
        updateUiState { copy(items = items.filter { it.id != id }) }
        runCommand(id, controller::removeDownload, R.string.downloads_deleted)
    }

    private fun runCommand(
        id: String,
        command: suspend (String) -> Result<Unit>,
        successMessage: Int? = null,
    ) {
        if (id in uiState.value.busyIds) return
        updateUiState { copy(busyIds = busyIds + id) }
        viewModelScope.launch {
            try {
                when (val result = command(id)) {
                    is Result.Error -> emitSideEffect(
                        Effect.ShowMessage(
                            result.error.toUiText(),
                            isError = true
                        )
                    )

                    is Result.Success -> successMessage?.let {
                        emitSideEffect(
                            Effect.ShowMessage(
                                UiText.StringResource(it),
                                isError = false
                            )
                        )
                    }
                }
            } finally {
                updateUiState { copy(busyIds = busyIds - id) }
            }
        }
    }
}

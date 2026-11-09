package ir.kidzyland.story.feature.downloads

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.domain.models.story.DownloadEntry

object DownloadsContract {
    data class State(
        val items: List<DownloadEntry> = emptyList(),
        val isLoading: Boolean = true,
        val hasError: Boolean = false,
        val busyIds: Set<String> = emptySet(),
        val pendingDeleteId: String? = null,
    )

    sealed interface Action {
        data object BackClicked : Action
        data object RefreshClicked : Action
        data class PlayClicked(val id: String) : Action
        data class PauseClicked(val id: String) : Action
        data class ResumeClicked(val id: String) : Action
        data class RetryClicked(val id: String) : Action
        data class DeleteClicked(val id: String) : Action
        data object DeleteConfirmed : Action
        data object DeleteDismissed : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect
        data class OpenStory(val entityId: Long) : Effect
        data class ShowMessage(val message: UiText, val isError: Boolean) : Effect
    }
}

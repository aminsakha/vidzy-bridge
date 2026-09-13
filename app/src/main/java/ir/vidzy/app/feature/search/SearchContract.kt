package ir.vidzy.app.feature.search

import androidx.paging.LoadState
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.other.EmptyStateType
import ir.vidzy.domain.model.Video

object SearchContract {
    data class State(
        val query: String = "",
        val contentState: SearchContentState = SearchContentState.Idle,
    )

    sealed interface SearchContentState {
        data object Idle : SearchContentState

        data object Loading : SearchContentState

        data object Success : SearchContentState

        data object Empty : SearchContentState

        data class Error(val type: EmptyStateType) : SearchContentState
    }

    sealed interface Action {
        data class QueryChanged(val query: String) : Action

        data object SearchClicked : Action

        data object VoiceSearchClicked : Action

        data class VoiceSearchResult(val query: String) : Action

        data object VoiceSearchUnavailable : Action

        data class ResultClicked(val result: Video) : Action

        data class PagingStateChanged(
            val refreshState: LoadState,
            val itemCount: Int,
        ) : Action
    }

    sealed interface Effect {
        data object StartVoiceSearch : Effect

        data class NavigateToVideo(val entityId: Long) : Effect

        data class NavigateToSerial(val entityId: Long) : Effect

        data class NavigateToSeason(val entityId: Long, val title: String) : Effect

        data class ShowError(val message: UiText) : Effect
    }
}

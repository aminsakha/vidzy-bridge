package ir.vidzy.app.feature.movies.single

import ir.vidzy.app.model.ActivityInfoUiModel
import ir.vidzy.app.model.VideoUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

object MovieDetailsContract {
    data class State(
        val isLoading: Boolean = false,
        val isSuggestedMoviesLoading: Boolean = false,
        val movie: VideoUiModel? = null,
        val movieInfo: ActivityInfoUiModel? = null,
        val movieId: Long? = null,
        val suggestedMoviesList: ImmutableList<VideoUiModel> = persistentListOf()
    )

    sealed interface Action {
        data object OnBackClicked : Action
        data class OnPlayVideoClicked(val id: Long) : Action
    }

    sealed interface Effect {
        data object NavigateToBack : Effect
    }
}
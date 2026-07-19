package ir.vidzy.app.feature.movies.single

import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import javax.inject.Inject

@HiltViewModel
class MovieDetailsViewModel @Inject constructor(

) : MviViewModel<MovieDetailsContract.State, MovieDetailsContract.Action, MovieDetailsContract.Effect>(
    MovieDetailsContract.State()
) {
    override fun onAction(action: MovieDetailsContract.Action) {
        when (action) {
            MovieDetailsContract.Action.OnBackClicked ->
                emitSideEffect(MovieDetailsContract.Effect.NavigateToBack)

            is MovieDetailsContract.Action.OnPlayVideoClicked -> {}
        }
    }


}
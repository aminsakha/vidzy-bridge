package ir.vidzy.app.feature.movies.single

object MovieDetailsContract {
    data class State(
        val isLoading: Boolean = false
    )

    sealed interface Action {

    }

    sealed interface Effect {

    }
}
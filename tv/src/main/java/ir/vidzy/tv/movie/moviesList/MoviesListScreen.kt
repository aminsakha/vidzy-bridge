package ir.vidzy.tv.movie.moviesList

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.vidzy.tv.common.component.HeaderBannersSlider
import ir.vidzy.tv.common.component.MainBackground
import ir.vidzy.tv.common.navigation.Screen
import ir.vidzy.tv.common.util.LocalNavigation
import ir.vidzy.tv.common.util.LocalToast
import ir.vidzy.tv.common.util.SingleEventEffect
import ir.vidzy.tv.movie.moviesList.MoviesListViewModel.Event
import ir.vidzy.tv.movie.moviesList.component.MoviesFilmList

@Composable
fun MoviesListScreen() {
    val viewModel = hiltViewModel<MoviesListViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val navigation = LocalNavigation.current
    val toast = LocalToast.current

    LaunchedEffect(Unit) { viewModel.onLaunch() }

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        if (event is Event.Toast) toast.showToast(event.message)
    }

    MoviesListScreenContent(
        state = state,
        onItemClick = { id -> navigation.navigate(Screen.MoviesDetail.withArg(id)) },
    )
}

@Composable
fun MoviesListScreenContent(state: MoviesListViewModel.State, onItemClick: (Long) -> Unit) {
    MainBackground {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HeaderBannersSlider(state.banner)

            MoviesFilmList(data = state.movies, onItemClick = onItemClick)
        }
    }
}

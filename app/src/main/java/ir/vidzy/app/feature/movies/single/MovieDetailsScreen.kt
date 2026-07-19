package ir.vidzy.app.feature.movies.single

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme

@Composable
fun MovieDetailsScreenRoot() {
    val vm = hiltViewModel<MovieDetailsViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val onAction = vm::onAction
    val context = LocalContext.current

    LaunchedEffect(Unit) {

    }

    CollectSideEffect(vm.sideEffect) { effect ->

    }

    MovieDetailsScreen(
        state = state,
        onAction = onAction
    )
}

@Composable
private fun MovieDetailsScreen(
    state: MovieDetailsContract.State,
    onAction: (MovieDetailsContract.Action) -> Unit
) {

}

@Preview
@Composable
private fun MovieDetailsScreenPreview() {
    ProvideVidzyTheme {
        MovieDetailsScreen(
            state = MovieDetailsContract.State(),
            onAction = {}
        )
    }
}
package ir.vidzy.app.feature.movies.single

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.movies.single.component.MovieActionBar
import ir.vidzy.app.feature.movies.single.component.MoviesDescription
import ir.vidzy.app.feature.movies.single.component.MoviesHeaderBanner
import ir.vidzy.app.feature.movies.single.component.MoviesListItem
import ir.vidzy.app.feature.movies.single.component.MoviesListItemLoadingShimmer
import ir.vidzy.app.feature.movies.single.component.SuggestedTitle
import ir.vidzy.app.feature.movies.single.component.VideoReactionButtons

@Composable
fun MovieDetailsScreenRoot(
    onNavigateBack: () -> Unit
) {
    val vm = hiltViewModel<MovieDetailsViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val onAction = vm::onAction
    val context = LocalContext.current

    LaunchedEffect(Unit) {

    }

    CollectSideEffect(vm.sideEffect) { effect ->
        when (effect) {
            MovieDetailsContract.Effect.NavigateToBack -> onNavigateBack()
        }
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
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VidzyTheme.colors.surfaceBackground)
    ) {

        Image(
            painter = painterResource(R.mipmap.bg_background_page_shadow),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .conditional(state.isLoading) { blur(8.dp) }
                .verticalScroll(rememberScrollState())
        ) {
            MoviesHeaderBanner(
                image = state.movie?.image.orEmpty(),
                showPlayButton = true,
                onBackClick = { onAction(MovieDetailsContract.Action.OnBackClicked) },
                onPlayClick = {
                    state.movieId?.let { id ->
                        onAction(MovieDetailsContract.Action.OnPlayVideoClicked(id))
                    }
                }
            )

            Text(
                text = state.movie?.title.orEmpty(),
                style = VidzyTheme.typography.titleLarge,
                color = VidzyTheme.colors.textOnPrimary,
                modifier = Modifier
                    .padding(top = 16.dp)
                    .padding(horizontal = 16.dp)
            )

            VideoReactionButtons(
                modifier = Modifier
                    .padding(top = 16.dp)
                    .padding(horizontal = 16.dp),
                serialInfo = state.movieInfo,
                onLikeClick = {},
                onDislikeClick = {}
            )

            MoviesDescription(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .padding(horizontal = 16.dp),
                description = state.movie?.description.orEmpty(),
                ageRange = state.movie?.ageRange ?: 0
            )

            MovieActionBar(
                modifier = Modifier.padding(24.dp),
                onFavoriteClick = {},
                onShareClick = {},
                onDownloadClick = {}
            )

            SuggestedTitle(
                modifier = Modifier
                    .padding(top = 32.dp)
                    .padding(horizontal = 16.dp)
            )

            LazyRow(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.isSuggestedMoviesLoading) {
                    items(6) {
                        MoviesListItemLoadingShimmer()
                    }
                }

                items(state.suggestedMoviesList.size) {
                    MoviesListItem(
                        data = state.suggestedMoviesList[it],
                        onItemClick = {}
                    )
                }
            }
        }
    }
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
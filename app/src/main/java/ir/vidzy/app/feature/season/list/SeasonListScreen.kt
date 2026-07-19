package ir.vidzy.app.feature.season.list

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.progress.VidzyLoadingOverlay
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.season.component.SeasonHeaderBanner
import ir.vidzy.app.feature.season.component.VideoDescription
import ir.vidzy.app.feature.season.component.VideoListItem
import ir.vidzy.app.feature.season.list.component.SeasonItem
import ir.vidzy.app.feature.season.list.component.VideoReactionButtons
import ir.vidzy.app.view.widget.Toaster

@Composable
fun SeasonListScreenRoot(
    serialId: Long, onNavigateBack: () -> Unit
) {
    val vm = hiltViewModel<SeasonListViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val onAction = vm::onAction
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        onAction(SeasonListContract.Action.OnLaunch(serialId))
    }

    CollectSideEffect(vm.sideEffect) { effect ->
        when (effect) {
            is SeasonListContract.Effect.ShowError -> Toaster.error(
                context, effect.message.asString(context)
            )

            is SeasonListContract.Effect.ShowMessage -> Toaster.message(
                context, effect.message.asString(context)
            )

            SeasonListContract.Effect.NavigateToLogin -> onNavigateBack()
            SeasonListContract.Effect.NavigateToBack -> onNavigateBack()
        }
    }

    SeasonListScreen(
        state = state, onAction = onAction
    )
}

@Composable
private fun SeasonListScreen(
    state: SeasonListContract.State, onAction: (SeasonListContract.Action) -> Unit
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
                .conditional(state.isLoading) { blur(8.dp) }) {
            SeasonHeaderBanner(
                image = state.serial?.image ?: "",
                showPlayButton = false,
                onBackClick = { onAction(SeasonListContract.Action.OnBackClicked) })

            Text(
                text = state.serial?.title ?: "",
                style = VidzyTheme.typography.titleLarge,
                color = VidzyTheme.colors.textOnPrimary,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            VideoReactionButtons(
                modifier = Modifier
                    .padding(top = 16.dp)
                    .padding(horizontal = 16.dp),
                serialInfo = state.serialInfo,
                onLikeClick = { onAction(SeasonListContract.Action.OnLikeOrRemoveClicked) },
                onDislikeClick = { onAction(SeasonListContract.Action.OnDisLikeOrRemoveClicked) })

            VideoDescription(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .padding(horizontal = 16.dp),
                description = state.serial?.description ?: "",
                ageRange = state.serial?.ageRange ?: 0
            )

            Row(
                modifier = Modifier
                    .padding(top = 20.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = stringResource(
                        R.string.serial_page_season_count,
                        state.seasonsList.size
                    ),
                    style = VidzyTheme.typography.paragraphSmall,
                    color = VidzyTheme.colors.textOnPrimary
                )

                Spacer(modifier = Modifier.width(16.dp))

                state.episodeTime?.let { episodeTime ->
                    Text(
                        text = stringResource(R.string.serial_episode_time, episodeTime),
                        style = VidzyTheme.typography.paragraphSmall,
                        color = VidzyTheme.colors.textOnPrimary
                    )
                }
            }

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.seasonsList.size) {
                    SeasonItem(
                        index = it,
                        isSelected = it == state.selectedSeasonIndex,
                        onSeasonClick = { index ->
                            onAction(SeasonListContract.Action.OnSeasonSelected(index))
                        })
                }
            }

            state.episodeList?.let { episodeList ->
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(episodeList.size) {
                        VideoListItem(
                            data = episodeList[it],
                            onItemClick = { data ->
//                                onAction(
//                                    VideoListContract.Action.OnItemClicked(
//                                        data
//                                    )
//                                )
                            }
                        )
                    }
                }
            }
        }

        if (state.isLoading) {
            VidzyLoadingOverlay()
        }
    }
}

@Preview(device = "id:pixel_9")
@Composable
private fun SeasonListScreenPreview() {
    ProvideVidzyTheme {
        SeasonListScreen(
            state = SeasonListContract.State(), onAction = {})
    }
}
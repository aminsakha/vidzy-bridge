package ir.vidzy.app.feature.serial.seasonlist

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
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
import ir.kidzyland.core.ui.components.dialog.LoginDialog
import ir.kidzyland.core.ui.components.progress.VidzyLoadingOverlay
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.login.LoginActivity
import ir.vidzy.app.feature.serial.component.*
import ir.vidzy.app.feature.serial.seasonlist.component.SeasonItem
import ir.vidzy.app.feature.serial.seasonlist.component.VideoReactionButtons
import ir.vidzy.app.view.widget.Toaster

@Composable
fun SeasonListScreenRoot(
    viewModel: SeasonListViewModel = hiltViewModel(),
    serialId: Long,
    onNavigateToSingleSerial: (Long, Long) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    LaunchedEffect(Unit) {
        onAction(SeasonListContract.Action.OnLaunch(serialId))
    }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            is SeasonListContract.Effect.ShowError -> Toaster.error(
                context, effect.message.asString(context)
            )

            is SeasonListContract.Effect.ShowMessage -> Toaster.message(
                context, effect.message.asString(context)
            )

            SeasonListContract.Effect.NavigateToLogin ->
                context.startActivity(Intent(context, LoginActivity::class.java))
            SeasonListContract.Effect.NavigateToBack -> onNavigateBack()
            is SeasonListContract.Effect.NavigateToSingleEpisode -> onNavigateToSingleSerial(
                effect.id,
                effect.seasonId
            )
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
                .conditional(state.isLoading) { blur(8.dp) }
        ) {
            SerialHeaderBanner(
                image = state.serial?.image ?: "",
                showPlayButton = false,
                onBackClick = { onAction(SeasonListContract.Action.OnBackClicked) })

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 34.dp,
                    bottom = 16.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = state.serial?.title.orEmpty(),
                        style = VidzyTheme.typography.titleLarge,
                        color = VidzyTheme.colors.textOnPrimary
                    )
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    VideoReactionButtons(
                        modifier = Modifier.padding(top = 16.dp),
                        serialInfo = state.serialInfo,
                        isLoading = state.isActivityInfoLoading,
                        onLikeClick = {
                            onAction(SeasonListContract.Action.OnLikeOrRemoveClicked)
                        },
                        onDislikeClick = {
                            onAction(SeasonListContract.Action.OnDisLikeOrRemoveClicked)
                        }
                    )
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    VideoDescription(
                        modifier = Modifier.padding(top = 8.dp),
                        description = state.serial?.description.orEmpty(),
                        ageRange = state.serial?.ageRange ?: 0
                    )
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        modifier = Modifier.padding(top = 20.dp),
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

                        state.episodeTime?.let {
                            Text(
                                text = stringResource(
                                    R.string.serial_episode_time,
                                    it
                                ),
                                style = VidzyTheme.typography.paragraphSmall,
                                color = VidzyTheme.colors.textOnPrimary
                            )
                        }
                    }
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp),
                        contentPadding = PaddingValues(horizontal = 0.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.seasonsList.size) { index ->
                            SeasonItem(
                                index = index,
                                isSelected = index == state.selectedSeasonIndex,
                                onSeasonClick = {
                                    onAction(
                                        SeasonListContract.Action.OnSeasonSelected(
                                            index = index,
                                            seasonId = state.seasonsList[index].id
                                        )
                                    )
                                }
                            )
                        }
                    }
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    Spacer(modifier = Modifier.height(34.dp))
                }

                if (state.isEpisodeLoading) {
                    items(6) {
                        VideoListItemLoadingShimmer()
                    }
                } else {
                    items(state.episodeList.size) { index ->
                        VideoListItem(
                            data = state.episodeList[index],
                            onItemClick = { data ->
                                onAction(
                                    SeasonListContract.Action.OnEpisodeItemClicked(
                                        data.entityId
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }

        if (state.isLoading) {
            VidzyLoadingOverlay()
        }

        if (state.showLoginDialog) {
            LoginDialog(
                onLoginClick = { onAction(SeasonListContract.Action.OnLoginClicked) },
                onDismissRequest = { onAction(SeasonListContract.Action.DismissDialog) },
            )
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

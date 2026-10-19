package ir.vidzy.app.feature.movies.single

import android.content.Intent
import androidx.annotation.OptIn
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
import androidx.compose.runtime.collectAsState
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
import androidx.media3.common.util.UnstableApi
import ir.kidzyland.core.ui.components.dialog.LoginDialog
import ir.kidzyland.core.ui.components.dialog.VidzyCommonDialog
import ir.kidzyland.core.ui.components.dialog.VidzyDialogSize
import ir.kidzyland.core.ui.components.progress.VidzyLoadingOverlay
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.feature.login.LoginActivity
import ir.vidzy.app.feature.movies.single.component.MovieActionBar
import ir.vidzy.app.feature.movies.single.component.MoviesDescription
import ir.vidzy.app.feature.movies.single.component.MoviesHeaderBanner
import ir.vidzy.app.feature.movies.single.component.MoviesListItem
import ir.vidzy.app.feature.movies.single.component.MoviesListItemLoadingShimmer
import ir.vidzy.app.feature.movies.single.component.SuggestedTitle
import ir.vidzy.app.feature.movies.single.component.VideoReactionButtons
import ir.vidzy.app.feature.player.PlayVideoActivity
import ir.vidzy.app.feature.subscriptions.SubscriptionActivity
import ir.vidzy.app.view.activity.FilmsActivity
import ir.vidzy.app.view.activity.MainActivity
import ir.vidzy.app.view.widget.Toaster
import kotlinx.coroutines.flow.StateFlow

@OptIn(UnstableApi::class)
@Composable
fun MovieDetailsScreenRoot(
    viewModel: MovieDetailsViewModel = hiltViewModel(),
    movieId: Long,
    source: SourceScreens,
    intent: StateFlow<Intent?>,
    onShareClick: (String, Long) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction
    val intent by intent.collectAsState()

    LaunchedEffect(intent) {
        intent?.data?.let { link ->
            if ((link.toString()).contains(
                    MainActivity.ACTION_BUY_SUBSCRIPTION, ignoreCase = true
                )
            ) {
                onAction(MovieDetailsContract.Action.GetPaymentData(link))
            }
        }
    }

    LaunchedEffect(Unit) {
        onAction(MovieDetailsContract.Action.OnLaunch(movieId, source))
    }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            MovieDetailsContract.Effect.NavigateToBack -> onNavigateBack()
            MovieDetailsContract.Effect.NavigateToLogin -> context.startActivity(
                Intent(
                    context, LoginActivity::class.java
                )
            )

            is MovieDetailsContract.Effect.ShowError -> Toaster.error(
                context, effect.message.asString(context)
            )

            is MovieDetailsContract.Effect.ShowMessage -> Toaster.message(
                context, effect.message.asString(context)
            )

            is MovieDetailsContract.Effect.NavigateToOfflinePlayer -> PlayVideoActivity.showOfflineVideo(
                context, effect.movie
            )

            is MovieDetailsContract.Effect.NavigateToOnlinePlayer -> PlayVideoActivity.showVideo(
                context, effect.id
            )

            MovieDetailsContract.Effect.NavigateToDownload -> MainActivity.showDownloadPage(context)

            is MovieDetailsContract.Effect.ShareMovie -> onShareClick(effect.title, effect.entityId)

            MovieDetailsContract.Effect.NavigateToSubscription -> SubscriptionActivity.showSubscription(
                context,
                BuildConfig.PAYMENT_REDIRECT_URL
            )

            MovieDetailsContract.Effect.NavigateToMoviesList -> FilmsActivity.showMoviesActivity(
                context
            )
        }
    }

    MovieDetailsScreen(
        state = state, onAction = onAction
    )
}

@Composable
private fun MovieDetailsScreen(
    state: MovieDetailsContract.State, onAction: (MovieDetailsContract.Action) -> Unit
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
                .conditional(state.isLoading || state.isDownloadRequestLoading) { blur(8.dp) }) {
            MoviesHeaderBanner(
                image = state.movie?.image.orEmpty(),
                productTypeName = state.movie?.productTypeName,
                showPlayButton = true,
                tryAgain = state.needTryAgainToWatch,
                onBackClick = { onAction(MovieDetailsContract.Action.OnBackClicked) },
                onPlayClick = {
                    state.movieId?.let { id ->
                        onAction(MovieDetailsContract.Action.OnPlayVideoClicked(id))
                    }
                })
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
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
                    isLoading = state.isActivityInfoLoading,
                    onLikeClick = {
                        onAction(MovieDetailsContract.Action.OnLikeOrRemoveClicked)
                    },
                    onDislikeClick = {
                        onAction(MovieDetailsContract.Action.OnDisLikeOrRemoveClicked)
                    })

                MoviesDescription(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .padding(horizontal = 16.dp),
                    description = state.movie?.description.orEmpty(),
                    ageRange = state.movie?.ageRange ?: 0
                )

                MovieActionBar(
                    modifier = Modifier.padding(24.dp),
                    isFave = state.isFave,
                    isDownloaded = state.isDownloaded,
                    onFavoriteClick = {
                        onAction(MovieDetailsContract.Action.OnFavoriteClicked)
                    },
                    onShareClick = {
                        state.movie?.let {
                            onAction(
                                MovieDetailsContract.Action.OnShareClicked(
                                    it.title,
                                    it.entityId
                                )
                            )
                        }
                    },
                    onDownloadClick = {
                        onAction(MovieDetailsContract.Action.OnDownloadClick)
                    })

                if (!state.isEmptySuggestedList) {
                    SuggestedTitle(
                        modifier = Modifier
                            .padding(top = 32.dp)
                            .padding(horizontal = 16.dp),
                        onMoreClick = { onAction(MovieDetailsContract.Action.OnMoreItemClicked) }
                    )

                    LazyRow(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 16.dp),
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
                                data = state.suggestedMoviesList[it], onItemClick = { id ->
                                    onAction(
                                        MovieDetailsContract.Action.OnLaunch(
                                            id, state.eventSourceScreen
                                        )
                                    )
                                })
                        }
                    }
                }
            }
        }

        if (state.isLoading || state.isDownloadRequestLoading) {
            VidzyLoadingOverlay()
        }

        if (state.showLoginDialog) {
            LoginDialog(
                onLoginClick = {
                    onAction(MovieDetailsContract.Action.OnLoginClicked)
                    onAction(MovieDetailsContract.Action.DismissDialog)
                },
                onDismissRequest = { onAction(MovieDetailsContract.Action.DismissDialog) })
        }

        if (state.existInPausedDownload) {
            VidzyCommonDialog(
                size = VidzyDialogSize.Small,
                description = stringResource(R.string.single_activity_is_downloading_description),
                confirmButtonText = stringResource(R.string.button_confirm_text),
                deniedButtonText = stringResource(R.string.button_cancel_text),
                onConfirmClick = {
                    onAction(MovieDetailsContract.Action.ResumeDownloadVideo)
                    onAction(MovieDetailsContract.Action.DismissDialog)
                },
                onDeniedClick = { onAction(MovieDetailsContract.Action.DismissDialog) },
                onDismissRequest = { onAction(MovieDetailsContract.Action.DismissDialog) })
        }

        if (state.existInDownloading) {
            VidzyCommonDialog(
                size = VidzyDialogSize.Small,
                description = stringResource(R.string.single_activity_is_paused_description),
                confirmButtonText = stringResource(R.string.button_confirm_text),
                deniedButtonText = stringResource(R.string.button_cancel_text),
                onConfirmClick = {
                    onAction(MovieDetailsContract.Action.PauseDownloadVideo)
                    onAction(MovieDetailsContract.Action.DismissDialog)
                },
                onDeniedClick = { onAction(MovieDetailsContract.Action.DismissDialog) },
                onDismissRequest = { onAction(MovieDetailsContract.Action.DismissDialog) })
        }

        if (state.needDownloadPremiumService) {
            VidzyCommonDialog(
                size = VidzyDialogSize.Small,
                title = stringResource(R.string.dialog_need_premium_tittle_download),
                description = stringResource(R.string.dialog_need_premium_description_download),
                confirmButtonText = stringResource(R.string.button_confirm_text),
                deniedButtonText = stringResource(R.string.button_cancel_text),
                onConfirmClick = {
                    onAction(MovieDetailsContract.Action.ShowSubscription)
                    onAction(MovieDetailsContract.Action.DismissDialog)
                },
                onDeniedClick = { onAction(MovieDetailsContract.Action.DismissDialog) },
                onDismissRequest = { onAction(MovieDetailsContract.Action.DismissDialog) })
        }

        if (state.needDownloadConformation) {
            VidzyCommonDialog(
                size = VidzyDialogSize.Small,
                description = stringResource(R.string.single_do_you_want_to_download),
                confirmButtonText = stringResource(R.string.button_confirm_text),
                deniedButtonText = stringResource(R.string.button_cancel_text),
                onConfirmClick = {
                    onAction(MovieDetailsContract.Action.DismissDialog)
                    onAction(MovieDetailsContract.Action.StartDownload)
                },
                onDeniedClick = { onAction(MovieDetailsContract.Action.DismissDialog) },
                onDismissRequest = { onAction(MovieDetailsContract.Action.DismissDialog) })
        }
    }
}

@Preview
@Composable
private fun MovieDetailsScreenPreview() {
    ProvideVidzyTheme {
        MovieDetailsScreen(
            state = MovieDetailsContract.State(), onAction = {})
    }
}

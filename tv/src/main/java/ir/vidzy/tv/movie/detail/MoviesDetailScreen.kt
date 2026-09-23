package ir.vidzy.tv.movie.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.component.FilmDetail
import ir.vidzy.tv.common.component.HeaderBanner
import ir.vidzy.tv.common.component.MainBackground
import ir.vidzy.tv.common.component.dialogs.ConfirmationDialog
import ir.vidzy.tv.common.component.dialogs.EmptyState
import ir.vidzy.tv.common.component.dialogs.NoInternetDialog
import ir.vidzy.tv.common.component.dialogs.ServerErrorDialog
import ir.vidzy.tv.common.component.loading.Loading
import ir.vidzy.tv.common.navigation.Screen
import ir.vidzy.tv.common.util.LocalNavigation
import ir.vidzy.tv.common.util.LocalToast
import ir.vidzy.tv.common.util.SingleEventEffect
import ir.vidzy.tv.movie.detail.component.SuggestedFilm

@Composable
fun MoviesDetailScreen(filmId: Long) {
    val viewModel = hiltViewModel<MoviesDetailViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val navigation = LocalNavigation.current
    val toast = LocalToast.current

    LaunchedEffect(Unit) { viewModel.setVideoId(filmId) }

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        when (event) {
            MoviesDetailViewModel.Event.NotLoggedIn ->
                navigation.navigate(Screen.NeedLoginDialog.route)

            is MoviesDetailViewModel.Event.Toast -> toast.showToast(event.message)
            MoviesDetailViewModel.Event.NavigateToDownload ->
                navigation.navigate(Screen.Downloads.route)
        }
    }

    LaunchedEffect(state.isPermitToDownload) {
        if (!state.isPermitToDownload) return@LaunchedEffect
        viewModel.clearIsPermitToDownload()
    }

    MoviesDetailScreenContent(
        state = state,
        onBackPress = { navigation.popBackStack() },
        onVideoPlay = {
            state.video?.let { navigation.navigate(Screen.VideoPlayer.withArg(it.entityId, false)) }
        },
        onFavoriteClick = viewModel::switchFavStatus,
        onItemClick = viewModel::setVideoId,
        onDismiss = viewModel::onLaunch,
        onRetry = viewModel::onLaunch,
        onDownloadClick = viewModel::showDownloadDialog,
        onConfirmDownload = viewModel::handleClickOnDownloadButton,
        onDeniedDownload = viewModel::hidesDownloadDialog,
        onContinueDownload = viewModel::resumeDownload,
        onStopDownload = viewModel::pauseDownload,
    )
}

@Composable
fun MoviesDetailScreenContent(
    state: MoviesDetailViewModel.State,
    onBackPress: () -> Unit,
    onVideoPlay: () -> Unit,
    onFavoriteClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onItemClick: (Long) -> Unit,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    onConfirmDownload: () -> Unit,
    onDeniedDownload: () -> Unit,
    onContinueDownload: () -> Unit,
    onStopDownload: () -> Unit,
) {
    MainBackground {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HeaderBanner(
                banner = state.video?.desktopCover,
                isBackPressVisible = true,
                isShowFilmVisible = true,
                isShowPreviewFilmVisible = false,
                onBackPress = onBackPress,
                onWhiteButtonClicked = {},
                onPurpleButtonClicked = onVideoPlay,
            )
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 14.dp),
                horizontalAlignment = AbsoluteAlignment.Right,
                verticalArrangement = Arrangement.Top,
            ) {
                if (!state.isLoading)
                    state.detail?.let {
                        FilmDetail(
                            detail = it,
                            modifier = Modifier.padding(start = 50.dp, end = 54.dp),
                            isDownloadButtonVisible = !state.isVideoDownloaded,
                            onDownloadClick = onDownloadClick,
                            onFavoriteClick = onFavoriteClick,
                        )
                    }

                if (!state.isLoading && !state.isNoData)
                    SuggestedFilm(relativeVideos = state.relativeVideos, onItemClick = onItemClick)
            }
        }

        if (state.isLoading || state.favoriteState.isLoading) Loading()

        if (state.isNoData) EmptyState()

        if (state.isActivityInfoIsLoading) Loading()

        if (state.isInternetError)
            NoInternetDialog(onDismiss = onDismiss, onDenied = onRetry, onConfirm = onDismiss)

        if (state.isServerError) ServerErrorDialog(onRetry = onRetry, onDismiss = onDismiss)

        if (state.showDownloadDialog)
            ConfirmationDialog(
                image = null,
                title = null,
                description = R.string.single_do_you_want_to_download,
                buttonAcceptText = R.string.button_confirm_text,
                buttonDeniedText = R.string.button_cancel_text,
                onConfirm = onConfirmDownload,
                onDenied = onDeniedDownload,
                onDismiss = onDeniedDownload,
            )

        if (state.showExistInDownloadingList)
            ConfirmationDialog(
                image = null,
                title = null,
                description = R.string.single_activity_is_downloading_description,
                buttonAcceptText = R.string.button_confirm_text,
                buttonDeniedText = R.string.button_cancel_text,
                onConfirm = onContinueDownload,
                onDenied = onDeniedDownload,
                onDismiss = onDeniedDownload,
            )

        if (state.showExistInPausedDownloadList)
            ConfirmationDialog(
                image = null,
                title = null,
                description = R.string.single_activity_is_paused_description,
                buttonAcceptText = R.string.button_confirm_text,
                buttonDeniedText = R.string.button_cancel_text,
                onConfirm = onStopDownload,
                onDenied = onDeniedDownload,
                onDismiss = onDeniedDownload,
            )
    }
}

package ir.vidzy.tv.serialMovie.episodeDetail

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
import ir.vidzy.tv.common.component.dialogs.NoInternetDialog
import ir.vidzy.tv.common.component.dialogs.ServerErrorDialog
import ir.vidzy.tv.common.component.loading.Loading
import ir.vidzy.tv.common.component.toast.VidzyToastModel
import ir.vidzy.tv.common.navigation.Screen
import ir.vidzy.tv.common.util.LocalNavigation
import ir.vidzy.tv.common.util.LocalToast
import ir.vidzy.tv.common.util.SingleEventEffect
import ir.vidzy.tv.serialMovie.episodeDetail.SerialEpisodeDetailViewModel.Event.NavigateToDownload
import ir.vidzy.tv.serialMovie.episodeDetail.SerialEpisodeDetailViewModel.Event.NotLoggedIn
import ir.vidzy.tv.serialMovie.episodeDetail.SerialEpisodeDetailViewModel.Event.Toast
import ir.vidzy.tv.serialMovie.episodeDetail.component.OtherEpisodeList

@Composable
fun SerialEpisodeDetailScreen(id: Long) {
    val viewModel = hiltViewModel<SerialEpisodeDetailViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val navigation = LocalNavigation.current
    val toast = LocalToast.current

    LaunchedEffect(Unit) { viewModel.setSeasonId(id) }

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        when (event) {
            NavigateToDownload -> navigation.navigate(Screen.Downloads.route)
            NotLoggedIn -> navigation.navigate(Screen.NeedLoginDialog.route)
            is Toast -> toast.showToast(event.message)
        }
    }

    LaunchedEffect(state.isPermitToDownload) {
        if (!state.isPermitToDownload) return@LaunchedEffect
        viewModel.clearIsPermitToDownload()
    }

    SerialEpisodeDetailScreenComponent(
        state = state,
        onBackPress = { navigation.popBackStack() },
        onPlayVideo = {
            state.detail?.let {
                if (it.entityId != id)
                    navigation.navigate(Screen.VideoPlayer.withArg(it.entityId, false))
                else
                    navigation.navigate(
                        Screen.VideoPlayer.withArg(state.videosList[0].videoId, false)
                    )
            }
        },
        onItemClick = viewModel::setSelectedEpisodeId,
        onFavoriteClick = viewModel::switchFavStatus,
        onDismiss = viewModel::onLaunch,
        onRetry = viewModel::onLaunch,
        onDownloadClick = {
            state.detail?.let {
                if (it.entityId == id) {
                    toast.showToast(
                        VidzyToastModel(textRes = R.string.single_download_start_condition)
                    )
                    return@SerialEpisodeDetailScreenComponent
                }
            }
            viewModel.showDownloadDialog()
        },
        onConfirmDownload = viewModel::handleClickOnDownloadButton,
        onDeniedDownload = viewModel::hidesDownloadDialog,
        onContinueDownload = viewModel::resumeDownload,
        onStopDownload = viewModel::pauseDownload,
    )
}

@Composable
fun SerialEpisodeDetailScreenComponent(
    state: SerialEpisodeDetailViewModel.State,
    onBackPress: () -> Unit,
    onPlayVideo: () -> Unit,
    onItemClick: (Long) -> Unit,
    onFavoriteClick: () -> Unit,
    onDownloadClick: () -> Unit,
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
                banner = state.banner,
                isBackPressVisible = true,
                isShowPreviewFilmVisible = false,
                isShowFilmVisible = true,
                onBackPress = onBackPress,
                onWhiteButtonClicked = {},
                onPurpleButtonClicked = onPlayVideo,
            )

            if (!state.isLoading)
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 14.dp),
                    horizontalAlignment = AbsoluteAlignment.Right,
                    verticalArrangement = Arrangement.Top,
                ) {
                    state.detail?.let { detail ->
                        FilmDetail(
                            detail = detail,
                            modifier = Modifier.padding(start = 50.dp, end = 54.dp),
                            isDownloadButtonVisible = !state.isVideoDownloaded,
                            onDownloadClick = onDownloadClick,
                            onFavoriteClick = onFavoriteClick,
                        )
                    }

                    if (!state.isNoData)
                        OtherEpisodeList(episodeList = state.videosList, onItemClick = onItemClick)
                }
        }

        if (state.isLoading) Loading()

        if (state.isInternetError)
            NoInternetDialog(onDismiss = onDismiss, onDenied = onDismiss, onConfirm = onRetry)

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

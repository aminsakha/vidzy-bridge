package ir.vidzy.tv.movie

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.component.FilmDetail
import ir.vidzy.tv.coreUi.component.HeaderBanner
import ir.vidzy.tv.coreUi.component.MainBackground
import ir.vidzy.tv.coreUi.component.VideoDetailItemList
import ir.vidzy.tv.coreUi.component.dialogs.ConfirmationDialog
import ir.vidzy.tv.coreUi.component.dialogs.EmptyState
import ir.vidzy.tv.coreUi.component.dialogs.NoInternetDialog
import ir.vidzy.tv.coreUi.component.dialogs.ServerErrorDialog
import ir.vidzy.tv.coreUi.component.model.toVideoItemModel
import ir.vidzy.tv.coreUi.ext.Loading
import ir.vidzy.tv.coreUi.ext.PagingTvLazyRow
import ir.vidzy.tv.coreUi.ext.VideoItemLoadingShimmer
import ir.vidzy.tv.coreUi.model.FilmDetailModel
import ir.vidzy.tv.coreUi.model.VideoModel
import ir.vidzy.tv.coreUi.navigation.Screen
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.LocalNavigation
import ir.vidzy.tv.coreUi.theme.LocalToast
import ir.vidzy.tv.coreUi.util.SingleEventEffect
import ir.vidzy.tv.movie.MoviesDetailViewModel.Event.NotLoggedIn
import ir.vidzy.tv.movie.MoviesDetailViewModel.Event.Toast
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
fun MoviesDetailScreen(filmId: Long) {
    val viewModel = hiltViewModel<MoviesDetailViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val navigation = LocalNavigation.current
    val toast = LocalToast.current
    val context = LocalContext.current

    val requestNotificationPermissionLauncher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.RequestPermission()) {
            isGranted ->
            if (isGranted) {
                viewModel.showDownloadDialog()
                return@rememberLauncherForActivityResult
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val intent =
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                context.startActivity(intent)
            }
        }

    LaunchedEffect(Unit) { viewModel.setVideoId(filmId) }

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        when (event) {
            NotLoggedIn -> navigation.navigate(Screen.NeedLoginDialog.route)
            is Toast -> toast.showToast(event.message)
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
        onDownloadClick = {
            // check android 13+ notification
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS,
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    requestNotificationPermissionLauncher.launch(
                        Manifest.permission.POST_NOTIFICATIONS
                    )
                    return@MoviesDetailScreenContent
                } else {
                    viewModel.showDownloadDialog()
                }
            }
        },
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
                banner = state.video?.image,
                isBackPressVisible = true,
                isShowFilmVisible = true,
                isShowPreviewFilmVisible = false,
                onBackPress = onBackPress,
                onWhiteButtonClicked = {},
                onPurpleButtonClicked = onVideoPlay,
            )

            if (!state.isNoData)
                DetailSuggestedFilm(
                    state.relativeVideos,
                    state.detail,
                    state.isVideoDownloaded,
                    onFavoriteClick = onFavoriteClick,
                    onItemClick = onItemClick,
                    onDownloadClick = onDownloadClick,
                )

            state.isNoData.EmptyState()
        }

        (state.favoriteState.isLoading ||
                state.registerVideoState.isLoading ||
                state.videoState.isLoading)
            .Loading()

        state.isActivityInfoIsLoading.Loading()

        state.isInternetError.NoInternetDialog(
            onDismiss = onDismiss,
            onDenied = onRetry,
            onConfirm = onDismiss,
        )

        state.isServerError.ServerErrorDialog(onRetry = onRetry, onDismiss = onDismiss)

        ConfirmationDialog(
            showDialog = state.showDownloadDialog,
            image = null,
            title = null,
            description = R.string.single_do_you_want_to_download,
            buttonAcceptText = R.string.button_confirm_text,
            buttonDeniedText = R.string.button_cancel_text,
            onConfirm = onConfirmDownload,
            onDenied = onDeniedDownload,
            onDismiss = onDeniedDownload,
        )

        ConfirmationDialog(
            showDialog = state.showExistInDownloadingList,
            image = null,
            title = null,
            description = R.string.single_activity_is_downloading_description,
            buttonAcceptText = R.string.button_confirm_text,
            buttonDeniedText = R.string.button_cancel_text,
            onConfirm = onContinueDownload,
            onDenied = onDeniedDownload,
            onDismiss = onDeniedDownload,
        )

        ConfirmationDialog(
            showDialog = state.showExistInPausedDownloadList,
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

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun DetailSuggestedFilm(
    relativeVideos: MutableStateFlow<PagingData<VideoModel>>,
    detail: FilmDetailModel?,
    isVideoDownloaded: Boolean,
    onFavoriteClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onItemClick: (Long) -> Unit,
) {

    val pagingData = relativeVideos.collectAsLazyPagingItems()
    var isNoData by remember { mutableStateOf(false) }

    Column(
        modifier =
            Modifier.fillMaxSize().padding(vertical = 14.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = AbsoluteAlignment.Right,
        verticalArrangement = Arrangement.Top,
    ) {
        detail?.let {
            FilmDetail(
                detail = it,
                modifier = Modifier.padding(start = 50.dp, end = 54.dp),
                isDownloadButtonVisible = !isVideoDownloaded,
                onDownloadClick = onDownloadClick,
                onFavoriteClick = onFavoriteClick,
            )
        }

        if (!isNoData) {
            Text(
                text = stringResource(R.string.movie_detail_suggested_film_text),
                style = AppTextStyles.textWhiteBold,
                modifier = Modifier.padding(top = 18.dp, start = 50.dp),
            )

            pagingData.PagingTvLazyRow(
                item = { serial, index, dataSize ->
                    VideoDetailItemList(
                        data = serial.toVideoItemModel(),
                        index = index,
                        dataSize = dataSize,
                        onFocusedItem = {},
                        onItemClick = onItemClick,
                    )
                },
                itemShimmer = { VideoItemLoadingShimmer() },
                errorItem = {
                    isNoData = true
                    //                    LoadMoreItemError { pagingData.retry() }
                },
                fullPageError = { error ->
                    isNoData = true
                    //                    error.HandlePagingScreenError(pagingData)
                },
            )
        }
    }
}

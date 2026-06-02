package ir.vidzy.tv.serialMovie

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.component.FilmDetail
import ir.vidzy.tv.coreUi.component.HeaderBanner
import ir.vidzy.tv.coreUi.component.MainBackground
import ir.vidzy.tv.coreUi.component.VideoDetailItemList
import ir.vidzy.tv.coreUi.component.dialogs.ConfirmationDialog
import ir.vidzy.tv.coreUi.component.dialogs.NoInternetDialog
import ir.vidzy.tv.coreUi.component.dialogs.ServerErrorDialog
import ir.vidzy.tv.coreUi.component.model.VideoItemModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastModel
import ir.vidzy.tv.coreUi.ext.Loading
import ir.vidzy.tv.coreUi.model.FilmDetailModel
import ir.vidzy.tv.coreUi.navigation.Screen
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.LocalNavigation
import ir.vidzy.tv.coreUi.theme.LocalToast
import ir.vidzy.tv.coreUi.util.SingleEventEffect
import ir.vidzy.tv.serialMovie.SerialEpisodeDetailViewModel.Event.NavigateToDownload
import ir.vidzy.tv.serialMovie.SerialEpisodeDetailViewModel.Event.NotLoggedIn
import ir.vidzy.tv.serialMovie.SerialEpisodeDetailViewModel.Event.Toast

@Composable
fun SerialEpisodeDetailScreen(id: Long) {
    val viewModel = hiltViewModel<SerialEpisodeDetailViewModel>()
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
                        KidzyToastModel(textRes = R.string.single_download_start_condition)
                    )
                    return@SerialEpisodeDetailScreenComponent
                }
            }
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
                    return@SerialEpisodeDetailScreenComponent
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
            if (!state.isNoData) {
                if (state.videosList.isNotEmpty())
                    HeaderBanner(
                        banner = state.banner,
                        isBackPressVisible = true,
                        isShowPreviewFilmVisible = false,
                        isShowFilmVisible = true,
                        onBackPress = onBackPress,
                        onWhiteButtonClicked = {},
                        onPurpleButtonClicked = onPlayVideo,
                    )

                state.detail?.let { detail ->
                    SerialEpisodeDetailList(
                        isNoData = state.isNoData,
                        detail = detail,
                        episodeList = state.videosList,
                        isVideoDownloaded = state.isVideoDownloaded,
                        onFavoriteClick = onFavoriteClick,
                        onDownloadClick = onDownloadClick,
                        onItemClick = onItemClick,
                    )
                }
            }
        }

        (state.videosListState.isLoading || state.videosState.isLoading).Loading()

        state.isInternetError.NoInternetDialog(
            onDismiss = onDismiss,
            onDenied = onDismiss,
            onConfirm = onRetry,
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
fun SerialEpisodeDetailList(
    isNoData: Boolean,
    detail: FilmDetailModel,
    episodeList: List<VideoItemModel>,
    isVideoDownloaded: Boolean,
    onDownloadClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onItemClick: (Long) -> Unit,
) {

    Column(
        modifier =
            Modifier.fillMaxSize().padding(vertical = 14.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = AbsoluteAlignment.Right,
        verticalArrangement = Arrangement.Top,
    ) {
        FilmDetail(
            detail = detail,
            modifier = Modifier.padding(start = 50.dp, end = 54.dp),
            isDownloadButtonVisible = !isVideoDownloaded,
            onDownloadClick = onDownloadClick,
            onFavoriteClick = onFavoriteClick,
        )

        if (!isNoData) {
            Text(
                text = stringResource(R.string.serial_detail_other_episode_text),
                style = AppTextStyles.textWhiteBold,
                modifier = Modifier.padding(top = 18.dp, start = 50.dp),
            )

            LazyRow(Modifier.fillMaxWidth().padding(bottom = 12.dp, top = 4.dp)) {
                items(episodeList.size) {
                    VideoDetailItemList(
                        data = episodeList[it],
                        index = it,
                        dataSize = episodeList.size,
                        onFocusedItem = {},
                        onItemClick = onItemClick,
                    )
                }
            }
        }
    }
}

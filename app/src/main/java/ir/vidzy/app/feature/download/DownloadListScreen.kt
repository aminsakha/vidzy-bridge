package ir.vidzy.app.feature.download

import androidx.annotation.OptIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import ir.kidzyland.core.ui.components.dialog.VidzyCommonDialog
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.download.component.DownloadEmptyList
import ir.vidzy.app.feature.download.component.DownloadVideoItem
import ir.vidzy.app.feature.player.PlayVideoActivity

@OptIn(UnstableApi::class)
@Composable
fun DownloadListScreenRoot(
    viewModel: DownloadsListViewModel = hiltViewModel(),
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    LaunchedEffect(Unit) {
        onAction(DownloadListContract.Action.GetAllDownloads)
    }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            is DownloadListContract.Effect.NavigateOfflineVideoScreen -> {
                PlayVideoActivity.showOfflineVideo(context, effect.video)
            }

            is DownloadListContract.Effect.ShowMessage -> onShowMessage(
                effect.message.asString(
                    context
                )
            )
        }
    }

    DownloadListScreen(
        state = state,
        onAction = onAction
    )
}

@Composable
private fun DownloadListScreen(
    state: DownloadListContract.State,
    onAction: (DownloadListContract.Action) -> Unit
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

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding =
                PaddingValues(
                    start = 16.dp,
                    top = 16.dp,
                    end = 16.dp,
                    bottom = dimensionResource(R.dimen.main_bottom_navigation_content_padding),
                ),
        ) {
            items(state.videosList.size) {
                DownloadVideoItem(
                    data = state.videosList[it],
                    onPause = { video ->
                        onAction(DownloadListContract.Action.PauseDownloadVideo(video))
                    },
                    onResume = { video ->
                        onAction(DownloadListContract.Action.ResumeDownloadVideo(video))
                    },
                    onRetry = { video ->
                        onAction(DownloadListContract.Action.ResumeDownloadVideo(video))
                    },
                    onRemove = { video ->
                        onAction(DownloadListContract.Action.ShowRemoveDialog(video))
                    },
                    onItemClick = { video ->
                        onAction(
                            DownloadListContract.Action.OpenDownloadedVideo(
                                video.videoId,
                                video
                            )
                        )
                    }
                )
            }
        }

        if (state.isEmptyList) {
            DownloadEmptyList(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .align(Alignment.Center)
            )
        }

        if (state.showRemoveDialog) {
            VidzyCommonDialog(
                title = stringResource(R.string.activity_download_remove_video),
                confirmButtonText = stringResource(R.string.button_confirm_text),
                deniedButtonText = stringResource(R.string.button_cancel_text),
                onConfirmClick = { onAction(DownloadListContract.Action.RemoveDownloadVideo(state.videoToRemove)) },
                onDeniedClick = { onAction(DownloadListContract.Action.HideRemoveDialog) },
                onDismissRequest = { onAction(DownloadListContract.Action.HideRemoveDialog) }
            )
        }
    }
}

@Preview
@Composable
private fun DownloadListScreenPreview() {
    ProvideVidzyTheme {
        DownloadListScreen(
            DownloadListContract.State()
        ) {}
    }
}

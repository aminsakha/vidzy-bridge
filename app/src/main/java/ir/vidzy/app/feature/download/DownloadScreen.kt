package ir.vidzy.app.feature.download

import androidx.annotation.OptIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.download.component.DownloadEmptyList
import ir.vidzy.app.feature.download.component.DownloadVideoItem
import ir.vidzy.app.view.activity.PlayVideoActivity

@OptIn(UnstableApi::class)
@Composable
fun DownloadScreenRoot() {
    val vm = hiltViewModel<DownloadsListViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val onAction = vm::onAction
    val sideEffect = vm.sideEffect
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        onAction(DownloadContract.Action.GetAllDownloads)
    }

    CollectSideEffect(sideEffect) { effect ->
        when (effect) {
            is DownloadContract.Effect.NavigateOfflineVideoScreen -> {
                PlayVideoActivity.showOfflineVideo(context, effect.video)
            }
        }
    }

    DownloadScreen(
        state = state,
        onAction = onAction
    )
}

@Composable
private fun DownloadScreen(
    state: DownloadContract.State,
    onAction: (DownloadContract.Action) -> Unit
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
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            items(state.videosList.size) {
                DownloadVideoItem(
                    data = state.videosList[it],
                    onPause = { video ->
                        onAction(DownloadContract.Action.PauseDownloadVideo(video))
                    },
                    onResume = { video ->
                        onAction(DownloadContract.Action.ResumeDownloadVideo(video))
                    },
                    onRetry = { video ->
                        onAction(DownloadContract.Action.ResumeDownloadVideo(video))
                    },
                    onRemove = { video ->
                        onAction(DownloadContract.Action.RemoveDownloadVideo(video))
                    },
                    onItemClick = { video ->
                        onAction(DownloadContract.Action.OpenDownloadedVideo(video.videoId, video))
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
    }
}

@Preview
@Composable
private fun DownloadScreenPreview() {
    ProvideVidzyTheme {
        DownloadScreen(
            DownloadContract.State()
        ) {}
    }
}

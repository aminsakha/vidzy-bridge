package ir.vidzy.app.feature.videoslist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.feature.videoslist.model.VideoListType

@Composable
fun VideosListScreenRoot(
    type: VideoListType,
    name: String?,
    id: Long?,
    tags: List<String>?,
    onNavigateBack: () -> Unit
) {
    val vm = hiltViewModel<VideosListViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val onAction = vm::onAction
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        if (type == VideoListType.TGA && tags.isNullOrEmpty()) {
            onNavigateBack()
            return@LaunchedEffect
        }
        if (type == VideoListType.CHARACTER && name.isNullOrEmpty()) {
            onNavigateBack()
            return@LaunchedEffect
        }
        onAction(
            VideosListContract.Action.OnLaunch(
                type = type,
                name = name ?: "",
                id = id ?: 0,
                tags = tags ?: emptyList()
            )
        )
    }

    CollectSideEffect(vm.sideEffect) {

    }

    VideosListScreen(
        state = state,
        onAction = onAction
    )
}

@Composable
private fun VideosListScreen(
    state: VideosListContract.State,
    onAction: (VideosListContract.Action) -> Unit
) {

}

@Preview
@Composable
private fun VideosListScreenPreview() {
    ProvideVidzyTheme {
        VideosListScreen(
            state = VideosListContract.State(),
            onAction = {}
        )
    }
}

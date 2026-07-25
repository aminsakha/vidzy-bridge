package ir.vidzy.app.feature.videoslist

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.appbar.VidzyAppBar
import ir.kidzyland.core.ui.components.dialog.LoginDialog
import ir.kidzyland.core.ui.components.other.EmptyStateType
import ir.kidzyland.core.ui.components.other.VidzyEmptyState
import ir.kidzyland.core.ui.components.progress.VidzyLoadingOverlay
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.download.model.DownloadUiModel
import ir.vidzy.app.feature.movies.SingleMoviesActivity
import ir.vidzy.app.feature.serial.SerialActivity
import ir.vidzy.app.feature.videoslist.VideoListActivity.Companion.showSeasonActivity
import ir.vidzy.app.feature.videoslist.component.VideoListEmptyList
import ir.vidzy.app.feature.videoslist.component.VideoListItem
import ir.vidzy.app.feature.videoslist.model.VideoListType
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.view.activity.LoginActivity
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.domain.model.ProductType
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

@Composable
fun VideoListScreenRoot(
    type: VideoListType,
    name: String?,
    id: Long?,
    tags: List<String>?,
    onNavigateBack: () -> Unit
) {
    val vm = hiltViewModel<VideoListViewModel>()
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
            VideoListContract.Action.OnLaunch(
                type = type,
                name = name ?: "",
                id = id ?: 0,
                tags = tags ?: emptyList()
            )
        )
    }

    CollectSideEffect(vm.sideEffect) { effect ->
        when (effect) {
            is VideoListContract.Effect.ShowError ->
                Toaster.error(context, effect.message.asString(context))

            is VideoListContract.Effect.NavigateToSerial ->
                SerialActivity.showSerial(context, effect.entityId, SourceScreens.FILM_LIST)

            is VideoListContract.Effect.NavigateToSeason ->
                showSeasonActivity(context, effect.video.entityId, effect.video.title)

            is VideoListContract.Effect.NavigateToSingleVideo ->
                SingleMoviesActivity.showVideo(
                    context,
                    effect.video.entityId,
                    SourceScreens.FILM_LIST
                )

            VideoListContract.Effect.NavigateToBack -> onNavigateBack()
            VideoListContract.Effect.NavigateToLogin ->
                context.startActivity(Intent(context, LoginActivity::class.java))
        }
    }

    VideoListScreen(
        state = state,
        onAction = onAction
    )
}

@Composable
private fun VideoListScreen(
    state: VideoListContract.State,
    onAction: (VideoListContract.Action) -> Unit
) {

    val gridState = rememberLazyGridState()

    LaunchedEffect(gridState) {
        snapshotFlow {
            val layoutInfo = gridState.layoutInfo
            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalItems = layoutInfo.totalItemsCount

            lastVisibleItem >= totalItems - 5
        }.distinctUntilChanged()
            .filter { it }
            .collect { onAction(VideoListContract.Action.OnPaginate) }
    }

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
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
                .padding(vertical = 6.dp)
        ) {
            VidzyAppBar(
                title = appBarTitle(type = state.screenType, title = state.name, tags = state.tags),
                onBackClick = { onAction(VideoListContract.Action.OnBackClicked) }
            )

            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize(),
                contentPadding = PaddingValues(vertical = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(state.videoList.size) {
                    VideoListItem(
                        data = state.videoList[it],
                        onItemClick = { data ->
                            onAction(
                                VideoListContract.Action.OnItemClicked(
                                    data
                                )
                            )
                        }
                    )
                }
            }
        }

        if (state.isEmptyList) {
            VideoListEmptyList(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .align(Alignment.Center)
            )
        }

        if (state.showNoInternet) {
            VidzyEmptyState(
                modifier = Modifier.align(Alignment.Center),
                type = EmptyStateType.INTERNET,
                onRetryClick = { onAction(VideoListContract.Action.OnRetry) }
            )
        }

        if (state.showServerError) {
            VidzyEmptyState(
                modifier = Modifier.align(Alignment.Center),
                type = EmptyStateType.SERVER,
                onRetryClick = { onAction(VideoListContract.Action.OnRetry) }
            )
        }

        if (state.showLoginDialog) {
            LoginDialog(
                onLoginClick = { onAction(VideoListContract.Action.OnLoginClicked) },
                onDismissRequest = { onAction(VideoListContract.Action.DismissDialogs) }
            )
        }

        if (state.isLoading) {
            VidzyLoadingOverlay()
        }
    }
}

@Composable
private fun appBarTitle(type: VideoListType, title: String, tags: List<String>): String =
    when (type) {
        VideoListType.CHARACTER -> stringResource(R.string.page_title_character_name, title)
        VideoListType.TGA -> tags.joinToString(",")
        VideoListType.SEASON -> title
        else -> ""
    }

@Preview(device = "id:pixel_9")
@Composable
private fun VideoListScreenPreview() {
    ProvideVidzyTheme {
        VideoListScreen(
            state = VideoListContract.State(
                videoList = kotlinx.collections.immutable.immutableListOf(
                    VideoUiModel(
                        0, 0, ProductType.Film, "تام و جری", "", "", false, 0, 0, "",
                        DownloadUiModel(0, "", null, 0, 0)
                    ),
                    VideoUiModel(
                        0, 0, ProductType.Film, "تام و جری", "", "", false, 0, 0, "",
                        DownloadUiModel(0, "", null, 0, 0)
                    ),
                    VideoUiModel(
                        0, 0, ProductType.Film, "تام و جری", "", "", false, 0, 0, "",
                        DownloadUiModel(0, "", null, 0, 0)
                    ),
                    VideoUiModel(
                        0, 0, ProductType.Film, "تام و جری", "", "", false, 0, 0, "",
                        DownloadUiModel(0, "", null, 0, 0)
                    ),
                    VideoUiModel(
                        0, 0, ProductType.Film, "تام و جری", "", "", false, 0, 0, "",
                        DownloadUiModel(0, "", null, 0, 0)
                    )
                )
            ),
            onAction = {}
        )
    }
}

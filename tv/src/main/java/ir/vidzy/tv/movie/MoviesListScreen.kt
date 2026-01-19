package ir.vidzy.tv.movie

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import ir.vidzy.tv.coreUi.component.HeaderBannersSlider
import ir.vidzy.tv.coreUi.component.LoadMoreItemError
import ir.vidzy.tv.coreUi.component.MainBackground
import ir.vidzy.tv.coreUi.component.VideoItemList
import ir.vidzy.tv.coreUi.component.model.toVideoItemModel
import ir.vidzy.tv.coreUi.ext.HandlePagingScreenError
import ir.vidzy.tv.coreUi.ext.PagingTvLazyVerticalGrid
import ir.vidzy.tv.coreUi.ext.VideoItemLoadingShimmer
import ir.vidzy.tv.coreUi.model.VideoModel
import ir.vidzy.tv.coreUi.navigation.Screen
import ir.vidzy.tv.coreUi.theme.LocalNavigation
import ir.vidzy.tv.coreUi.theme.LocalToast
import ir.vidzy.tv.coreUi.util.SingleEventEffect
import ir.vidzy.tv.movie.MoviesListViewModel.Event
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
fun MoviesListScreen() {
    val viewModel = hiltViewModel<MoviesListViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val navigation = LocalNavigation.current
    val toast = LocalToast.current

    LaunchedEffect(Unit) {
        viewModel.onLaunch()
    }

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        if (event is Event.Toast)
            toast.showToast(event.message)
    }

    MoviesListScreenContent(
        state = state,
        onItemClick = { id ->
            navigation.navigate(
                Screen.MoviesDetail.withArg(id)
            )
        }
    )
}

@Composable
fun MoviesListScreenContent(
    state: MoviesListViewModel.State,
    onItemClick: (Long) -> Unit
) {
    MainBackground {

        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            HeaderBannersSlider(state.banner)

            MoviesFilmList(
                data = state.movies,
                onItemClick = onItemClick
            )
        }
    }
}

@Composable
fun MoviesFilmList(data: MutableStateFlow<PagingData<VideoModel>>, onItemClick: (Long) -> Unit) {

    val pagingData = data.collectAsLazyPagingItems()

    pagingData.PagingTvLazyVerticalGrid(
        item = { item, index, _ ->
            VideoItemList(
                data = item.toVideoItemModel(),
                index = index,
                startPadding = 6,
                endPadding = 3,
                dataSize = pagingData.itemCount,
                onFocusedItem = {},
                onItemClick = { id, _, _ ->
                    onItemClick(id)
                }
            )
        },
        itemShimmer = {
            VideoItemLoadingShimmer()
        },
        errorItem = {
            LoadMoreItemError {
                pagingData.retry()
            }
        },
        fullPageError = { error ->
            error.HandlePagingScreenError(pagingData)
        }
    )


}
package ir.vidzy.tv.serialMovie

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import ir.vidzy.tv.coreUi.component.HeaderBanner
import ir.vidzy.tv.coreUi.component.LoadMoreItemError
import ir.vidzy.tv.coreUi.component.MainBackground
import ir.vidzy.tv.coreUi.component.VideoItemList
import ir.vidzy.tv.coreUi.component.model.VideoItemModel
import ir.vidzy.tv.coreUi.component.model.toVideoItemModel
import ir.vidzy.tv.coreUi.ext.HandlePagingScreenError
import ir.vidzy.tv.coreUi.ext.PagingTvLazyVerticalGrid
import ir.vidzy.tv.coreUi.ext.VideoItemLoadingShimmer
import ir.vidzy.tv.coreUi.model.SerialModel
import ir.vidzy.tv.coreUi.navigation.Screen
import ir.vidzy.tv.coreUi.theme.LocalNavigation

@Composable
fun SerialMovieListScreen() {
    val viewModel = hiltViewModel<SerialMovieListViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val navigation = LocalNavigation.current

    SerialMovieListScreenContent(
        state = state,
        onFocusedItem = viewModel::setFocusedItem,
        onItemClick = {
            navigation.navigate(Screen.SerialDetail.withArg(it))
        }
    )

}

@Composable
fun SerialMovieListScreenContent(
    state: SerialMovieListViewModel.State,
    onFocusedItem: (VideoItemModel) -> Unit,
    onItemClick: (Long) -> Unit
) {
    val serial = state.serials.collectAsLazyPagingItems()

    MainBackground {

        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            state.focusedItem?.let {
                HeaderBanner(
                    banner = it.image,
                    onBackPress = {},
                    onPurpleButtonClicked = {},
                    onWhiteButtonClicked = {}
                )
            } ?: run {
                if (serial.itemSnapshotList.items.isNotEmpty())
                    HeaderBanner(
                        banner = serial.itemSnapshotList.items[0].image,
                        onBackPress = {},
                        onPurpleButtonClicked = {},
                        onWhiteButtonClicked = {}
                    )
            }

            SerialFilmList(
                pagingData = serial,
                onFocusedItem = onFocusedItem,
                onItemClick = onItemClick
            )

        }
    }
}

@Composable
fun SerialFilmList(
    pagingData: LazyPagingItems<SerialModel>,
    onFocusedItem: (VideoItemModel) -> Unit,
    onItemClick: (Long) -> Unit
) {

    pagingData.PagingTvLazyVerticalGrid(
        item = { serial, index, dataSize ->
            VideoItemList(
                data = serial.toVideoItemModel(),
                index = index,
                startPadding = 6,
                endPadding = 3,
                dataSize = dataSize,
                onFocusedItem = onFocusedItem,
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



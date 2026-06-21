package ir.vidzy.tv.serialMovie.serialList

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import ir.vidzy.tv.common.component.HeaderBanner
import ir.vidzy.tv.common.component.MainBackground
import ir.vidzy.tv.common.component.model.VideoItemModel
import ir.vidzy.tv.common.navigation.Screen
import ir.vidzy.tv.common.util.LocalNavigation
import ir.vidzy.tv.serialMovie.serialList.component.SerialFilmList

@Composable
fun SerialMovieListScreen() {
    val viewModel = hiltViewModel<SerialMovieListViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val navigation = LocalNavigation.current

    SerialMovieListScreenContent(
        state = state,
        onFocusedItem = viewModel::setFocusedItem,
        onItemClick = { navigation.navigate(Screen.SerialDetail.withArg(it)) },
    )
}

@Composable
fun SerialMovieListScreenContent(
    state: SerialMovieListViewModel.State,
    onFocusedItem: (VideoItemModel) -> Unit,
    onItemClick: (Long) -> Unit,
) {
    val serial = state.serials.collectAsLazyPagingItems()

    MainBackground {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            state.focusedItem?.let {
                HeaderBanner(
                    banner = it.image,
                    onBackPress = {},
                    onPurpleButtonClicked = {},
                    onWhiteButtonClicked = {},
                )
            }
                ?: run {
                    if (serial.itemSnapshotList.items.isNotEmpty())
                        HeaderBanner(
                            banner = serial.itemSnapshotList.items[0].image,
                            onBackPress = {},
                            onPurpleButtonClicked = {},
                            onWhiteButtonClicked = {},
                        )
                }

            SerialFilmList(
                pagingData = serial,
                onFocusedItem = onFocusedItem,
                onItemClick = onItemClick,
            )
        }
    }
}

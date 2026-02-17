package ir.vidzy.tv.download

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.vidzy.domain.model.ProductType
import ir.vidzy.tv.coreUi.component.MainBackground
import ir.vidzy.tv.coreUi.component.VideoItemList
import ir.vidzy.tv.coreUi.component.dialogs.EmptyState
import ir.vidzy.tv.coreUi.ext.Loading
import ir.vidzy.tv.coreUi.navigation.Screen
import ir.vidzy.tv.coreUi.theme.LocalNavigation
import ir.vidzy.tv.coreUi.theme.LocalToast
import ir.vidzy.tv.coreUi.util.SingleEventEffect

@Composable
fun DownloadListScreen() {
    val vm = hiltViewModel<DownloadListViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val toast = LocalToast.current
    val navigation = LocalNavigation.current

    LaunchedEffect(Unit) {
        vm.onLaunched()
    }

    SingleEventEffect(sideEffectFlow = vm.events) { event ->
        when (event) {
            is DownloadListViewModel.Event.Toast ->
                toast.showToast(event.message)

            is DownloadListViewModel.Event.NavigateToMoviesDetailScreen ->
                navigation.navigate(Screen.MoviesDetail.withArg(event.id))

            is DownloadListViewModel.Event.NavigateToSerialDetailScreen ->
                navigation.navigate(Screen.SerialDetail.withArg(event.id))

            is DownloadListViewModel.Event.NavigateToSeasonDetailScreen ->
                navigation.navigate(Screen.SerialEpisodeDetail.withArg(event.id))
        }
    }

    DownloadListScreenContent(
        state = state,
        onItemClick = vm::navigateToSingleScreen
    )

}

@Composable
fun DownloadListScreenContent(
    state: DownloadListViewModel.State,
    onItemClick: (Long, ProductType) -> Unit
) {
    val downloadList = state.downloadList

    MainBackground {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(200.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            items(downloadList.size) { index ->
                VideoItemList(
                    data = downloadList[index],
                    index = index,
                    dataSize = downloadList.size,
                    onFocusedItem = {},
                    onItemClick = { id, type, _ ->
                        onItemClick(id, type)
                    }
                )
            }
        }

        downloadList.isEmpty().EmptyState()
        state.loading.Loading()
    }

}
package ir.vidzy.tv.moviesList

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import ir.vidzy.domain.model.ProductType
import ir.vidzy.tv.common.component.LoadMoreItemError
import ir.vidzy.tv.common.component.MainBackground
import ir.vidzy.tv.common.component.VideoItemList
import ir.vidzy.tv.common.component.loading.VideoItemLoadingShimmer
import ir.vidzy.tv.common.ext.HandlePagingScreenError
import ir.vidzy.tv.common.ext.PagingTvLazyVerticalGrid
import ir.vidzy.tv.common.navigation.Screen
import ir.vidzy.tv.common.util.LocalNavigation

@Composable
fun MoviesListByTagScreen(tags: List<String>) {
    val vm = hiltViewModel<MoviesListByTagViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val navigation = LocalNavigation.current

    LaunchedEffect(Unit) { vm.setTagList(tags) }

    MoviesListByTagContent(
        state = state,
        onItemFilmClick = { id -> navigation.navigate(Screen.MoviesDetail.withArg(id)) },
        onItemSerialClick = { id -> navigation.navigate(Screen.SerialDetail.withArg(id)) },
        onItemCharacterClick = { title ->
            navigation.navigate(Screen.CharacterMoviesList.withArg(title))
        },
    )
}

@Composable
fun MoviesListByTagContent(
    state: MoviesListByTagViewModel.State,
    onItemFilmClick: (Long) -> Unit,
    onItemSerialClick: (Long) -> Unit,
    onItemCharacterClick: (String) -> Unit,
) {

    val pagingData = state.videoListByTag.collectAsLazyPagingItems()

    MainBackground {
        pagingData.PagingTvLazyVerticalGrid(
            item = { serial, index, dataSize ->
                VideoItemList(
                    data = serial,
                    index = index,
                    startPadding = 6,
                    endPadding = 3,
                    dataSize = dataSize,
                    onFocusedItem = {},
                    onItemClick = { id, type, title ->
                        when (type) {
                            ProductType.Serial -> onItemSerialClick(id)
                            ProductType.Character -> onItemCharacterClick(title)
                            else -> onItemFilmClick(id)
                        }
                    },
                )
            },
            itemShimmer = { VideoItemLoadingShimmer() },
            errorItem = { LoadMoreItemError { pagingData.retry() } },
            fullPageError = { error -> error.HandlePagingScreenError(pagingData) },
        )
    }
}

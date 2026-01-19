package ir.vidzy.tv.characterList

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.paging.compose.collectAsLazyPagingItems
import ir.vidzy.domain.model.ProductType
import ir.vidzy.tv.coreUi.component.LoadMoreItemError
import ir.vidzy.tv.coreUi.component.MainBackground
import ir.vidzy.tv.coreUi.component.VideoItemList
import ir.vidzy.tv.coreUi.ext.HandlePagingScreenError
import ir.vidzy.tv.coreUi.ext.PagingTvLazyVerticalGrid
import ir.vidzy.tv.coreUi.ext.VideoItemLoadingShimmer
import ir.vidzy.tv.coreUi.navigation.Screen
import ir.vidzy.tv.coreUi.theme.LocalNavigation

@Composable
fun CharacterListScreen(charName: String?) {
    val viewModel = hiltViewModel<CharacterListViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle()
    val videoList = state.value.videosList.collectAsLazyPagingItems()
    val navigation = LocalNavigation.current

    LaunchedEffect(Unit) {
        charName?.let {
            viewModel.setCharacterName(it)
        } ?: run {
            navigation.popBackStack()
        }
    }

    MainBackground {

        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            videoList.PagingTvLazyVerticalGrid(
                item = { item, index, _ ->
                    VideoItemList(
                        data = item,
                        index = index,
                        dataSize = videoList.itemCount,
                        onFocusedItem = {},
                        onItemClick = { id, type, _ ->
                            handleDetailRouteByVideoType(
                                id = id,
                                type = type,
                                navigation = navigation
                            )
                        }
                    )
                },
                itemShimmer = {
                    VideoItemLoadingShimmer()
                },
                errorItem = {
                    LoadMoreItemError {
                        videoList.retry()
                    }
                },
                fullPageError = { error ->
                    error.HandlePagingScreenError(videoList)
                }
            )
        }
    }
}

private fun handleDetailRouteByVideoType(
    id: Long,
    type: ProductType,
    navigation: NavHostController
) {
    when (type) {
        ProductType.Episode, ProductType.Season -> navigation.navigate(
            Screen.SerialEpisodeDetail.withArg(
                id
            )
        )

        ProductType.Serial -> navigation.navigate(
            Screen.SerialDetail.withArg(
                id
            )
        )

        else -> navigation.navigate(
            Screen.MoviesDetail.withArg(
                id
            )
        )
    }
}
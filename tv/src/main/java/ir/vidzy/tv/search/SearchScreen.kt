package ir.vidzy.tv.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import ir.vidzy.app.tv.R
import ir.vidzy.domain.model.ProductType
import ir.vidzy.tv.coreUi.component.LoadMoreItemError
import ir.vidzy.tv.coreUi.component.MainBackground
import ir.vidzy.tv.coreUi.component.SearchBar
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
import ir.vidzy.tv.search.SearchViewModel.Event
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
fun SearchScreen(searchText: String?) {
    val viewModel = hiltViewModel<SearchViewModel>()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val navigation = LocalNavigation.current
    val toast = LocalToast.current

    LaunchedEffect(searchText) {
        searchText?.let {
            if (it != "{SEARCH_TEXT_ARG}") viewModel.searchTextHomeRoute(searchText)
        } ?: run {
            navigation.popBackStack()
        }
    }

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        if (event is Event.Toast)
            toast.showToast(event.message)
    }

    SearchScreenContent(
        state = state,
        onChangeValue = viewModel::searchText,
        onSearchClick = viewModel::searchTheWord,
        onItemClick = { id, type ->
            if (type == ProductType.Serial)
                navigation.navigate(Screen.SerialDetail.withArg(id))
            else
                navigation.navigate(Screen.MoviesDetail.withArg(id))
        }
    )
}

@Composable
fun SearchScreenContent(
    state: SearchViewModel.State,
    onChangeValue: (String) -> Unit,
    onSearchClick: () -> Unit,
    onItemClick: (Long, ProductType) -> Unit
) {
    MainBackground {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(
                modifier = Modifier.height(32.dp)
            )

            SearchBar(
                value = state.searchText,
                hint = stringResource(R.string.search_bar_hint_text),
                onChangeValue = onChangeValue,
                onSearchClicked = onSearchClick
            )

            SearchFilmList(
                data = state.videoList,
                onItemClick = onItemClick
            )
        }
    }
}

@Composable
fun SearchFilmList(
    data: MutableStateFlow<PagingData<VideoModel>>,
    onItemClick: (Long, ProductType) -> Unit
) {

    val pagingData = data.collectAsLazyPagingItems()

    pagingData.PagingTvLazyVerticalGrid(
        item = { item, index, _ ->
            VideoItemList(
                data = item.toVideoItemModel(),
                index = index,
                dataSize = pagingData.itemCount,
                startPadding = 6,
                endPadding = 3,
                onFocusedItem = {},
                onItemClick = { id, type, _ ->
                    onItemClick(id, type)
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
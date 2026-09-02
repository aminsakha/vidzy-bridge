package ir.vidzy.tv.search.component

import androidx.compose.runtime.Composable
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import ir.vidzy.domain.model.ProductType
import ir.vidzy.tv.common.component.LoadMoreItemError
import ir.vidzy.tv.common.component.VideoItemList
import ir.vidzy.tv.common.component.loading.VideoItemLoadingShimmer
import ir.vidzy.tv.common.component.model.toVideoItemModel
import ir.vidzy.tv.common.ext.HandlePagingScreenError
import ir.vidzy.tv.common.ext.PagingTvLazyVerticalGrid
import ir.vidzy.tv.common.model.VideoModel
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
fun SearchFilmList(
    data: MutableStateFlow<PagingData<VideoModel>>,
    onItemClick: (Long, ProductType) -> Unit,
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
                onItemClick = { id, type, _ -> onItemClick(id, type) },
            )
        },
        itemShimmer = { VideoItemLoadingShimmer() },
        errorItem = { LoadMoreItemError { pagingData.retry() } },
        fullPageError = { error -> error.HandlePagingScreenError(pagingData) },
    )
}

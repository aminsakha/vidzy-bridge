package ir.vidzy.tv.serialMovie.serialList.component

import androidx.compose.runtime.Composable
import androidx.paging.compose.LazyPagingItems
import ir.vidzy.tv.common.component.LoadMoreItemError
import ir.vidzy.tv.common.component.VideoItemList
import ir.vidzy.tv.common.component.loading.VideoItemLoadingShimmer
import ir.vidzy.tv.common.component.model.VideoItemModel
import ir.vidzy.tv.common.component.model.toVideoItemModel
import ir.vidzy.tv.common.ext.HandlePagingScreenError
import ir.vidzy.tv.common.ext.PagingTvLazyVerticalGrid
import ir.vidzy.tv.common.model.VideoModel

@Composable
fun SerialFilmList(
    pagingData: LazyPagingItems<VideoModel>,
    onFocusedItem: (VideoItemModel) -> Unit,
    onItemClick: (Long) -> Unit,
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
                onItemClick = { id, _, _ -> onItemClick(id) },
            )
        },
        itemShimmer = { VideoItemLoadingShimmer() },
        errorItem = { LoadMoreItemError { pagingData.retry() } },
        fullPageError = { error -> error.HandlePagingScreenError(pagingData) },
    )
}

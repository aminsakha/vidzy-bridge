package ir.vidzy.tv.movie.moviesList.component

import androidx.compose.runtime.Composable
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import ir.vidzy.tv.coreUi.component.LoadMoreItemError
import ir.vidzy.tv.coreUi.component.VideoItemList
import ir.vidzy.tv.coreUi.component.loading.VideoItemLoadingShimmer
import ir.vidzy.tv.coreUi.component.model.toVideoItemModel
import ir.vidzy.tv.coreUi.ext.HandlePagingScreenError
import ir.vidzy.tv.coreUi.ext.PagingTvLazyVerticalGrid
import ir.vidzy.tv.coreUi.model.VideoModel
import kotlinx.coroutines.flow.MutableStateFlow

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
        onItemClick = { id, _, _ -> onItemClick(id) },
      )
    },
    itemShimmer = { VideoItemLoadingShimmer() },
    errorItem = { LoadMoreItemError { pagingData.retry() } },
    fullPageError = { error -> error.HandlePagingScreenError(pagingData) },
  )
}

package ir.vidzy.tv.coreUi.ext

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import ir.vidzy.domain.base.Error


@Composable
fun <T : Any> LazyPagingItems<T>.PagingTvLazyVerticalGrid(
    columnMinSize: Dp = 200.dp,
    item: @Composable (item: T, index: Int, dataSize: Int) -> Unit,
    itemShimmer: @Composable () -> Unit,
    errorItem: @Composable () -> Unit,
    fullPageError: @Composable (error: Throwable) -> Unit,
) {

    if (loadState.refresh is LoadState.Error)
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            fullPageError((loadState.refresh as LoadState.Error).error)
        }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(columnMinSize),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp)
    ) {
        items(itemCount) { index ->
            get(index)?.let { video ->
                item(video, index, itemCount)
            }
        }
        when (loadState.refresh) {
            is LoadState.Error -> Unit
            is LoadState.Loading -> {
                items(30) {
                    itemShimmer()
                }
            }

            is LoadState.NotLoading -> Unit
        }

        when (loadState.append) {
            is LoadState.Error -> item(span = { GridItemSpan(maxLineSpan) }) {
                if ((loadState.append as LoadState.Error).error != Error.EmptyResult)
                    errorItem()
            }

            is LoadState.Loading -> item {
                itemShimmer()
            }

            is LoadState.NotLoading -> Unit
        }

    }
}

@Composable
fun <T : Any> LazyPagingItems<T>.PagingTvLazyRow(
    item: @Composable (item: T, index: Int, dataSize: Int) -> Unit,
    itemShimmer: @Composable () -> Unit,
    errorItem: @Composable () -> Unit,
    fullPageError: @Composable (error: Throwable) -> Unit,
) {

    if (loadState.refresh is LoadState.Error)
        fullPageError((loadState.refresh as LoadState.Error).error)

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp, top = 4.dp)
    ) {
        items(itemCount) { index ->
            get(index)?.let { video ->
                item(video, index, itemCount)
            }
        }
        when (loadState.refresh) {
            is LoadState.Error -> Unit
            is LoadState.Loading -> {
                items(10) {
                    itemShimmer()
                }
            }

            is LoadState.NotLoading -> Unit
        }

        when (loadState.append) {
            is LoadState.Error -> item {
                errorItem()
            }

            is LoadState.Loading -> item {
                itemShimmer()
            }

            is LoadState.NotLoading -> Unit
        }

    }
}
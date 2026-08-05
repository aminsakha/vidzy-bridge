package ir.vidzy.app.feature.search.component

import android.content.res.Configuration
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.components.other.VidzyEmptyState
import ir.kidzyland.core.ui.components.progress.VidzyLoadingIndicator
import ir.kidzyland.core.ui.components.progress.VidzyLoadingOverlay
import ir.vidzy.app.R
import ir.vidzy.app.feature.search.SearchContract.SearchContentState
import ir.vidzy.app.feature.search.SearchContract.State
import ir.vidzy.domain.model.Video

@Composable
internal fun SearchResultsContent(
    state: State,
    results: LazyPagingItems<Video>,
    onResultClick: (Video) -> Unit,
) {
    val pagingItemKey = results.itemKey { video -> video.entityId }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (state.contentState) {
            SearchContentState.Idle -> Unit
            SearchContentState.Loading -> VidzyLoadingOverlay()
            else ->
                Crossfade(
                    targetState = state.contentState,
                    modifier = Modifier.fillMaxSize(),
                    label = "SearchContent",
                ) { targetState ->
                    when (targetState) {
                        SearchContentState.Success ->
                            SearchResultsGrid(
                                itemCount = results.itemCount,
                                itemKey = { index ->
                                    if (index < results.itemCount) {
                                        pagingItemKey(index)
                                    } else {
                                        "removed_search_item:$index"
                                    }
                                },
                                itemAt = results::get,
                                appendLoadState = results.loadState.append,
                                onRetry = results::retry,
                                onResultClick = onResultClick,
                                bottomContentPadding =
                                    dimensionResource(
                                        R.dimen.main_bottom_navigation_content_padding,
                                    ),
                            )

                        SearchContentState.Empty ->
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                SearchEmptyContent()
                            }

                        is SearchContentState.Error ->
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                VidzyEmptyState(
                                    type = targetState.type,
                                    onRetryClick = results::retry,
                                )
                            }

                        SearchContentState.Idle,
                        SearchContentState.Loading,
                            -> Unit
                    }
                }
        }
    }
}

@Composable
private fun SearchResultsGrid(
    itemCount: Int,
    itemKey: (Int) -> Any,
    itemAt: (Int) -> Video?,
    appendLoadState: LoadState,
    onRetry: () -> Unit,
    onResultClick: (Video) -> Unit,
    bottomContentPadding: Dp,
) {
    val columns =
        if (LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE) 4 else 2

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = Modifier.fillMaxSize(),
        contentPadding =
            PaddingValues(
                start = 16.dp,
                end = 16.dp,
                bottom = bottomContentPadding,
            ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(
            count = itemCount,
            key = itemKey,
        ) { index ->
            itemAt(index)?.let { result ->
                SearchResultItem(result = result, onClick = { onResultClick(result) })
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            when (appendLoadState) {
                is LoadState.Loading ->
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        VidzyLoadingIndicator()
                    }

                is LoadState.Error ->
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        VidzyButton(
                            text = stringResource(R.string.Button_retry_text),
                            onClick = onRetry,
                            style = VidzyButtonStyle.Text.Tonal,
                            buttonSpec = VidzyButtonSpec.Medium,
                        )
                    }

                is LoadState.NotLoading -> Unit
            }
        }
    }
}

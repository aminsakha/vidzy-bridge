package ir.vidzy.app.feature.search.component

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import ir.kidzyland.core.ui.components.other.VidzyEmptyState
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

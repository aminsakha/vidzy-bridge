package ir.kidzyland.story.feature.search

import androidx.paging.LoadState

internal fun resolveSearchContentState(
    query: String,
    hasActiveSearch: Boolean,
    refreshLoadState: LoadState,
    itemCount: Int,
    suggestionsLoadState: SearchContract.SuggestionsLoadState,
): SearchContentState =
    when {
        query.trim().length < MIN_QUERY_LENGTH -> SearchContentState.Default
        !hasActiveSearch -> SearchContentState.Pending
        refreshLoadState is LoadState.Loading -> SearchContentState.Loading
        refreshLoadState is LoadState.Error -> SearchContentState.Error
        itemCount > 0 -> SearchContentState.Content
        refreshLoadState is LoadState.NotLoading -> when (suggestionsLoadState) {
            SearchContract.SuggestionsLoadState.NotRequested,
            SearchContract.SuggestionsLoadState.Loading -> SearchContentState.Loading
            SearchContract.SuggestionsLoadState.Success,
            SearchContract.SuggestionsLoadState.Error -> SearchContentState.Empty
        }
        else -> SearchContentState.Pending
    }

private const val MIN_QUERY_LENGTH = 2

internal enum class SearchContentState {
    Default,
    Pending,
    Loading,
    Content,
    Empty,
    Error,
}

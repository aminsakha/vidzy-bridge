package ir.kidzyland.story.feature.categories.stories

import androidx.paging.LoadState

internal fun resolveScreenContentState(
    metadataLoadState: CategoryStoriesContract.MetadataLoadState,
    refreshLoadState: LoadState,
): ScreenContentState =
    when {
        metadataLoadState == CategoryStoriesContract.MetadataLoadState.Error ->
            ScreenContentState.Error

        refreshLoadState is LoadState.Error -> ScreenContentState.Error
        metadataLoadState != CategoryStoriesContract.MetadataLoadState.Success ->
            ScreenContentState.Loading

        refreshLoadState is LoadState.Loading -> ScreenContentState.Loading
        else -> ScreenContentState.Content
    }

internal enum class ScreenContentState {
    Loading,
    Error,
    Content,
}

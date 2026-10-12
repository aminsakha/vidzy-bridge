package ir.kidzyland.story.feature.categorystories

import androidx.paging.LoadState

internal fun resolveScreenContentState(
    categoryDetailsLoadState: CategoryStoriesContract.CategoryDetailsLoadState,
    refreshLoadState: LoadState,
): ScreenContentState =
    when {
        categoryDetailsLoadState == CategoryStoriesContract.CategoryDetailsLoadState.Error ->
            ScreenContentState.Error

        refreshLoadState is LoadState.Error -> ScreenContentState.Error
        categoryDetailsLoadState != CategoryStoriesContract.CategoryDetailsLoadState.Success ->
            ScreenContentState.Loading

        refreshLoadState is LoadState.Loading -> ScreenContentState.Loading
        else -> ScreenContentState.Content
    }

internal enum class ScreenContentState {
    Loading,
    Error,
    Content,
}

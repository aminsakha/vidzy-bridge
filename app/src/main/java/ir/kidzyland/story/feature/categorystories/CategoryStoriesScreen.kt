package ir.kidzyland.story.feature.categorystories

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import ir.kidzyland.core.ui.components.story.StoriesContent
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.domain.models.story.CategoryStory
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.categorystories.component.CategoryStoriesGrid
import kotlinx.coroutines.flow.flowOf

@Composable
fun CategoryStoriesScreenRoot(
    parentCategoryId: Long,
    onNavigateBack: () -> Unit,
    onNavigateToPlayer: (Long) -> Unit,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = true,
    viewModel: CategoryStoriesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedCategoryId = state.selectedCategoryId ?: parentCategoryId
    val storiesFlow = remember(selectedCategoryId) { viewModel.storiesFor(selectedCategoryId) }
    val stories = storiesFlow.collectAsLazyPagingItems()

    LaunchedEffect(parentCategoryId) {
        viewModel.onAction(CategoryStoriesContract.Action.Started(parentCategoryId))
    }

    CollectSideEffect(viewModel.sideEffect, minActiveState = Lifecycle.State.RESUMED) { effect ->
        when (effect) {
            CategoryStoriesContract.Effect.NavigateBack -> onNavigateBack()
            is CategoryStoriesContract.Effect.NavigateToPlayer ->
                onNavigateToPlayer(effect.storyId)
        }
    }

    val screenContentState =
        resolveScreenContentState(
            categoryDetailsLoadState = state.categoryDetailsLoadState,
            refreshLoadState = stories.loadState.refresh,
        )

    CategoryStoriesScreen(
        state = state,
        stories = stories,
        screenContentState = screenContentState,
        onAction = viewModel::onAction,
        onPagingRetry = stories::retry,
        modifier = modifier,
        showBackButton = showBackButton,
    )
}

@Composable
private fun CategoryStoriesScreen(
    state: CategoryStoriesContract.State,
    stories: LazyPagingItems<CategoryStory>,
    screenContentState: ScreenContentState,
    onAction: (CategoryStoriesContract.Action) -> Unit,
    onPagingRetry: () -> Unit,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = true,
) {
    StoriesContent(
        title = state.categoryName.ifBlank { stringResource(R.string.categories_title) },
        isLoading = screenContentState == ScreenContentState.Loading,
        hasError = screenContentState == ScreenContentState.Error,
        onRetryClick = {
            onAction(CategoryStoriesContract.Action.RetryClicked)
            onPagingRetry()
        },
        onBackClick = { onAction(CategoryStoriesContract.Action.BackClicked) },
        modifier = modifier,
        backIcon = R.drawable.ic_login_back.takeIf { showBackButton },
    ) {
        CategoryStoriesGrid(
            parentCategoryId = state.parentCategoryId,
            categoryFilters = state.categoryFilters,
            selectedCategoryId = state.selectedCategoryId,
            stories = stories,
            onFilterSelected = { onAction(CategoryStoriesContract.Action.FilterSelected(it)) },
            onPagingRetry = onPagingRetry,
            onStoryClick = { onAction(CategoryStoriesContract.Action.StoryClicked(it)) },
        )
    }
}

@Preview(name = "داستان‌های دسته‌بندی", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun CategoryStoriesScreenPreview(
    @PreviewParameter(CategoryStoriesPreviewProvider::class) scenario: CategoryStoriesPreviewScenario,
) {
    val stories = remember(scenario) { flowOf(PagingData.from(scenario.stories)) }
        .collectAsLazyPagingItems()
    ProvideParandeTheme {
        CategoryStoriesScreen(
            state = scenario.state,
            stories = stories,
            screenContentState = scenario.contentState,
            onAction = {},
            onPagingRetry = {},
        )
    }
}

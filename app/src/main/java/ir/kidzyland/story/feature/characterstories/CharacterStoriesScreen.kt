package ir.kidzyland.story.feature.characterstories

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import ir.kidzyland.core.ui.components.story.StoriesContent
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.domain.models.story.CategoryStory
import ir.kidzyland.story.R
import ir.kidzyland.story.component.StoriesGrid
import ir.kidzyland.story.feature.characterstories.component.CharacterStoriesEmpty
import kotlinx.coroutines.flow.flowOf

@Composable
fun CharacterStoriesScreenRoot(
    characterId: Long,
    characterName: String,
    onNavigateBack: () -> Unit,
    onNavigateToPlayer: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CharacterStoriesViewModel = hiltViewModel<CharacterStoriesViewModel, CharacterStoriesViewModel.Factory>(
        creationCallback = { it.create(characterId, characterName) },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val stories = viewModel.stories.collectAsLazyPagingItems()
    CollectSideEffect(viewModel.sideEffect, minActiveState = Lifecycle.State.RESUMED) { effect ->
        when (effect) {
            CharacterStoriesContract.Effect.NavigateBack -> onNavigateBack()
            is CharacterStoriesContract.Effect.NavigateToPlayer -> onNavigateToPlayer(effect.storyId)
        }
    }
    val refresh = stories.loadState.refresh
    CharacterStoriesScreen(
        state = state,
        stories = stories,
        isLoading = refresh is LoadState.Loading ||
            (refresh !is LoadState.Error && stories.itemCount == 0 && !stories.loadState.append.endOfPaginationReached),
        hasError = refresh is LoadState.Error,
        onAction = viewModel::onAction,
        onPagingRetry = stories::retry,
        modifier = modifier,
    )
}

@Composable
private fun CharacterStoriesScreen(
    state: CharacterStoriesContract.State,
    stories: LazyPagingItems<CategoryStory>,
    isLoading: Boolean,
    hasError: Boolean,
    onAction: (CharacterStoriesContract.Action) -> Unit,
    onPagingRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StoriesContent(
        title = state.characterName.ifBlank { stringResource(R.string.categories_title) },
        isLoading = isLoading,
        hasError = hasError,
        onRetryClick = onPagingRetry,
        onBackClick = { onAction(CharacterStoriesContract.Action.BackClicked) },
        modifier = modifier,
        backIcon = R.drawable.ic_login_back,
    ) {
        if (stories.itemCount == 0) CharacterStoriesEmpty()
        else StoriesGrid(
            stories = stories,
            onPagingRetry = onPagingRetry,
            onStoryClick = { onAction(CharacterStoriesContract.Action.StoryClicked(it)) },
        )
    }
}

@Preview(name = "قصه‌های شخصیت", locale = "fa", widthDp = 360, heightDp = 760)
@Composable
private fun CharacterStoriesPreview(
    @PreviewParameter(CharacterStoriesPreviewProvider::class) scenario: CharacterStoriesPreviewScenario,
) {
    val stories = remember(scenario) { flowOf(PagingData.from(scenario.stories)) }.collectAsLazyPagingItems()
    ProvideParandeTheme {
        CharacterStoriesScreen(
            state = CharacterStoriesContract.State("کلاغ عاقل"),
            stories = stories,
            isLoading = scenario.isLoading,
            hasError = scenario.hasError,
            onAction = {},
            onPagingRetry = {},
        )
    }
}

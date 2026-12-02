package ir.kidzyland.story.feature.favorites

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.dialog.ParandeConfirmationDialog
import ir.kidzyland.core.ui.components.error.ParandeFullScreenError
import ir.kidzyland.core.ui.components.loading.ParandeFullScreenLoading
import ir.kidzyland.core.ui.components.toast.LocalParandeToastHost
import ir.kidzyland.core.ui.components.toast.ParandeTopToastType
import ir.kidzyland.core.ui.components.topbar.ParandeTopBar
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.favorites.component.FavoritesContent
import ir.kidzyland.story.feature.favorites.component.FavoritesEmpty
import kotlinx.coroutines.flow.flowOf

@Composable
fun FavoritesScreenRoot(
    onNavigateBack: () -> Unit,
    onNavigateToPlayer: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FavoritesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pages by viewModel.stories.collectAsStateWithLifecycle()
    val stories = pages.collectAsLazyPagingItems()
    val refresh = stories.loadState.refresh
    val append = stories.loadState.append
    val isLoading = when {
        state.hasProfile == null -> true
        state.hasProfile == false || stories.itemCount > 0 -> false
        refresh is LoadState.Loading -> true
        refresh is LoadState.NotLoading && append is LoadState.NotLoading -> !append.endOfPaginationReached
        else -> false
    }
    val toastHost = LocalParandeToastHost.current

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            FavoritesContract.Effect.NavigateBack -> onNavigateBack()
            is FavoritesContract.Effect.NavigateToPlayer -> onNavigateToPlayer(effect.storyId)
            is FavoritesContract.Effect.ShowToast ->
                toastHost.show(effect.message, type = ParandeTopToastType.Success)
        }
    }

    FavoritesScreen(
        state = state,
        stories = stories,
        isLoading = isLoading,
        hasError = state.hasProfile == true && refresh is LoadState.Error,
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}

@Composable
private fun FavoritesScreen(
    state: FavoritesContract.State,
    stories: LazyPagingItems<Story>,
    isLoading: Boolean,
    hasError: Boolean,
    onAction: (FavoritesContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize().background(ParandeTheme.colors.surfaceBackground)) {
        Column(modifier = Modifier.fillMaxSize()) {
            ParandeTopBar(
                isLoading = isLoading,
                title = stringResource(R.string.favorites_title),
                actionOneIcon = R.drawable.ic_login_back,
                onActionOneClick =
                    rememberParandeClickAfterPress({
                        onAction(FavoritesContract.Action.BackClicked)
                    }),
                modifier = Modifier.padding(start = 24.dp, top = 24.dp, end = 24.dp),
            )

            Crossfade(
                targetState = isLoading to hasError,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                label = "FavoritesContentState",
            ) { (isLoading, hasError) ->
                when {
                    isLoading -> ParandeFullScreenLoading()

                    hasError ->
                        ParandeFullScreenError(onRetryClick = stories::retry)

                    state.hasProfile == false ||
                        (stories.itemCount == 0 && stories.loadState.append.endOfPaginationReached) -> FavoritesEmpty()
                    else -> FavoritesContent(stories, onAction)
                }
            }
        }

        if (state.pendingDeleteStory != null) {
            ParandeConfirmationDialog(
                title = stringResource(R.string.favorites_remove_confirmation_title),
                confirmText = stringResource(R.string.favorites_remove_confirm),
                dismissText = stringResource(R.string.favorites_remove_cancel),
                onConfirm = { onAction(FavoritesContract.Action.ConfirmDeleteClicked) },
                onDismissRequest = { onAction(FavoritesContract.Action.DismissDeleteDialog) },
            )
        }
    }
}

@Preview(name = "صفحه قصه‌های محبوب", widthDp = 360, heightDp = 760)
@Composable
private fun FavoritesScreenPreview(
    @PreviewParameter(FavoritesPreviewProvider::class) scenario: FavoritesPreviewScenario
) {
    val stories = remember(scenario) { flowOf(PagingData.from(scenario.stories)) }.collectAsLazyPagingItems()
    ProvideParandeTheme {
        FavoritesScreen(
            state = FavoritesContract.State(
                hasProfile = scenario.stories.isNotEmpty(),
                pendingDeleteStory = scenario.pendingDeleteStory,
            ),
            stories = stories,
            isLoading = scenario.isLoading,
            hasError = scenario.hasError,
            onAction = {},
        )
    }
}

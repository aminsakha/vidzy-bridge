package ir.kidzyland.story.feature.favorites

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.dialog.ParandeConfirmationDialog
import ir.kidzyland.core.ui.components.error.ParandeFullScreenError
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.components.toast.LocalParandeToastHost
import ir.kidzyland.core.ui.components.toast.ParandeTopToastType
import ir.kidzyland.core.ui.components.topbar.ParandeTopBar
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.favorites.component.FavoriteItemCard
import ir.kidzyland.story.feature.favorites.component.FavoritesEmpty

@Composable
fun FavoritesScreenRoot(
    onNavigateBack: () -> Unit,
    onNavigateToPlayer: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FavoritesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val toastHost = LocalParandeToastHost.current

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            FavoritesContract.Effect.NavigateBack -> onNavigateBack()
            is FavoritesContract.Effect.NavigateToPlayer -> onNavigateToPlayer(effect.storyId)
            is FavoritesContract.Effect.ShowToast ->
                toastHost.show(effect.message, type = ParandeTopToastType.Success)
        }
    }

    FavoritesScreen(state = state, onAction = viewModel::onAction, modifier = modifier)
}

@Composable
private fun FavoritesScreen(
    state: FavoritesContract.State,
    onAction: (FavoritesContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize().background(ParandeTheme.colors.surfaceBackground)) {
        Column(modifier = Modifier.fillMaxSize()) {
            ParandeTopBar(
                isLoading = state.isLoading,
                title = stringResource(R.string.favorites_title),
                actionOneIcon = R.drawable.ic_login_back,
                onActionOneClick =
                    rememberParandeClickAfterPress({
                        onAction(FavoritesContract.Action.BackClicked)
                    }),
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
            )

            Crossfade(
                targetState = state.isLoading to state.hasError,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                label = "FavoritesContentState",
            ) { (isLoading, hasError) ->
                when {
                    isLoading ->
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            ParandeLoadingIndicator(
                                modifier = Modifier.size(48.dp),
                                showContainer = true,
                            )
                        }

                    hasError ->
                        ParandeFullScreenError(
                            onRetryClick = { onAction(FavoritesContract.Action.RetryClicked) }
                        )

                    state.stories.isEmpty() -> FavoritesEmpty()
                    else ->
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(state.stories, key = { it.id }) { story ->
                                FavoriteItemCard(
                                    modifier = Modifier.animateItem(),
                                    story = story,
                                    onPlayClick = {
                                        onAction(
                                            FavoritesContract.Action.PlayClicked(story.entityId)
                                        )
                                    },
                                    onDeleteClick = {
                                        onAction(FavoritesContract.Action.DeleteClicked(story))
                                    },
                                )
                            }
                        }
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
    ProvideParandeTheme { FavoritesScreen(state = scenario.state, onAction = {}) }
}

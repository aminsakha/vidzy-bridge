package ir.kidzyland.story.feature.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.categories.component.CategoriesError
import ir.kidzyland.story.feature.categories.stories.component.CategoryStoriesLoading
import ir.kidzyland.story.feature.player.component.ObserveGalleryPlayback
import ir.kidzyland.story.feature.player.component.PlayerGallery
import ir.kidzyland.story.feature.player.component.SuggestedStories
import ir.kidzyland.story.feature.player.model.PlayerSlideUiModel
import ir.kidzyland.story.feature.player.model.SuggestedStoryUiModel

@Composable
fun PlayerScreenRoot(
    storyId: Long,
    onNavigateBack: () -> Unit,
    onNavigateToStory: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlayerViewModel = hiltViewModel<PlayerViewModel, PlayerViewModel.Factory>(
        creationCallback = { factory -> factory.create(storyId) },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ObserveGalleryPlayback(
        storyId = storyId,
        slides = state.slides,
        onPositionChanged = { positionMs, durationMs, snapToPage ->
            viewModel.onAction(PlayerContract.Action.PlaybackPositionChanged(positionMs, durationMs, snapToPage))
        },
    )
    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            PlayerContract.Effect.NavigateBack -> onNavigateBack()
            is PlayerContract.Effect.NavigateToStory -> onNavigateToStory(effect.storyId)
        }
    }
    PlayerScreen(state = state, onAction = viewModel::onAction, modifier = modifier)
}

@Composable
private fun PlayerScreen(
    state: PlayerContract.State,
    onAction: (PlayerContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize().background(ParandeTheme.colors.surfaceBackground),
        contentAlignment = Alignment.TopCenter,
    ) {
        when {
            state.isGalleryLoading -> CategoryStoriesLoading()
            state.galleryErrorMessage != null -> CategoriesError(
                onRetryClick = { onAction(PlayerContract.Action.RetryClicked) },
            )
            else -> Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PlayerGallery(
                    state = state,
                    onBackClick = { onAction(PlayerContract.Action.BackClicked) },
                    modifier = Modifier.fillMaxWidth(),
                )
                SuggestedStories(
                    state = state,
                    onAction = onAction,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            }
        }
    }
}

@Preview(name = "بارگذاری تصاویر قصه", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun PlayerLoadingPreview() {
    ProvideParandeTheme {
        PlayerScreen(state = PlayerContract.State(), onAction = {})
    }
}

@Preview(name = "تصاویر و قصه‌های پیشنهادی", showBackground = true, widthDp = 360, heightDp = 760)
@Preview(name = "قصه‌های پیشنهادی در گوشی عریض", showBackground = true, widthDp = 448, heightDp = 920)
@Composable
private fun PlayerContentPreview() {
    ProvideParandeTheme {
        PlayerScreen(
            state = PlayerContract.State(
                isGalleryLoading = false,
                slides = listOf(PlayerSlideUiModel(imageUrl = "", durationSeconds = null)),
                suggestedStories = List(5) { index ->
                    SuggestedStoryUiModel(
                        entityId = index.toLong(),
                        title = "قصه مردی که لب نداشت",
                        episode = "قسمت ۱۲",
                        imageUrl = null,
                    )
                },
            ),
            onAction = {},
        )
    }
}

@Preview(name = "خطای تصاویر قصه", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun PlayerErrorPreview() {
    ProvideParandeTheme {
        PlayerScreen(
            state = PlayerContract.State(
                isGalleryLoading = false,
                galleryErrorMessage = UiText.StringResource(R.string.player_gallery_error),
            ),
            onAction = {},
        )
    }
}

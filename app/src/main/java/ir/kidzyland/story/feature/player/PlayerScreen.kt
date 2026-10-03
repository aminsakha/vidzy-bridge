package ir.kidzyland.story.feature.player

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.component.SuggestedStoryCard
import ir.kidzyland.story.feature.player.component.*
import ir.kidzyland.story.feature.player.model.SuggestedStoryUiModel

@Composable
fun PlayerScreenRoot(
    storyId: Long,
    onNavigateToStory: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlayerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(storyId) {
        viewModel.onAction(PlayerContract.Action.Started(storyId))
    }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            is PlayerContract.Effect.NavigateToStory -> onNavigateToStory(effect.storyId)
        }
    }

    PlayerScreen(
        state = state,
        onAction = viewModel::onAction,
        modifier = modifier,
    )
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
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .widthIn(max = 360.dp)
                    .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.player_suggested_stories_title),
                modifier = Modifier.fillMaxWidth(),
                style = ParandeTheme.typography.titleMedium,
                color = ParandeTheme.colors.textOnSurface,
                textAlign = TextAlign.Right,
            )

            Crossfade(
                targetState = playerContentState(state),
                modifier = Modifier.fillMaxSize(),
                label = "PlayerSuggestedStoriesState",
            ) { contentState ->
                when (contentState) {
                    PlayerContentState.Loading ->
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            ParandeLoadingIndicator(
                                modifier = Modifier.size(48.dp),
                                showContainer = true,
                            )
                        }

                    PlayerContentState.Error ->
                        SuggestedStoriesError(
                            message =
                                state.errorMessage?.asString()
                                    ?: stringResource(R.string.player_suggested_stories_error),
                            onRetryClick = {
                                onAction(PlayerContract.Action.RetryClicked)
                            },
                        )

                    PlayerContentState.Content ->
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(bottom = 24.dp),
                        ) {
                            items(
                                items = state.suggestedStories,
                                key = SuggestedStoryUiModel::entityId,
                            ) { story ->
                                SuggestedStoryCard(
                                    title = story.title,
                                    episode = story.episode,
                                    imageUrl = story.imageUrl,
                                    onClick = {
                                        onAction(PlayerContract.Action.StoryClicked(story.entityId))
                                    },
                                )
                            }
                        }
                }
            }
        }
    }
}

@Preview(name = "قصه‌های پیشنهادی", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun PlayerScreenPreview() {
    ProvideParandeTheme {
        PlayerScreen(
            state =
                PlayerContract.State(
                    storyId = 1L,
                    suggestedStories =
                        List(5) { index ->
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

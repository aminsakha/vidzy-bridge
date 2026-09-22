package ir.kidzyland.story.feature.player

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.*
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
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
                                SuggestedStoryItem(
                                    story = story,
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

@Composable
private fun SuggestedStoryItem(
    story: SuggestedStoryUiModel,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(90.dp)
                .clickable(onClick = onClick)
                .clip(shape)
                .background(ParandeTheme.colors.surface)
                .border(1.dp, ParandeTheme.colors.borderDefault, shape),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            SuggestedStoryImage(story = story)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                horizontalAlignment = Alignment.End,
            ) {
                BasicText(
                    text = story.title,
                    modifier = Modifier.fillMaxWidth().basicMarquee(),
                    style =
                        ParandeTheme.typography.bodyMedium.copy(
                            color = ParandeTheme.colors.textOnSurface,
                            textAlign = TextAlign.Right,
                        ),
                    maxLines = 1,
                )
                BasicText(
                    text = story.episode.orEmpty(),
                    modifier = Modifier.fillMaxWidth().basicMarquee(),
                    style =
                        ParandeTheme.typography.bodyMedium.copy(
                            color = ParandeTheme.colors.textOnSurface,
                            textAlign = TextAlign.Right,
                        ),
                    maxLines = 1,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            ParandeIconButton(
                icon = R.drawable.ic_player_play,
                onClick = onClick,
                size = ParandeButtonSize.Small,
            )
        }

        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .align(Alignment.BottomCenter)
                    .background(ParandeTheme.colors.borderDefault),
        )
    }
}

@Composable
private fun SuggestedStoryImage(story: SuggestedStoryUiModel) {
    val shape = RoundedCornerShape(8.dp)
    val isInspection = LocalInspectionMode.current

    SubcomposeAsyncImage(
        model = story.imageUrl,
        contentDescription = story.title,
        modifier = Modifier.size(74.dp).clip(shape),
        contentScale = ContentScale.Crop,
    ) {
        val painterState by painter.state.collectAsState()
        val imageState =
            when (painterState) {
                is AsyncImagePainter.State.Success -> SuggestedStoryImageState.Success
                is AsyncImagePainter.State.Error -> SuggestedStoryImageState.Error
                else -> SuggestedStoryImageState.Loading
            }

        Crossfade(
            targetState = imageState,
            modifier = Modifier.fillMaxSize(),
            label = "SuggestedStoryImageState",
        ) { state ->
            when (state) {
                SuggestedStoryImageState.Loading ->
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .condition(!isInspection) { shimmer() }
                                .background(ParandeTheme.colors.surfaceDisable),
                    )

                SuggestedStoryImageState.Success ->
                    SubcomposeAsyncImageContent(modifier = Modifier.fillMaxSize())

                SuggestedStoryImageState.Error ->
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .background(ParandeTheme.colors.surfaceDisable),
                    )
            }
        }
    }
}

@Composable
private fun SuggestedStoriesError(
    message: String,
    onRetryClick: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = message,
            style = ParandeTheme.typography.bodyMedium,
            color = ParandeTheme.colors.textOnSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(16.dp))
        ParandeButton(
            text = stringResource(R.string.player_suggested_stories_retry),
            onClick = onRetryClick,
            size = ParandeButtonSize.Small,
        )
    }
}

private fun playerContentState(state: PlayerContract.State): PlayerContentState =
    when {
        state.isLoading -> PlayerContentState.Loading
        state.errorMessage != null -> PlayerContentState.Error
        else -> PlayerContentState.Content
    }

private enum class PlayerContentState {
    Loading,
    Error,
    Content,
}

private enum class SuggestedStoryImageState {
    Loading,
    Success,
    Error,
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

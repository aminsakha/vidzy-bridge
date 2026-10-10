package ir.kidzyland.story.feature.player.component

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.component.SuggestedStoryCard
import ir.kidzyland.story.feature.player.PlayerContract
import ir.kidzyland.story.feature.player.model.SuggestedStoryUiModel

@Composable
internal fun SuggestedStories(
    state: PlayerContract.State,
    onAction: (PlayerContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(start = 24.dp, top = 32.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.player_suggested_stories_title),
            modifier = Modifier.fillMaxWidth().height(34.028.dp).wrapContentHeight(),
            style = ParandeTheme.typography.titleMedium,
            color = ParandeTheme.colors.textOnSurface,
            textAlign = TextAlign.Right,
        )
        Crossfade(
            targetState = when {
                state.isLoading -> SuggestedStoriesContentState.Loading
                state.errorMessage != null -> SuggestedStoriesContentState.Error
                else -> SuggestedStoriesContentState.Content
            },
            modifier = Modifier.weight(1f),
            label = "PlayerSuggestedStoriesState",
        ) { contentState ->
            when (contentState) {
                SuggestedStoriesContentState.Loading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    ParandeLoadingIndicator(modifier = Modifier.size(48.dp), showContainer = true)
                }
                SuggestedStoriesContentState.Error -> Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = state.errorMessage?.asString()
                            ?: stringResource(R.string.player_suggested_stories_error),
                        style = ParandeTheme.typography.bodyMedium,
                        color = ParandeTheme.colors.textOnSurface,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    ParandeButton(
                        text = stringResource(R.string.player_suggested_stories_retry),
                        onClick = { onAction(PlayerContract.Action.SuggestedStoriesRetryClicked) },
                        size = ParandeButtonSize.Small,
                    )
                }
                SuggestedStoriesContentState.Content -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    items(state.suggestedStories, key = SuggestedStoryUiModel::entityId) { story ->
                        SuggestedStoryCard(
                            title = story.title,
                            episode = story.episode,
                            imageUrl = story.imageUrl,
                            compactMetadata = true,
                            onClick = { onAction(PlayerContract.Action.StoryClicked(story.entityId)) },
                        )
                    }
                }
            }
        }
    }
}

private enum class SuggestedStoriesContentState { Loading, Error, Content }

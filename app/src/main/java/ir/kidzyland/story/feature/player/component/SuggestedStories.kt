package ir.kidzyland.story.feature.player.component

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImagePainter
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.player.PlayerContract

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
                state.isSuggestedStoriesLoading -> SuggestedStoriesContentState.Loading
                state.errorMessage != null -> SuggestedStoriesContentState.Error
                else -> SuggestedStoriesContentState.Content
            },
            modifier = Modifier.fillMaxWidth(),
            label = "PlayerSuggestedStoriesState",
        ) { contentState ->
            when (contentState) {
                SuggestedStoriesContentState.Loading -> Box(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 90.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    ParandeLoadingIndicator(modifier = Modifier.size(48.dp), showContainer = true)
                }
                SuggestedStoriesContentState.Error -> Column(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 90.dp),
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
                SuggestedStoriesContentState.Content -> Column(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    state.suggestedStories.forEach { story ->
                        key(story.entityId) {
                            SuggestedStoryCard(
                                title = story.persianName.orEmpty(),
                                episode = story.episode,
                                imageUrl = story.previewImage,
                                compactMetadata = true,
                                onClick = { onAction(PlayerContract.Action.StoryClicked(story.entityId)) },
                            )
                        }
                    }
                }
            }
        }
    }
}

private enum class SuggestedStoriesContentState { Loading, Error, Content }

@Composable
internal fun SuggestedStoryCard(
    title: String,
    episode: String?,
    imageUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compactMetadata: Boolean = false,
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(90.dp)
                .clickable(onClick = onClick)
                .clip(shape)
                .background(ParandeTheme.colors.surface)
                .border(1.dp, ParandeTheme.colors.borderDefault, shape),
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            SuggestedStoryImage(
                imageUrl = imageUrl,
                contentDescription = title,
            )

            Column(
                modifier = Modifier.weight(1f).condition(compactMetadata) { align(Alignment.Top) },
                verticalArrangement = Arrangement.spacedBy(2.dp),
                horizontalAlignment = Alignment.End,
            ) {
                BasicText(
                    text = title,
                    modifier = Modifier.fillMaxWidth()
                        .condition(compactMetadata) { height(18.dp).wrapContentHeight(unbounded = true) }
                        .basicMarquee(),
                    style =
                        ParandeTheme.typography.bodyMedium.copy(
                            color = ParandeTheme.colors.textOnSurface,
                            textAlign = TextAlign.Right,
                        ),
                    maxLines = 1,
                )
                BasicText(
                    text = episode.orEmpty(),
                    modifier = Modifier.fillMaxWidth()
                        .condition(compactMetadata) { height(16.dp).wrapContentHeight(unbounded = true) }
                        .basicMarquee(),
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
                onClick = rememberParandeClickAfterPress(onClick),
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
private fun SuggestedStoryImage(
    imageUrl: String?,
    contentDescription: String,
) {
    val shape = RoundedCornerShape(8.dp)
    val isInspection = LocalInspectionMode.current
    SubcomposeAsyncImage(
        model = imageUrl,
        contentDescription = contentDescription,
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

private enum class SuggestedStoryImageState {
    Loading,
    Success,
    Error,
}

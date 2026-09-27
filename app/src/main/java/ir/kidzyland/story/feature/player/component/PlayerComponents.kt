package ir.kidzyland.story.feature.player.component

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.dp
import coil3.compose.*
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.player.PlayerContract
import ir.kidzyland.story.feature.player.model.SuggestedStoryUiModel

@Composable
internal fun SuggestedStoryItem(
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
internal fun SuggestedStoriesError(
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

internal fun playerContentState(state: PlayerContract.State): PlayerContentState =
    when {
        state.isLoading -> PlayerContentState.Loading
        state.errorMessage != null -> PlayerContentState.Error
        else -> PlayerContentState.Content
    }

internal enum class PlayerContentState {
    Loading,
    Error,
    Content,
}

private enum class SuggestedStoryImageState {
    Loading,
    Success,
    Error,
}


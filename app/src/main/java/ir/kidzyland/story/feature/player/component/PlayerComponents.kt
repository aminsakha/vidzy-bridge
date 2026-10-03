package ir.kidzyland.story.feature.player.component

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.player.PlayerContract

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


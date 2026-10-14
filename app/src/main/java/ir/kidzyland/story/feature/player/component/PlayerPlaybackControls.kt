package ir.kidzyland.story.feature.player.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeButtonStyle
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.player.PlayerContract
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlayerSeekbar(
    state: PlayerContract.State,
    onAction: (PlayerContract.Action) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    var dragPosition by remember(state.details?.favoritePostId) { mutableStateOf<Float?>(null) }
    val duration = state.durationMs.coerceAtLeast(0L)
    val position = dragPosition ?: state.positionMs.toFloat()
    val colors = ParandeTheme.colors
    val seekLabel = stringResource(R.string.player_seek)
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Ltr,
        LocalMinimumInteractiveComponentSize provides Dp.Unspecified,
    ) {
        val slider: @Composable (Modifier) -> Unit = { sliderModifier ->
            Slider(
                value = position.coerceIn(0f, duration.coerceAtLeast(1L).toFloat()),
                onValueChange = {
                    dragPosition = it
                },
                onValueChangeFinished = {
                    dragPosition?.let { onAction(PlayerContract.Action.SeekChanged(it.toLong())) }
                    dragPosition = null
                },
                valueRange = 0f..duration.coerceAtLeast(1L).toFloat(),
                enabled = state.canSeek,
                modifier = sliderModifier.height(16.dp)
                    .semantics { contentDescription = seekLabel },
                interactionSource = interactionSource,
                thumb = {
                    Box(Modifier.size(16.dp).background(colors.brandSecondary, CircleShape)
                        .border(1.dp, colors.borderDefault, CircleShape))
                },
                track = {
                    val shape = RoundedCornerShape(10.dp)
                    Box(Modifier.fillMaxWidth().height(8.dp).clip(shape).background(colors.surfaceDisable)
                        .border(1.dp, colors.borderDefault, shape)) {
                        val fraction = if (duration > 0L) (position / duration).coerceIn(0f, 1f) else 0f
                        Box(Modifier.fillMaxHeight().fillMaxWidth(fraction).background(colors.brandPrimary, shape))
                        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(2.dp).background(colors.borderDefault))
                    }
                },
            )
        }
        if (compact) {
            Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(formatPlaybackTime(position.toLong()), style = ParandeTheme.typography.labelMedium, color = colors.onBrandSecondary)
                slider(Modifier.weight(1f))
                Text(formatPlaybackTime(duration), style = ParandeTheme.typography.labelMedium, color = colors.onBrandSecondary)
            }
        } else {
            Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                slider(Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(formatPlaybackTime(position.toLong()), style = ParandeTheme.typography.labelSmall, color = colors.textBrand)
                    Text(formatPlaybackTime(duration), style = ParandeTheme.typography.labelSmall, color = colors.textBrand)
                }
            }
        }
    }
}

@Composable
internal fun PlayerPlaybackButtons(
    state: PlayerContract.State,
    onAction: (PlayerContract.Action) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val rewindLabel = stringResource(R.string.player_rewind)
    val forwardLabel = stringResource(R.string.player_forward)
    val playLabel = stringResource(if (state.playWhenReady) R.string.player_pause else R.string.player_play)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ParandeIconButton(
                icon = R.drawable.ic_player_rewind,
                onClick = { onAction(PlayerContract.Action.SeekByClicked(-10_000L)) },
                modifier = Modifier.semantics { contentDescription = rewindLabel },
                style = if (compact) ParandeButtonStyle.Outline else ParandeButtonStyle.Text,
                size = if (compact) ParandeButtonSize.Small else ParandeButtonSize.Medium,
                enabled = state.canSeek,
                iconGlyphSize = 24.dp,
            )
            ParandeIconButton(
                icon = if (state.playWhenReady) R.drawable.ic_player_pause else R.drawable.ic_player_play_control,
                onClick = { onAction(PlayerContract.Action.PlayClicked()) },
                modifier = Modifier.semantics { contentDescription = playLabel },
                color = ParandeButtonColor.Tertiary,
                size = if (compact) ParandeButtonSize.Small else ParandeButtonSize.Large,
                enabled = state.isControllerConnected,
                loading = state.isRegistering || state.isBuffering,
                iconGlyphSize = if (compact) 24.dp else 32.dp,
                animateIconChanges = true,
            )
            ParandeIconButton(
                icon = R.drawable.ic_player_forward,
                onClick = { onAction(PlayerContract.Action.SeekByClicked(10_000L)) },
                modifier = Modifier.semantics { contentDescription = forwardLabel },
                style = if (compact) ParandeButtonStyle.Outline else ParandeButtonStyle.Text,
                size = if (compact) ParandeButtonSize.Small else ParandeButtonSize.Medium,
                enabled = state.canSeek,
                iconGlyphSize = 24.dp,
            )
        }
    }
}

@Preview(name = "پخش و توقف قصه", showBackground = true)
@Composable
private fun PlayerPlaybackButtonsPreview() {
    var playing by remember { mutableStateOf(false) }
    ProvideParandeTheme {
        PlayerPlaybackButtons(
            state = PlayerContract.State(isControllerConnected = true, playWhenReady = playing),
            onAction = { action ->
                if (action is PlayerContract.Action.PlayClicked) playing = !playing
            },
            modifier = Modifier.padding(16.dp),
        )
    }
}

private fun formatPlaybackTime(positionMs: Long): String {
    val seconds = positionMs.coerceAtLeast(0L) / 1_000L
    return String.format(Locale.forLanguageTag("fa"), "%d:%02d", seconds / 60, seconds % 60)
}

package ir.kidzyland.story.feature.player.component

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeButtonStyle
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.components.chip.ParandeChip
import ir.kidzyland.core.ui.components.chip.ParandeChipSize
import ir.kidzyland.core.ui.components.rating.ParandeRatingStar
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.player.PlayerContract
import java.util.Locale

@Composable
internal fun PlayerDetailsCard(
    state: PlayerContract.State,
    onAction: (PlayerContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    val details = state.details ?: return
    val colors = ParandeTheme.colors
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier.animateContentSize().clip(shape).background(colors.surface)
            .border(1.dp, colors.borderDefault, shape),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            Text(
                text = details.title,
                modifier = Modifier.fillMaxWidth(),
                style = ParandeTheme.typography.titleLarge,
                color = colors.textOnSurface,
                textAlign = TextAlign.Right,
            )
            details.episode?.let { episode ->
                Spacer(Modifier.height(2.dp))
                Text(episode, style = ParandeTheme.typography.bodyLarge, color = colors.textOnSurface)
            }
            details.duration?.let { duration ->
                Spacer(Modifier.height(16.dp))
                ParandeChip(text = duration, size = ParandeChipSize.Small)
            }
            details.description?.let { description ->
                Spacer(Modifier.height(16.dp))
                PlayerDescription(description, state.isDescriptionExpanded) {
                    onAction(PlayerContract.Action.DescriptionToggleClicked)
                }
            }
            Spacer(Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ParandeRatingStar(rating = details.rating, modifier = Modifier.size(24.dp))
                    Text(
                        text = stringResource(R.string.player_rating, details.rating, details.ratingCount),
                        style = ParandeTheme.typography.bodyLarge,
                        color = colors.textBrand,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val favoriteLabel = stringResource(if (details.isFavorite) R.string.player_unfavorite else R.string.player_favorite)
                    ParandeIconButton(
                        icon = R.drawable.ic_player_favorite,
                        onClick = { onAction(PlayerContract.Action.FavoriteClicked) },
                        modifier = Modifier.semantics {
                            contentDescription = favoriteLabel
                            selected = details.isFavorite
                        },
                        style = if (details.isFavorite) ParandeButtonStyle.Filled else ParandeButtonStyle.Outline,
                        color = ParandeButtonColor.Secondary,
                        size = ParandeButtonSize.Small,
                        iconGlyphSize = 24.dp,
                    )
                    val downloadLabel = stringResource(R.string.player_download)
                    ParandeIconButton(
                        icon = R.drawable.ic_player_download,
                        onClick = {},
                        modifier = Modifier.semantics { contentDescription = downloadLabel },
                        style = ParandeButtonStyle.Outline,
                        size = ParandeButtonSize.Small,
                        iconGlyphSize = 24.dp,
                    )
                    val shareLabel = stringResource(R.string.player_share)
                    ParandeIconButton(
                        icon = R.drawable.ic_player_share,
                        onClick = { onAction(PlayerContract.Action.ShareClicked) },
                        modifier = Modifier.semantics { contentDescription = shareLabel },
                        style = ParandeButtonStyle.Outline,
                        color = ParandeButtonColor.Tertiary,
                        size = ParandeButtonSize.Small,
                        iconGlyphSize = 24.dp,
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            PlayerSeekbar(state, onAction)
            Spacer(Modifier.height(8.dp))
            PlayerPlaybackButtons(state, onAction, Modifier.align(Alignment.CenterHorizontally))
        }
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(2.dp).background(colors.borderDefault))
    }
}

@Composable
private fun PlayerDescription(description: String, expanded: Boolean, onToggle: () -> Unit) {
    var hasOverflow by remember(description) { mutableStateOf(false) }
    Text(
        text = description,
        modifier = Modifier.fillMaxWidth(),
        style = ParandeTheme.typography.labelTiny,
        color = ParandeTheme.colors.textOnSurface,
        textAlign = TextAlign.Right,
        maxLines = if (expanded) Int.MAX_VALUE else 2,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { if (!expanded) hasOverflow = it.hasVisualOverflow },
    )
    if (hasOverflow || expanded) {
        ParandeButton(
            text = stringResource(if (expanded) R.string.player_show_less else R.string.player_show_more),
            onClick = onToggle,
            style = ParandeButtonStyle.Text,
            size = ParandeButtonSize.Tiny,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerSeekbar(state: PlayerContract.State, onAction: (PlayerContract.Action) -> Unit) {
    var dragPosition by remember(state.details?.favoritePostId) { mutableStateOf<Float?>(null) }
    val duration = state.durationMs.coerceAtLeast(0L)
    val position = dragPosition ?: state.positionMs.toFloat()
    val colors = ParandeTheme.colors
    val seekLabel = stringResource(R.string.player_seek)
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Ltr,
        LocalMinimumInteractiveComponentSize provides Dp.Unspecified,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Slider(
                value = position.coerceIn(0f, duration.coerceAtLeast(1L).toFloat()),
                onValueChange = { dragPosition = it },
                onValueChangeFinished = {
                    dragPosition?.let { onAction(PlayerContract.Action.SeekChanged(it.toLong())) }
                    dragPosition = null
                },
                valueRange = 0f..duration.coerceAtLeast(1L).toFloat(),
                enabled = state.canSeek,
                modifier = Modifier.fillMaxWidth().height(16.dp).semantics { contentDescription = seekLabel },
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
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatPlaybackTime(position.toLong()), style = ParandeTheme.typography.labelSmall, color = colors.textBrand)
                Text(formatPlaybackTime(duration), style = ParandeTheme.typography.labelSmall, color = colors.textBrand)
            }
        }
    }
}

@Composable
private fun PlayerPlaybackButtons(
    state: PlayerContract.State,
    onAction: (PlayerContract.Action) -> Unit,
    modifier: Modifier = Modifier,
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
                style = ParandeButtonStyle.Text,
                enabled = state.canSeek,
                iconGlyphSize = 24.dp,
            )
            ParandeIconButton(
                icon = if (state.playWhenReady) R.drawable.ic_player_pause else R.drawable.ic_player_play_control,
                onClick = { onAction(PlayerContract.Action.PlayClicked()) },
                modifier = Modifier.semantics { contentDescription = playLabel },
                color = ParandeButtonColor.Tertiary,
                size = ParandeButtonSize.Large,
                enabled = state.isControllerConnected,
                loading = state.isRegistering || state.isBuffering,
                iconGlyphSize = 32.dp,
                animateIconChanges = true,
            )
            ParandeIconButton(
                icon = R.drawable.ic_player_forward,
                onClick = { onAction(PlayerContract.Action.SeekByClicked(10_000L)) },
                modifier = Modifier.semantics { contentDescription = forwardLabel },
                style = ParandeButtonStyle.Text,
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

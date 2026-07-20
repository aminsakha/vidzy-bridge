package ir.vidzy.app.feature.player.ui.component

import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import androidx.media3.common.Player
import androidx.media3.common.util.ExperimentalApi
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.material3.indicator.*
import com.mrtdk.glass.GlassBox
import com.mrtdk.glass.GlassBoxScope
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.player.ui.PlayVideoContract
import kotlin.math.roundToInt
import androidx.media3.ui.compose.buttons.PlayPauseButton as MediaPlayPauseButton
import androidx.media3.ui.compose.buttons.SeekBackButton as MediaSeekBackButton
import androidx.media3.ui.compose.buttons.SeekForwardButton as MediaSeekForwardButton

@Composable
fun PlayerTopBar(
    title: String,
    internetState: String,
    visible: Boolean,
    onBackClick: () -> Unit,
) {
    AnimatedVisibility(visible = visible) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors =
                                listOf(Color.Black.copy(alpha = 0.82f), Color.Transparent),
                        ),
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.align(Alignment.CenterStart),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription =
                            stringResource(R.string.player_back_content_description),
                        tint = Color.White,
                    )
                }

                if (internetState.isNotBlank()) {
                    Surface(
                        color = VidzyTheme.colors.brandSecondary,
                        shape =
                            RoundedCornerShape(
                                dimensionResource(R.dimen.corner_radius_normal),
                            ),
                    ) {
                        Text(
                            text = internetState,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            color = VidzyTheme.colors.textBrand,
                            style = VidzyTheme.typography.labelSmall,
                        )
                    }
                }
            }

            Text(
                text = title,
                modifier =
                    Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxWidth(0.55f),
                color = Color.White,
                style = VidzyTheme.typography.paragraphMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(UnstableApi::class, ExperimentalApi::class)
@Composable
fun GlassBoxScope.PlayerBottomControls(
    player: Player?,
    state: PlayVideoContract.State,
    onAction: (PlayVideoContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glassBoxScope = this
    MediaSeekBackButton(player) seekBack@{
        val seekBackEnabled = isEnabled
        val seekBackClick: () -> Unit = { this@seekBack.onClick() }
        MediaPlayPauseButton(player) playPause@{
            val playPauseEnabled = isEnabled
            val showPlayIcon = showPlay
            val playPauseClick: () -> Unit = { this@playPause.onClick() }
            MediaSeekForwardButton(player) seekForward@{
                val seekForwardEnabled = isEnabled
                val seekForwardClick: () -> Unit = { this@seekForward.onClick() }
                val hasPreviousItem = state.currentPlaylistIndex > 0
                val hasNextItem =
                    state.currentPlaylistIndex in (0 until state.playlistSources.lastIndex)
                val controllerVisible = state.controlsVisible || state.isAd
                val visibilityProgress =
                    animateFloatAsState(
                        targetValue = if (controllerVisible) 1f else 0f,
                        animationSpec =
                            tween(
                                durationMillis = CONTROLLER_ANIMATION_DURATION_MS,
                                easing = FastOutSlowInEasing,
                            ),
                        label = "PlayerControllerVisibility",
                    ).value

                Box(
                    modifier =
                        modifier
                            .focusProperties { canFocus = controllerVisible }
                            .conditional(!controllerVisible) { clearAndSetSemantics {} }
                            .placeBelowBounds(visibleFraction = visibilityProgress)
                            .graphicsLayer { alpha = visibilityProgress },
                ) {
                    // GlassBox registers its shader bounds outside this subtree. Animating the
                    // still-composed element keeps those bounds current and avoids a stale
                    // partially hidden shader region when the transition finishes.
                    glassBoxScope.PlayerControllerCard(
                        player = player,
                        isAd = state.isAd,
                        isLoading = state.isLoading,
                        showSettings = state.qualityOptions.size > 1,
                        previousEnabled = player != null && hasPreviousItem,
                        seekBackEnabled = seekBackEnabled,
                        playPauseEnabled = playPauseEnabled,
                        showPlayIcon = showPlayIcon,
                        seekForwardEnabled = seekForwardEnabled,
                        nextEnabled =
                            player != null &&
                                (hasNextItem ||
                                    (state.canRequestNext && !state.isRequestingNext)),
                        onPreviousClick = {
                            onAction(PlayVideoContract.Action.UserInteraction)
                            player?.seekToPreviousMediaItem()
                        },
                        onSeekBackClick = {
                            onAction(PlayVideoContract.Action.UserInteraction)
                            seekBackClick()
                        },
                        onPlayPauseClick = {
                            onAction(PlayVideoContract.Action.UserInteraction)
                            playPauseClick()
                        },
                        onSeekForwardClick = {
                            onAction(PlayVideoContract.Action.UserInteraction)
                            seekForwardClick()
                        },
                        onNextClick = {
                            onAction(PlayVideoContract.Action.UserInteraction)
                            if (hasNextItem) {
                                player?.seekToNextMediaItem()
                            } else {
                                onAction(PlayVideoContract.Action.NextClicked)
                            }
                        },
                        onSettingsClick = {
                            onAction(PlayVideoContract.Action.UserInteraction)
                            onAction(PlayVideoContract.Action.QualityClicked)
                        },
                    ) {
                        onAction(PlayVideoContract.Action.UserInteraction)
                    }
                }
            }
        }
    }
}

private fun Modifier.placeBelowBounds(visibleFraction: Float): Modifier =
    layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val hiddenOffset =
            ((1f - visibleFraction.coerceIn(0f, 1f)) * placeable.height).roundToInt()
        layout(placeable.width, placeable.height) {
            placeable.placeRelative(
                x = 0,
                y = hiddenOffset,
            )
        }
    }

private const val CONTROLLER_ANIMATION_DURATION_MS = 250

@OptIn(UnstableApi::class, ExperimentalApi::class)
@Composable
private fun GlassBoxScope.PlayerControllerCard(
    player: Player?,
    isAd: Boolean,
    isLoading: Boolean,
    showSettings: Boolean,
    previousEnabled: Boolean,
    seekBackEnabled: Boolean,
    playPauseEnabled: Boolean,
    showPlayIcon: Boolean,
    seekForwardEnabled: Boolean,
    nextEnabled: Boolean,
    onPreviousClick: () -> Unit,
    onSeekBackClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onSeekForwardClick: () -> Unit,
    onNextClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onTimelineInteractionFinished: () -> Unit,
) {
    val glassBoxScope = this
    val colors = VidzyTheme.colors
    val progressInteractionSource = remember { MutableInteractionSource() }
    val progressScope = rememberCoroutineScope()
    val controllerShape = RoundedCornerShape(28.dp)

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 18.dp),
    ) {
        glassBoxScope.GlassBox(
            modifier =
                Modifier
                    .fillMaxWidth(),
            blur = 0.86f,
            scale = 0.02f,
            centerDistortion = 0.02f,
            elevation = 12.dp,
            tint = Color.White.copy(alpha = 0.04f),
            darkness = 0.06f,
            warpEdges = 0.08f,
            shape = controllerShape,
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            brush =
                                Brush.verticalGradient(
                                    colors =
                                        listOf(
                                            Color.White.copy(alpha = 0.34f),
                                            Color.White.copy(alpha = 0.12f),
                                            Color.Black.copy(alpha = 0.1f),
                                        ),
                                ),
                            shape = controllerShape,
                        )
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!isAd) {
                    val controls =
                        listOf(
                            PlayerControlButtonSpec(
                                imageVector = Icons.Default.SkipPrevious,
                                contentDescription =
                                    stringResource(R.string.player_previous_content_description),
                                enabled = previousEnabled && !isLoading,
                                size = 40.dp,
                                iconSize = 24.dp,
                                onClick = onPreviousClick,
                            ),
                            PlayerControlButtonSpec(
                                imageVector = Icons.Default.Replay5,
                                contentDescription =
                                    stringResource(
                                        R.string.player_rewind_five_content_description,
                                    ),
                                enabled = seekBackEnabled && !isLoading,
                                size = 36.dp,
                                iconSize = 22.dp,
                                onClick = onSeekBackClick,
                            ),
                            PlayerControlButtonSpec(
                                imageVector =
                                    if (showPlayIcon) {
                                        Icons.Default.PlayArrow
                                    } else {
                                        Icons.Default.Pause
                                    },
                                contentDescription =
                                    stringResource(
                                        if (showPlayIcon) {
                                            R.string.player_play_content_description
                                        } else {
                                            R.string.player_pause_content_description
                                        },
                                    ),
                                enabled = playPauseEnabled && !isLoading,
                                size = 48.dp,
                                iconSize = 30.dp,
                                isPrimary = true,
                                onClick = onPlayPauseClick,
                            ),
                            PlayerControlButtonSpec(
                                imageVector = Icons.Default.Forward5,
                                contentDescription =
                                    stringResource(
                                        R.string.player_forward_five_content_description,
                                    ),
                                enabled = seekForwardEnabled && !isLoading,
                                size = 36.dp,
                                iconSize = 22.dp,
                                onClick = onSeekForwardClick,
                            ),
                            PlayerControlButtonSpec(
                                imageVector = Icons.Default.SkipNext,
                                contentDescription =
                                    stringResource(R.string.player_next_content_description),
                                enabled = nextEnabled && !isLoading,
                                size = 40.dp,
                                iconSize = 24.dp,
                                onClick = onNextClick,
                            ),
                        )
                    val visualControls =
                        if (LocalLayoutDirection.current == LayoutDirection.Rtl) {
                            controls.asReversed()
                        } else {
                            controls
                        }

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            visualControls.forEach { control ->
                                PlayerCircleButton(
                                    imageVector = control.imageVector,
                                    contentDescription = control.contentDescription,
                                    enabled = control.enabled,
                                    size = control.size,
                                    iconSize = control.iconSize,
                                    isPrimary = control.isPrimary,
                                    showEnabledStyleWhenDisabled = isLoading,
                                    onClick = control.onClick,
                                )
                            }
                        }

                        if (showSettings) {
                            PlayerCircleButton(
                                imageVector = Icons.Default.Settings,
                                contentDescription =
                                    stringResource(R.string.player_quality_content_description),
                                enabled = !isLoading,
                                size = 40.dp,
                                iconSize = 24.dp,
                                onClick = onSettingsClick,
                                showEnabledStyleWhenDisabled = isLoading,
                                modifier = Modifier.align(AbsoluteAlignment.CenterRight),
                            )
                        }
                    }
                }

                CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Ltr,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PositionText(player = player, color = colors.textOnSurface)
                        ProgressSlider(
                            player = player,
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp)
                                    .conditional(isAd) {
                                        pointerInput(Unit) {
                                            awaitPointerEventScope {
                                                while (true) {
                                                    val event = awaitPointerEvent()
                                                    event.changes.forEach { it.consume() }
                                                }
                                            }
                                        }
                                    }
                                    .focusProperties { canFocus = !isAd }
                                    .focusable(enabled = !isAd),
                            onValueChangeFinished = onTimelineInteractionFinished,
                            scope = progressScope,
                            colors =
                                SliderDefaults.colors(
                                    thumbColor = colors.brandPrimary,
                                    activeTrackColor = colors.brandPrimary,
                                    inactiveTrackColor = colors.borderVariant,
                                    disabledThumbColor = colors.onSurfaceDisable,
                                    disabledActiveTrackColor = colors.onSurfaceDisable,
                                    disabledInactiveTrackColor = colors.surfaceDisable,
                                ),
                            interactionSource = progressInteractionSource,
                        )
                        DurationText(player = player, color = colors.textOnSurface)
                    }
                }
            }
        }
    }
}

private data class PlayerControlButtonSpec(
    val imageVector: ImageVector,
    val contentDescription: String,
    val enabled: Boolean,
    val size: Dp,
    val iconSize: Dp,
    val onClick: () -> Unit,
    val isPrimary: Boolean = false,
)

@Composable
private fun PlayerCircleButton(
    imageVector: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    size: Dp,
    iconSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = false,
    showEnabledStyleWhenDisabled: Boolean = false,
) {
    val colors = VidzyTheme.colors
    val enabledContainerColor =
        if (isPrimary) colors.brandPrimary else colors.primaryContainer
    val enabledContentColor = if (isPrimary) colors.onPrimary else colors.brandPrimary
    FilledIconButton(
        onClick = onClick,
        modifier = modifier.size(size),
        enabled = enabled,
        shape = CircleShape,
        colors =
            IconButtonDefaults.filledIconButtonColors(
                containerColor = enabledContainerColor,
                contentColor = enabledContentColor,
                disabledContainerColor =
                    if (showEnabledStyleWhenDisabled) {
                        enabledContainerColor
                    } else {
                        colors.surfaceDisable.copy(alpha = 0.7f)
                    },
                disabledContentColor =
                    if (showEnabledStyleWhenDisabled) {
                        enabledContentColor
                    } else {
                        colors.onSurfaceDisable
                    },
            ),
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            modifier = Modifier.size(iconSize),
        )
    }
}

@OptIn(UnstableApi::class, ExperimentalApi::class)
@Preview(name = "Player controller", widthDp = 800, heightDp = 210, showBackground = true)
@Composable
private fun PlayerControllerCardPreview() {
    ProvideVidzyTheme {
        com.mrtdk.glass.GlassContainer(
            modifier = Modifier.fillMaxSize(),
            content = {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF655243),
                                        Color(0xFF8D8A57),
                                        Color(0xFF303D35),
                                    ),
                                ),
                            ),
                )
            },
        ) {
            PlayerControllerCard(
                player = null,
                isAd = false,
                isLoading = false,
                showSettings = true,
                previousEnabled = true,
                seekBackEnabled = true,
                playPauseEnabled = true,
                showPlayIcon = true,
                seekForwardEnabled = true,
                nextEnabled = true,
                onPreviousClick = {},
                onSeekBackClick = {},
                onPlayPauseClick = {},
                onSeekForwardClick = {},
                onNextClick = {},
                onSettingsClick = {},
                onTimelineInteractionFinished = {},
            )
        }
    }
}

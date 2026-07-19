package ir.vidzy.app.feature.player.ui.component

import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.material3.buttons.PlayPauseButton
import androidx.media3.ui.compose.material3.buttons.SeekBackButton
import androidx.media3.ui.compose.material3.buttons.SeekForwardButton
import androidx.media3.ui.compose.material3.indicator.DurationText
import androidx.media3.ui.compose.material3.indicator.PositionText
import androidx.media3.ui.compose.material3.indicator.ProgressSlider
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.player.ui.PlayVideoContract

@Composable
fun PlayerTopBar(
    title: String,
    internetState: String,
    visible: Boolean,
    onBackClick: () -> Unit,
) {
    AnimatedVisibility(visible = visible) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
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
}

@OptIn(UnstableApi::class)
@Composable
fun PlayerBottomControls(
    player: Player?,
    state: PlayVideoContract.State,
    onAction: (PlayVideoContract.Action) -> Unit,
) {
    AnimatedVisibility(visible = state.controlsVisible) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors =
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f)),
                            ),
                        )
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (!state.isAd) {
                    CompositionLocalProvider(LocalContentColor provides Color.White) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SeekBackButton(player = player, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.width(8.dp))
                            PlayPauseButton(player = player, modifier = Modifier.size(56.dp))
                            Spacer(Modifier.width(8.dp))
                            SeekForwardButton(player = player, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.width(8.dp))
                            IconButton(
                                onClick = { onAction(PlayVideoContract.Action.NextClicked) },
                                enabled = player != null,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SkipNext,
                                    contentDescription =
                                        stringResource(R.string.player_next_content_description),
                                    tint = Color.White,
                                )
                            }

                            if (state.qualityOptions.size > 1) {
                                IconButton(
                                    onClick = { onAction(PlayVideoContract.Action.QualityClicked) },
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription =
                                            stringResource(
                                                R.string.player_quality_content_description,
                                            ),
                                        tint = Color.White,
                                    )
                                }
                            }

                            if (state.subtitleOptions.size > 1) {
                                IconButton(
                                    onClick = {
                                        onAction(PlayVideoContract.Action.SubtitlesClicked)
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Subtitles,
                                        contentDescription =
                                            stringResource(
                                                R.string.player_subtitles_content_description,
                                            ),
                                        tint = Color.White,
                                    )
                                }
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    PositionText(player = player, color = Color.White)
                    ProgressSlider(
                        player = player,
                        modifier =
                            Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                                .conditional(state.isAd) {
                                    pointerInput(Unit) {
                                        awaitPointerEventScope {
                                            while (true) {
                                                val event = awaitPointerEvent()
                                                event.changes.forEach { it.consume() }
                                            }
                                        }
                                    }
                                }
                                .focusProperties { canFocus = !state.isAd }
                                .focusable(enabled = !state.isAd),
                    )
                    DurationText(player = player, color = Color.White)
                }
            }
        }
    }
}

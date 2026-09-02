package ir.vidzy.tv.videoPlayer.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.media3.exoplayer.ExoPlayer
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.tv.common.ext.formatVideoTime
import kotlinx.coroutines.delay

@Composable
fun PlayerSeekbar(exoPlayer: ExoPlayer, onControllerVisibilityChanged: (Boolean) -> Unit) {
    var sliderPosition by remember { mutableFloatStateOf(0f) }
    var duration by remember { mutableLongStateOf(0L) }
    var position by remember { mutableLongStateOf(0L) }
    var isFocused by remember { mutableStateOf(false) }
    val color by
    animateColorAsState(
        if (isFocused) VidzyTheme.colors.surfaceCardContainer else VidzyTheme.colors.onSecondary
    )
    val scale by animateFloatAsState(if (isFocused) 1.02f else 1f)

    LaunchedEffect(exoPlayer) {
        while (true) {
            position = exoPlayer.currentPosition
            duration = exoPlayer.duration.takeIf { it > 0 } ?: 0L
            sliderPosition = if (duration > 0) position / duration.toFloat() else 0f
            delay(500)
        }
    }

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = position.formatVideoTime(),
                style = VidzyTheme.typography.labelMedium,
                color = VidzyTheme.colors.textOnPrimary,
            )

            Spacer(Modifier.width(14.dp))

            Slider(
                modifier =
                    Modifier
                        .weight(1f)
                        .onFocusChanged { isFocused = it.isFocused }
                        .graphicsLayer(scaleX = scale, scaleY = scale)
                        .onPreviewKeyEvent { event ->
                            if (isFocused && event.type == KeyEventType.KeyDown) {
                                when (event.key) {
                                    Key.DirectionRight -> {
                                        exoPlayer.seekTo(
                                            (exoPlayer.currentPosition + 10000).coerceAtMost(
                                                exoPlayer.duration
                                            )
                                        )
                                        true
                                    }

                                    Key.DirectionLeft -> {
                                        exoPlayer.seekTo(
                                            (exoPlayer.currentPosition - 10000).coerceAtLeast(0)
                                        )
                                        true
                                    }

                                    else -> false
                                }
                            } else {
                                false
                            }
                        },
                value = sliderPosition,
                colors = SliderDefaults.colors(color, color),
                onValueChange = {
                    sliderPosition = it
                    onControllerVisibilityChanged(true)
                },
                onValueChangeFinished = { exoPlayer.seekTo((sliderPosition * duration).toLong()) },
            )

            Spacer(Modifier.width(14.dp))

            Text(
                text = duration.formatVideoTime(),
                style = VidzyTheme.typography.labelMedium,
                color = VidzyTheme.colors.textOnPrimary,
            )
        }
    }
}

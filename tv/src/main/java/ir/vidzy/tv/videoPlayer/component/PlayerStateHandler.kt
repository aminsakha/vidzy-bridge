package ir.vidzy.tv.videoPlayer.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import ir.vidzy.tv.common.component.loading.Loading

@Composable
fun PlayerStateHandler(exoPlayer: ExoPlayer?, onReady: () -> Unit, onEnded: () -> Unit) {
    var playbackState by remember {
        mutableIntStateOf(exoPlayer?.playbackState ?: Player.STATE_IDLE)
    }

    DisposableEffect(exoPlayer) {
        val listener =
            object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    playbackState = state
                }
            }
        exoPlayer?.addListener(listener)
        onDispose {
            exoPlayer?.release()
            exoPlayer?.removeListener(listener)
        }
    }

    when (playbackState) {
        Player.STATE_BUFFERING -> Loading()

        Player.STATE_READY -> LaunchedEffect(Unit) { onReady() }

        Player.STATE_ENDED -> LaunchedEffect(Unit) { onEnded() }

        Player.STATE_IDLE -> Loading()

        else -> {}
    }
}

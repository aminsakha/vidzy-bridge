package ir.vidzy.tv.videoPlayer.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import ir.vidzy.tv.common.component.loading.Loading

@Composable
fun PlayerStateHandler(exoPlayer: ExoPlayer?, onReady: () -> Unit, onEnded: () -> Unit) {
    var playbackState by remember {
        mutableIntStateOf(exoPlayer?.playbackState ?: Player.STATE_IDLE)
    }

    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(exoPlayer, lifecycleOwner) {
        val listener =
            object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    playbackState = state
                    view.keepScreenOn = exoPlayer?.isPlaying == true
                }

                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    view.keepScreenOn = isPlaying
                }
            }
        exoPlayer?.addListener(listener)

        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    view.keepScreenOn = exoPlayer?.isPlaying == true
                }

                Lifecycle.Event.ON_PAUSE -> {
                    exoPlayer?.pause()
                    view.keepScreenOn = false
                }

                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

        view.keepScreenOn = exoPlayer?.isPlaying == true

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            exoPlayer?.release()
            exoPlayer?.removeListener(listener)
            view.keepScreenOn = false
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

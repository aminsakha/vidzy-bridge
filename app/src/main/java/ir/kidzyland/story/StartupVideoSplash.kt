package ir.kidzyland.story

import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.ContentFrame
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW

@Composable
@OptIn(UnstableApi::class)
internal fun StartupVideoSplash(onFinished: () -> Unit) {
    val context = LocalContext.current
    val finish by rememberUpdatedState(onFinished)
    var player by remember { mutableStateOf<Player?>(null) }

    LifecycleResumeEffect(context) {
        val startupPlayer = ExoPlayer.Builder(context).build()
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) finish()
            }

            override fun onPlayerError(error: PlaybackException) {
                finish()
            }
        }
        val uri = "android.resource://${context.packageName}/${R.raw.startup_video}".toUri()
        startupPlayer.addListener(listener)
        startupPlayer.setMediaItem(MediaItem.fromUri(uri))
        startupPlayer.volume = 0f
        startupPlayer.playWhenReady = true
        player = startupPlayer
        startupPlayer.prepare()

        onPauseOrDispose {
            player = null
            startupPlayer.removeListener(listener)
            startupPlayer.release()
            finish()
        }
    }

    Box(Modifier.fillMaxSize().clipToBounds().background(colorResource(R.color.splash_background))) {
        ContentFrame(
            player = player,
            modifier = Modifier.fillMaxSize(),
            surfaceType = SURFACE_TYPE_TEXTURE_VIEW,
            contentScale = ContentScale.Crop,
            shutter = {},
        )
    }
}

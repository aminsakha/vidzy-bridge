package ir.kidzyland.story

import androidx.annotation.OptIn
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.ContentFrame
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import ir.kidzyland.core.ui.theme.ParandeTheme

@Composable
@OptIn(UnstableApi::class)
internal fun StartupVideoSplash(environment: String?, onFinished: () -> Unit) {
    val context = LocalContext.current
    val finish by rememberUpdatedState(onFinished)
    var player by remember { mutableStateOf<Player?>(null) }
    val labelProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) { labelProgress.animateTo(1f, tween(500, delayMillis = 300)) }

    LifecycleResumeEffect(context) {
        val startupPlayer = ExoPlayer.Builder(context).build()

        fun complete() {
            if (player !== startupPlayer) return
            player = null
            finish()
        }

        player = startupPlayer
        startupPlayer.run {
            addListener(object : Player.Listener {
                override fun onEvents(player: Player, events: Player.Events) {
                    if (player.playbackState == Player.STATE_ENDED || events.contains(Player.EVENT_PLAYER_ERROR)) complete()
                }
            })
            setMediaItem(MediaItem.fromUri("android.resource://${context.packageName}/${R.raw.startup_video}".toUri()))
            volume = 0f
            playWhenReady = true
            prepare()
        }

        onPauseOrDispose {
            startupPlayer.release()
            complete()
        }
    }

    Box(Modifier.fillMaxSize().clipToBounds().background(colorResource(R.color.splash_background))) {
        ContentFrame(
            player = player,
            modifier = Modifier.fillMaxSize(),
            surfaceType = SURFACE_TYPE_TEXTURE_VIEW,
            contentScale = ContentScale.Fit,
            shutter = {},
        )
        Text(
            text = stringResource(R.string.splash_version, BuildConfig.VERSION_NAME) +
                environment?.let { " $it" }.orEmpty(),
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 16.dp)
                .graphicsLayer {
                    alpha = labelProgress.value
                    translationY = size.height * (1f - alpha)
                },
            style = ParandeTheme.typography.bodyMedium,
            color = ParandeTheme.colors.textBrand,
        )
    }
}

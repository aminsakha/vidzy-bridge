package ir.kidzyland.story.feature.player.component

import android.content.ComponentName
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import ir.kidzyland.story.feature.player.model.PlayerSlideUiModel
import ir.kidzyland.story.playback.ui.service.StoryPlaybackService
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.ExecutionException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.ceil

@Composable
internal fun ObserveGalleryPlayback(
    storyId: Long,
    slides: List<PlayerSlideUiModel>,
    onPositionChanged: (positionMs: Long, durationMs: Long, snapToPage: Boolean) -> Unit,
) {
    val context = LocalContext.current.applicationContext
    val lifecycleOwner = LocalLifecycleOwner.current
    val onPosition by rememberUpdatedState(onPositionChanged)

    LaunchedEffect(context, lifecycleOwner, storyId, slides) {
        if (slides.size < 2) return@LaunchedEffect
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            var boundaryJob: Job? = null
            val future = MediaController.Builder(
                context,
                SessionToken(context, ComponentName(context, StoryPlaybackService::class.java)),
            ).setListener(object : MediaController.Listener {
                override fun onDisconnected(controller: MediaController) {
                    boundaryJob?.cancel()
                }
            }).buildAsync()
            var controller: MediaController? = null
            var listener: Player.Listener? = null
            try {
                val player = suspendCancellableCoroutine<MediaController> { continuation ->
                    future.addListener({
                        if (continuation.isActive) {
                            try {
                                continuation.resume(future.get())
                            } catch (error: ExecutionException) {
                                continuation.resumeWithException(error)
                            }
                        }
                    }, ContextCompat.getMainExecutor(context))
                }
                controller = player

                fun isCurrentStory(): Boolean {
                    val item = player.currentMediaItem ?: return false
                    val extras = item.mediaMetadata.extras
                    val id = if (extras?.containsKey(StoryPlaybackService.STORY_ID_EXTRA) == true) {
                        extras.getLong(StoryPlaybackService.STORY_ID_EXTRA)
                    } else {
                        item.mediaId.toLongOrNull()
                    }
                    return id == storyId
                }

                fun synchronize(snapToPage: Boolean = false) {
                    boundaryJob?.cancel()
                    if (!isCurrentStory()) return
                    val durationMs = player.duration.takeIf { it > 0L } ?: return
                    val boundaries = slides.playbackBoundaries(durationMs)
                    onPosition(player.currentPosition.coerceIn(0L, durationMs), durationMs, snapToPage)
                    if (!player.isPlaying) return

                    boundaryJob = launch {
                        while (player.isPlaying && isCurrentStory()) {
                            val positionMs = player.currentPosition.coerceAtLeast(0L)
                            val nextBoundary = boundaries.firstOrNull { it > positionMs } ?: break
                            val waitMs = ceil((nextBoundary - positionMs) / player.playbackParameters.speed.toDouble())
                                .toLong().coerceAtLeast(1L)
                            delay(waitMs)
                            if (player.isPlaying && isCurrentStory()) {
                                onPosition(player.currentPosition.coerceIn(0L, durationMs), durationMs, false)
                            }
                        }
                    }
                }

                listener = object : Player.Listener {
                    override fun onEvents(player: Player, events: Player.Events) {
                        if (!events.containsAny(
                            Player.EVENT_POSITION_DISCONTINUITY,
                            Player.EVENT_MEDIA_ITEM_TRANSITION,
                            Player.EVENT_TIMELINE_CHANGED,
                            Player.EVENT_IS_PLAYING_CHANGED,
                            Player.EVENT_PLAYBACK_STATE_CHANGED,
                            Player.EVENT_PLAYBACK_PARAMETERS_CHANGED,
                        )) return
                        synchronize(
                            snapToPage = !player.isPlaying || events.contains(Player.EVENT_POSITION_DISCONTINUITY),
                        )
                    }
                }
                player.addListener(listener)
                synchronize(snapToPage = true)
                awaitCancellation()
            } catch (_: ExecutionException) {
                // No session is available; keep the gallery manually swipeable.
            } finally {
                boundaryJob?.cancel()
                listener?.let { controller?.removeListener(it) }
                MediaController.releaseFuture(future)
            }
        }
    }
}

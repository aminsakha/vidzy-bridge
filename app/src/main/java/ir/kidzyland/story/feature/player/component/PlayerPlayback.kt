package ir.kidzyland.story.feature.player.component

import android.content.ComponentName
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import ir.kidzyland.domain.base.Error
import ir.kidzyland.story.feature.player.PlayerContract
import ir.kidzyland.story.feature.player.model.PlayerSlideUiModel
import ir.kidzyland.story.mapper.toUiText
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
internal fun rememberPlayerController(
    storyId: Long,
    slides: List<PlayerSlideUiModel>,
    onAction: (PlayerContract.Action) -> Unit,
): MediaController? {
    val context = LocalContext.current.applicationContext
    val lifecycleOwner = LocalLifecycleOwner.current
    val dispatch by rememberUpdatedState(onAction)
    val currentSlides by rememberUpdatedState(slides)
    var connectedController by remember(storyId) { mutableStateOf<MediaController?>(null) }

    LaunchedEffect(context, lifecycleOwner, storyId) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            var boundaryJob: Job? = null
            val future = MediaController.Builder(
                context,
                SessionToken(context, ComponentName(context, StoryPlaybackService::class.java)),
            ).setListener(object : MediaController.Listener {
                override fun onDisconnected(controller: MediaController) {
                    boundaryJob?.cancel()
                    connectedController = null
                    dispatch(PlayerContract.Action.ControllerConnectionChanged(false))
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
                connectedController = player
                dispatch(PlayerContract.Action.ControllerConnectionChanged(true))
                var lastPositionMs = player.currentPosition
                var playedSinceDiscontinuity = false

                fun publish(snapToPage: Boolean) {
                    val current = player.isCurrentStory(storyId)
                    // Other stories keep playing, but their progress/controls never reach this screen.
                    val durationMs = if (current) player.duration.coerceAtLeast(0L) else 0L
                    val positionMs = if (current) player.currentPosition.coerceAtLeast(0L) else 0L
                    if (!current || player.playerError != null) playedSinceDiscontinuity = false
                    if (current && player.isPlaying && positionMs > lastPositionMs && positionMs < durationMs) {
                        playedSinceDiscontinuity = true
                    }
                    lastPositionMs = positionMs
                    dispatch(PlayerContract.Action.PlaybackChanged(
                        positionMs = positionMs,
                        durationMs = durationMs,
                        snapToPage = snapToPage,
                        playWhenReady = current && player.playWhenReady && player.playerError == null &&
                            player.playbackState != Player.STATE_ENDED,
                        isBuffering = current && player.playbackState == Player.STATE_BUFFERING,
                        canSeek = current && durationMs > 0L && player.isCurrentMediaItemSeekable &&
                            player.isCommandAvailable(Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM),
                    ))
                }

                fun synchronize(snapToPage: Boolean = false) {
                    boundaryJob?.cancel()
                    publish(snapToPage)
                    if (!player.isCurrentStory(storyId) || !player.isPlaying) return

                    boundaryJob = launch {
                        while (player.isPlaying && player.isCurrentStory(storyId)) {
                            val positionMs = player.currentPosition.coerceAtLeast(0L)
                            val nextBoundary = currentSlides.playbackBoundaries(player.duration)
                                .firstOrNull { it > positionMs }
                            val waitMs = nextBoundary?.let {
                                ceil((it - positionMs) / player.playbackParameters.speed.toDouble())
                                    .toLong().coerceAtLeast(1L)
                            } ?: 250L
                            // One existing gallery job now also supplies seekbar progress.
                            delay(minOf(250L, waitMs))
                            if (player.isPlaying && player.isCurrentStory(storyId)) {
                                publish(snapToPage = false)
                            }
                        }
                    }
                }

                listener = object : Player.Listener {
                    override fun onPositionDiscontinuity(
                        oldPosition: Player.PositionInfo,
                        newPosition: Player.PositionInfo,
                        reason: Int,
                    ) {
                        // Seeking/repeating must be followed by actual playback, not just an ended position.
                        playedSinceDiscontinuity = false
                        lastPositionMs = newPosition.positionMs
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        playedSinceDiscontinuity = false
                        if (player.isCurrentStory(storyId)) {
                            dispatch(PlayerContract.Action.PlaybackFailed(Error.Unknown.toUiText()))
                        }
                    }

                    override fun onEvents(player: Player, events: Player.Events) {
                        if (events.contains(Player.EVENT_PLAYBACK_STATE_CHANGED) &&
                            player.playbackState == Player.STATE_ENDED
                        ) {
                            if (playedSinceDiscontinuity && player.isCurrentStory(storyId) &&
                                player.playWhenReady && player.playerError == null && player.duration > 0L &&
                                !events.contains(Player.EVENT_POSITION_DISCONTINUITY) &&
                                lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
                            ) {
                                dispatch(PlayerContract.Action.PlaybackCompleted)
                            }
                            playedSinceDiscontinuity = false
                        }
                        if (!events.containsAny(
                            Player.EVENT_POSITION_DISCONTINUITY,
                            Player.EVENT_MEDIA_ITEM_TRANSITION,
                            Player.EVENT_TIMELINE_CHANGED,
                            Player.EVENT_IS_PLAYING_CHANGED,
                            Player.EVENT_PLAYBACK_STATE_CHANGED,
                            Player.EVENT_PLAYBACK_PARAMETERS_CHANGED,
                            Player.EVENT_PLAY_WHEN_READY_CHANGED,
                            Player.EVENT_AVAILABLE_COMMANDS_CHANGED,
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
                dispatch(PlayerContract.Action.PlaybackFailed(Error.Unknown.toUiText()))
            } finally {
                connectedController = null
                dispatch(PlayerContract.Action.ControllerConnectionChanged(false))
                boundaryJob?.cancel()
                listener?.let { controller?.removeListener(it) }
                MediaController.releaseFuture(future)
            }
        }
    }
    return connectedController
}

internal fun Player.isCurrentStory(storyId: Long): Boolean {
    val item = currentMediaItem ?: return false
    val extras = item.mediaMetadata.extras
    val id = if (extras?.containsKey(StoryPlaybackService.STORY_ID_EXTRA) == true) {
        extras.getLong(StoryPlaybackService.STORY_ID_EXTRA)
    } else item.mediaId.toLongOrNull()
    return id == storyId
}

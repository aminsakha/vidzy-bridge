@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package ir.kidzyland.story.playback

import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.os.Looper
import androidx.annotation.MainThread
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.story.di.ApplicationScope
import ir.kidzyland.story.playback.ui.service.StoryPlaybackService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.time.Duration.Companion.milliseconds

@Singleton
class StoryPlaybackController @Inject constructor(
    @ApplicationContext private val context: Context,
    @ApplicationScope private val applicationScope: CoroutineScope,
) {
    data class State(
        val connected: Boolean = false,
        val storyId: Long? = null,
        val positionMs: Long = 0L,
        val durationMs: Long = 0L,
        val snapToPage: Boolean = false,
        val playWhenReady: Boolean = false,
        val isBuffering: Boolean = false,
        val canSeek: Boolean = false,
    )

    sealed interface Event {
        val storyId: Long?

        data class Completed(override val storyId: Long) : Event
        data class Failed(override val storyId: Long?) : Event
    }

    private val mutableState = MutableStateFlow(State())
    val state = mutableState.asStateFlow()
    private val mutableEvents = MutableSharedFlow<Event>(extraBufferCapacity = 16)
    val events = mutableEvents.asSharedFlow()
    private var controller: MediaController? = null
    private var connectionJob: Job? = null
    private var connectionReady: CompletableDeferred<Boolean>? = null
    private var pendingStart: Pair<Long, Long>? = null

    init {
        applicationScope.launch(Dispatchers.Main.immediate) {
            mutableState.subscriptionCount.map { it > 0 }.distinctUntilChanged().collect { observed ->
                if (observed) connectIfNeeded() else connectionJob?.cancelAndJoin()
            }
        }
    }

    @MainThread
    fun connectIfNeeded() {
        if (connectionJob?.isCompleted == false || mutableState.subscriptionCount.value == 0) return

        val ready = CompletableDeferred<Boolean>()
        connectionReady = ready
        connectionJob = applicationScope.launch(Dispatchers.Main.immediate, start = CoroutineStart.LAZY) {
            try {
                connect(ready)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                mutableEvents.tryEmit(Event.Failed(null))
            } finally {
                ready.complete(false)
            }
        }
        connectionJob?.start()
    }

    @MainThread
    suspend fun awaitConnection(): Boolean {
        if (controller?.isConnected == true) return true
        connectIfNeeded()
        return connectionReady?.await() == true && controller?.isConnected == true
    }

    @MainThread
    fun isCurrentStory(storyId: Long): Boolean = controller?.currentMediaItem.storyId() == storyId

    @MainThread
    fun togglePlayback(story: Story, url: String?, download: DownloadRequest? = null) {
        val player = controller ?: return
        if (mutableState.subscriptionCount.value == 0) return
        if (isCurrentStory(story.entityId) && player.playWhenReady && player.playerError == null &&
            player.playbackState != Player.STATE_ENDED
        ) {
            player.pause()
        } else {
            play(story, url, download)
        }
    }

    @MainThread
    fun play(
        story: Story,
        url: String?,
        download: DownloadRequest? = null,
        startPositionMs: Long? = null,
    ): Boolean {
        val player = controller ?: return false
        if (mutableState.subscriptionCount.value == 0) return false
        if (pendingStart?.first != story.entityId) pendingStart = null
        val start = startPositionMs ?: pendingStart?.second
        if (start != null) player.pause()
        if (!isCurrentStory(story.entityId) ||
            (download != null && (
                player.currentMediaItem?.localConfiguration?.uri != download.uri ||
                    player.currentMediaItem?.localConfiguration?.customCacheKey != download.customCacheKey
                ))
        ) {
            val mediaItem = download?.toMediaItem()?.buildUpon()
                ?: MediaItem.Builder().setUri(url ?: return false).setMimeType(MimeTypes.APPLICATION_M3U8)
            player.setMediaItem(
                mediaItem
                    .setMediaId(story.entityId.toString())
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(story.persianName.orEmpty())
                            .setArtist(story.author)
                            .setAlbumTitle(story.collectionPersianName)
                            .setDescription(story.aboutStory?.takeIf(String::isNotBlank))
                            .setArtworkUri((story.previewImage ?: story.coverImage)?.toUri())
                            .setExtras(Bundle().apply { putLong(StoryPlaybackService.STORY_ID_EXTRA, story.entityId) })
                            .build(),
                    )
                    .build(),
                0L,
            )
            pendingStart = start?.let { story.entityId to it }
            player.prepare()
        } else {
            pendingStart = start?.let { story.entityId to it }
            if (player.playerError != null || player.playbackState == Player.STATE_IDLE) player.prepare()
            if (player.playbackState == Player.STATE_ENDED && pendingStart == null) player.seekTo(0L)
        }
        if (pendingStart == null) player.play() else applyPendingStart(player)
        return true
    }

    private fun applyPendingStart(player: Player) {
        val (storyId, positionMs) = pendingStart ?: return
        val playbackState = player.playbackState
        if (player.currentMediaItem.storyId() != storyId ||
            (playbackState != Player.STATE_READY && playbackState != Player.STATE_ENDED)
        ) return
        pendingStart = null
        if (player.isCurrentMediaItemSeekable &&
            player.isCommandAvailable(Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM)
        ) {
            val duration = player.duration
            player.seekTo(if (duration > 0L) positionMs.coerceAtMost(duration - 1L) else positionMs)
        }
        player.play()
    }

    @MainThread
    fun seekTo(storyId: Long, positionMs: Long) {
        val player = controller ?: return
        if (isCurrentStory(storyId) && player.duration > 0L && player.isCurrentMediaItemSeekable &&
            player.isCommandAvailable(Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM)
        ) {
            player.seekTo(positionMs.coerceIn(0L, player.duration))
        }
    }

    @MainThread
    fun seekBy(storyId: Long, offsetMs: Long) {
        val player = controller ?: return
        seekTo(storyId, player.currentPosition + offsetMs)
    }

    private suspend fun connect(ready: CompletableDeferred<Boolean>): Nothing = coroutineScope {
        val sessionJob = coroutineContext.job
        var progressJob: Job? = null
        val future = MediaController.Builder(
            context,
            SessionToken(context, ComponentName(context, StoryPlaybackService::class.java)),
        ).setApplicationLooper(Looper.getMainLooper())
            .setListener(object : MediaController.Listener {
                override fun onDisconnected(controller: MediaController) {
                    if (this@StoryPlaybackController.controller === controller) sessionJob.cancel()
                }
            }).buildAsync()
        var player: MediaController? = null
        var listener: Player.Listener? = null
        try {
            val connected = awaitController(future)
            check(connected.isConnected)
            player = connected
            controller = connected
            var lastPositionMs = connected.currentPosition
            var playedSinceDiscontinuity = false

            fun publish(snapToPage: Boolean) {
                val durationMs = connected.duration.coerceAtLeast(0L)
                val positionMs = connected.currentPosition.coerceAtLeast(0L)
                if (connected.playerError != null) playedSinceDiscontinuity = false
                if (connected.isPlaying && positionMs > lastPositionMs && positionMs < durationMs) {
                    playedSinceDiscontinuity = true
                }
                lastPositionMs = positionMs
                mutableState.value = State(
                    connected = true,
                    storyId = connected.currentMediaItem.storyId(),
                    positionMs = positionMs,
                    durationMs = durationMs,
                    snapToPage = snapToPage,
                    playWhenReady = connected.playWhenReady && connected.playerError == null &&
                        connected.playbackState != Player.STATE_ENDED,
                    isBuffering = connected.playerError == null && connected.playbackState == Player.STATE_BUFFERING,
                    canSeek = durationMs > 0L && connected.isCurrentMediaItemSeekable &&
                        connected.isCommandAvailable(Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM),
                )
            }

            fun synchronize(snapToPage: Boolean = false) {
                progressJob?.cancel()
                publish(snapToPage)
                if (!connected.isPlaying) return
                progressJob = launch {
                    while (connected.isPlaying) {
                        delay(250.milliseconds)
                        if (connected.isPlaying) publish(snapToPage = false)
                    }
                }
            }

            listener = object : Player.Listener {
                override fun onPositionDiscontinuity(
                    oldPosition: Player.PositionInfo,
                    newPosition: Player.PositionInfo,
                    reason: Int,
                ) {
                    playedSinceDiscontinuity = false
                    lastPositionMs = newPosition.positionMs
                }

                override fun onPlayerError(error: PlaybackException) {
                    playedSinceDiscontinuity = false
                    publish(snapToPage = false)
                    mutableEvents.tryEmit(Event.Failed(connected.currentMediaItem.storyId()))
                }

                override fun onEvents(player: Player, events: Player.Events) {
                    if (events.contains(Player.EVENT_MEDIA_ITEM_TRANSITION) && player.currentMediaItem == null) {
                        pendingStart = null
                    }
                    applyPendingStart(player)
                    if (events.contains(Player.EVENT_PLAYBACK_STATE_CHANGED) &&
                        player.playbackState == Player.STATE_ENDED
                    ) {
                        val storyId = player.currentMediaItem.storyId()
                        if (playedSinceDiscontinuity && storyId != null && player.playWhenReady &&
                            player.playerError == null && player.duration > 0L &&
                            !events.contains(Player.EVENT_POSITION_DISCONTINUITY)
                        ) {
                            mutableEvents.tryEmit(Event.Completed(storyId))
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
                    synchronize(!player.isPlaying || events.contains(Player.EVENT_POSITION_DISCONTINUITY))
                }
            }
            connected.addListener(listener)
            synchronize(snapToPage = true)
            ready.complete(true)
            awaitCancellation()
        } finally {
            progressJob?.cancel()
            listener?.let { player?.removeListener(it) }
            disconnect()
            MediaController.releaseFuture(future)
        }
    }

    suspend fun stopAndClear() {
        pendingStart = null
        val current = controller
        if (current != null) {
            current.stop()
            current.clearMediaItems()
            return
        }
        val future = MediaController.Builder(
            context,
            SessionToken(context, ComponentName(context, StoryPlaybackService::class.java)),
        ).setApplicationLooper(Looper.getMainLooper()).buildAsync()
        try {
            val player = awaitController(future)
            player.stop()
            player.clearMediaItems()
        } finally {
            MediaController.releaseFuture(future)
        }
    }

    private suspend fun awaitController(future: com.google.common.util.concurrent.ListenableFuture<MediaController>) =
        suspendCancellableCoroutine<MediaController> { continuation ->
            future.addListener({
                if (continuation.isActive) {
                    try {
                        continuation.resume(future.get())
                    } catch (error: Exception) {
                        continuation.resumeWithException(error)
                    }
                }
            }, ContextCompat.getMainExecutor(context))
        }

    private fun disconnect() {
        pendingStart = null
        controller = null
        mutableState.value = mutableState.value.copy(
            connected = false,
            playWhenReady = false,
            isBuffering = false,
            canSeek = false,
        )
    }
}

private fun MediaItem?.storyId(): Long? {
    val extras = this?.mediaMetadata?.extras
    return if (extras?.containsKey(StoryPlaybackService.STORY_ID_EXTRA) == true) {
        extras.getLong(StoryPlaybackService.STORY_ID_EXTRA)
    } else this?.mediaId?.toLongOrNull()
}

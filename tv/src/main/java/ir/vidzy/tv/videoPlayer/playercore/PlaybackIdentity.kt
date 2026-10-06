package ir.vidzy.tv.videoPlayer.playercore

import androidx.annotation.OptIn
import androidx.media3.common.Timeline
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.analytics.AnalyticsListener

internal data class PlaybackIdentity(
    val sourceKey: Long,
    val entityId: Long,
    val isPlaylistItem: Boolean,
)

internal fun String.toPlaybackIdentity(): PlaybackIdentity? {
    val parts = split(':')
    if (parts.size != 3) return null
    val mediaType = parts[0]
    val sourceKey = parts[1].toLongOrNull() ?: return null
    val entityId = parts[2].toLongOrNull() ?: return null
    return PlaybackIdentity(
        sourceKey = sourceKey,
        entityId = entityId,
        isPlaylistItem = mediaType != MEDIA_TYPE_AD,
    )
}

@OptIn(UnstableApi::class)
internal fun AnalyticsListener.EventTime.playbackIdentity(): PlaybackIdentity? {
    if (windowIndex !in 0 until timeline.windowCount) return null
    val mediaItem = timeline.getWindow(windowIndex, Timeline.Window()).mediaItem
    return mediaItem.mediaId.toPlaybackIdentity()
}

private const val MEDIA_TYPE_AD = "ad"

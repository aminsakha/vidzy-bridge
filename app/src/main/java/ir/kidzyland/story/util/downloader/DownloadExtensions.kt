@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package ir.kidzyland.story.util.downloader

import androidx.annotation.OptIn
import androidx.core.net.toUri
import androidx.media3.common.C
import androidx.media3.exoplayer.offline.Download
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.domain.models.story.DownloadEntry
import ir.kidzyland.domain.models.story.DownloadEntry.Status
import ir.kidzyland.domain.util.toImageUrl
import kotlin.math.roundToInt

fun Download.getMetadata(): DownloadMetadata? = DownloadMetadata.fromRequestData(request.data)

fun Download.getEntityId(): Long? = getMetadata()?.entityId ?: request.id.toLongOrNull()

fun Download.getAudioHash(): String {
    val metadata = getMetadata()
    return metadata?.audioHash.orEmpty()
}

fun Download.getProgressPercent(): Int? {
    val percent = percentDownloaded
    if (percent.isFinite() && percent >= 0f) {
        return percent.roundToInt().coerceIn(0, 100)
    }

    val totalSize = if (contentLength == C.LENGTH_UNSET.toLong()) 0L else contentLength
    if (totalSize <= 0L) return null
    val computedPercent = (bytesDownloaded.toDouble() * 100 / totalSize).roundToInt()
    return computedPercent.coerceIn(0, 100)
}

internal fun String?.resolveDownloadThumbnail(): String? =
    this?.takeIf { it.toUri().scheme != null } ?: toImageUrl(RuntimeConfig.env.imageBaseUrl)

internal fun Download.toDomain(): DownloadEntry {
    val metadata = getMetadata()
    return DownloadEntry(
        id = request.id,
        entityId = metadata?.entityId ?: request.id.toLongOrNull(),
        title = metadata?.title,
        thumbnailUrl = metadata?.thumbnail.resolveDownloadThumbnail(),
        episode = metadata?.episode,
        status = when (state) {
            Download.STATE_DOWNLOADING -> Status.Downloading
            Download.STATE_STOPPED -> Status.Paused
            Download.STATE_FAILED -> Status.Failed
            Download.STATE_COMPLETED -> Status.Completed
            else -> Status.Queued
        },
        progress = getProgressPercent(),
    )
}

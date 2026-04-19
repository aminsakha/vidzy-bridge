@file:OptIn(UnstableApi::class)

package ir.vidzy.app.util.downloader

import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.Download
import kotlin.math.roundToInt

fun Download.getMetadata(): DownloadMetadata? = DownloadMetadata.Companion.fromRequestData(request.data)

fun Download.getEntityId(): Long {
    val metadata = getMetadata()
    if (metadata != null && metadata.entityId != 0L) return metadata.entityId
    return request.id.toLongOrNull() ?: 0L
}

fun Download.getAudioHash(): String {
    val metadata = getMetadata()
    return metadata?.videoHash.orEmpty()
}

fun Download.getProgressPercent(): Int? {
    val percent = percentDownloaded
    if (percent != C.PERCENTAGE_UNSET.toFloat()) {
        return percent.roundToInt().coerceIn(0, 100)
    }

    val totalSize = if (contentLength == C.LENGTH_UNSET.toLong()) 0L else contentLength
    if (totalSize <= 0L) return null
    val computedPercent = (bytesDownloaded * 100L / totalSize).toInt()
    return computedPercent.coerceIn(0, 100)
}

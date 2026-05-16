package ir.vidzy.downloader.data

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.Download
import ir.vidzy.domain.model.DownloadState
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Video
import ir.vidzy.downloader.DownloadMetadata
import ir.vidzy.downloader.getEntityId

@OptIn(UnstableApi::class)
internal fun Download.toVideo(): Video {
    val metadata = DownloadMetadata.fromRequestData(this.request.data)
    val state =
        when (this.state) {
            Download.STATE_DOWNLOADING,
            Download.STATE_QUEUED,
            Download.STATE_RESTARTING -> {
                DownloadState.IS_DOWNLOADING
            }

            Download.STATE_COMPLETED -> {
                DownloadState.DOWNLOAD_COMPLETED
            }

            Download.STATE_STOPPED -> {
                DownloadState.IS_PAUSED
            }

            Download.STATE_FAILED -> {
                DownloadState.HAS_ERROR
            }

            else -> {
                DownloadState.IS_PAUSED
            }
        }

    val totalSize = if (this.contentLength == C.LENGTH_UNSET.toLong()) 0L else this.contentLength

    return Video(
        postId = 0,
        entityId = metadata?.entityId ?: getEntityId(),
        type = ProductType.Film,
        thumbnail = metadata?.thumbnail,
        videoHash = metadata?.videoHash ?: "",
        name = metadata?.title ?: "",
        isFaved = false,
        ageRange = null,
        duration = null,
        description = null,
        download = this.toDomain(state, totalSize),
    )
}

@OptIn(UnstableApi::class)
internal fun Download.toDomain(
    state: DownloadState,
    totalSize: Long,
): ir.vidzy.domain.model.Download =
    ir.vidzy.domain.model.Download(
        downloadState = state,
        downloadedBytes = bytesDownloaded,
        size = totalSize,
        downloadLink = request.uri.toString(),
        downloadId = null,
        percentDownloaded = percentDownloaded,
    )

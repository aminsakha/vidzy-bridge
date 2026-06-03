package ir.vidzy.tv.download.component.model

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.Download
import ir.vidzy.domain.model.ProductType
import ir.vidzy.downloader.DownloadMetadata
import ir.vidzy.downloader.getEntityId
import ir.vidzy.tv.coreUi.model.DownloadStateUiModel

data class DownloadVideoItemModel(
    val videoId: Long,
    val image: String?,
    val title: String,
    val type: ProductType?,
    var videoHash: String?,
    var downloadLink: String?,
    val downloadState: DownloadStateUiModel?,
    var downloadedBytes: Long? = 0,
    val size: Long? = 0,
    var downloadId: Int? = 0,
    var percentDownloaded: Float? = 0f,
)

@OptIn(UnstableApi::class)
fun Download.toDownloadVideoItemModel(): DownloadVideoItemModel {
    val metadata = DownloadMetadata.fromRequestData(this.request.data)
    val state =
        when (this.state) {
            Download.STATE_DOWNLOADING,
            Download.STATE_QUEUED,
            Download.STATE_RESTARTING -> {
                DownloadStateUiModel.IS_DOWNLOADING
            }

            Download.STATE_COMPLETED -> {
                DownloadStateUiModel.DOWNLOAD_COMPLETED
            }

            Download.STATE_STOPPED -> {
                DownloadStateUiModel.IS_PAUSED
            }

            Download.STATE_FAILED -> {
                DownloadStateUiModel.HAS_ERROR
            }

            else -> {
                DownloadStateUiModel.IS_PAUSED
            }
        }

    val totalSize = if (this.contentLength == C.LENGTH_UNSET.toLong()) 0L else this.contentLength

    return DownloadVideoItemModel(
        videoId = metadata?.entityId ?: getEntityId(),
        image = metadata?.thumbnail,
        title = metadata?.title ?: "",
        videoHash = metadata?.videoHash ?: "",
        type = ProductType.Film,
        downloadLink = request.uri.toString(),
        downloadState = state,
        downloadedBytes = bytesDownloaded,
        size = totalSize,
        downloadId = getEntityId().toInt(),
        percentDownloaded = percentDownloaded,
    )
}

package ir.vidzy.app.feature.download.model

import android.os.Parcelable
import androidx.media3.common.C
import androidx.media3.exoplayer.offline.Download
import ir.vidzy.downloader.getEntityId
import kotlinx.parcelize.Parcelize

@Parcelize
data class DownloadUiModel(
    var downloadId: Int? = 0,
    var downloadLink: String? = null,
    val downloadState: DownloadStateUiModel? = null,
    var downloadedBytes: Long? = 0,
    val size: Long? = 0,
    var percentDownloaded: Float = 0f,
) : Parcelable

internal fun Download.toDownloadUiModel(): DownloadUiModel {
    val totalSize = if (this.contentLength == C.LENGTH_UNSET.toLong()) 0L else this.contentLength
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

    return DownloadUiModel(
        downloadId = getEntityId().toInt(),
        downloadLink = request.uri.toString(),
        downloadState = state,
        downloadedBytes = bytesDownloaded,
        size = totalSize,
        percentDownloaded = percentDownloaded,
    )
}

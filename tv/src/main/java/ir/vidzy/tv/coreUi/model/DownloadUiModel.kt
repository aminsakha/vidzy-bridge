package ir.vidzy.tv.coreUi.model

import android.os.Parcelable
import ir.vidzy.domain.model.Download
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

internal fun Download.toDownloadUiModel(): DownloadUiModel =
    DownloadUiModel(
        downloadId = downloadId,
        downloadLink = downloadLink,
        downloadState = downloadState?.toPresentation(),
        downloadedBytes = downloadedBytes,
        size = size,
        percentDownloaded = percentDownloaded,
    )

internal fun DownloadUiModel.toDownload(): Download =
    Download(
        downloadId = downloadId,
        downloadLink = downloadLink,
        downloadState = downloadState?.toDomain(),
        downloadedBytes = downloadedBytes,
        size = size,
        percentDownloaded = percentDownloaded,
    )

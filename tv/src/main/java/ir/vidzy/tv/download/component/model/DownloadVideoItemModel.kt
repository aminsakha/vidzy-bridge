package ir.vidzy.tv.download.component.model

import ir.vidzy.domain.model.DownloadState
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Video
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

fun Video.toDownloadVideoItemModel(): DownloadVideoItemModel =
    DownloadVideoItemModel(
        videoId = entityId,
        image = thumbnail,
        title = name,
        videoHash = videoHash,
        type = type,
        downloadLink = download?.downloadLink,
        downloadState = download?.downloadState?.toPresentation(),
        downloadedBytes = download?.downloadedBytes,
        size = download?.size,
        downloadId = download?.downloadId,
        percentDownloaded = download?.percentDownloaded,
    )

internal fun DownloadState.toPresentation(): DownloadStateUiModel =
    when (this) {
        DownloadState.DOWNLOAD_COMPLETED -> DownloadStateUiModel.DOWNLOAD_COMPLETED
        DownloadState.IS_DOWNLOADING -> DownloadStateUiModel.IS_DOWNLOADING
        DownloadState.IS_PAUSED -> DownloadStateUiModel.IS_PAUSED
        DownloadState.HAS_ERROR -> DownloadStateUiModel.HAS_ERROR
    }

internal fun DownloadStateUiModel.toDomain(): DownloadState =
    when (this) {
        DownloadStateUiModel.DOWNLOAD_COMPLETED -> DownloadState.DOWNLOAD_COMPLETED
        DownloadStateUiModel.IS_DOWNLOADING -> DownloadState.IS_DOWNLOADING
        DownloadStateUiModel.IS_PAUSED -> DownloadState.IS_PAUSED
        DownloadStateUiModel.HAS_ERROR -> DownloadState.HAS_ERROR
    }

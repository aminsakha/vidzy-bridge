package ir.vidzy.tv.download.component.model

import ir.vidzy.domain.model.ProductType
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
    var percentDownloaded: Float = 0f,
)

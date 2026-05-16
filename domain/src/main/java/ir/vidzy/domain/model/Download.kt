package ir.vidzy.domain.model

data class Download(
    var downloadId: Int? = 0,
    var downloadLink: String? = null,
    val downloadState: DownloadState? = null,
    var downloadedBytes: Long? = 0,
    val size: Long? = 0,
    var percentDownloaded: Float = 0f,
)

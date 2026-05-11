package ir.vidzy.domain.model

data class Video(
    val postId: Long,
    val entityId: Long,
    val type: ProductType,
    val name: String,
    val description: String?,
    val thumbnail: String?,
    val isFaved: Boolean,
    val videoHash: String?,
    val ageRange: Int?,
    val duration: Int?,
    var downloadLink: String? = null,
    val downloadState: DownloadState? = null,
    var downloadedBytes: Long? = 0,
    val size: Long? = 0,
    var downloadId: Int? = 0,
    var percentDownloaded: Float = 0f,
)

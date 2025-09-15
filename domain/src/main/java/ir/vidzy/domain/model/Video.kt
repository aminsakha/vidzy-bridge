package ir.vidzy.domain.model


data class Video(
    override val postId: Long,
    override val entityId: Long,
    override val type: ProductType,
    override val name: String,
    override val description: String?,
    override val price: Int,
    override val thumbnail: String?,
    val isFaved: Boolean,
    val videoHash: String?,
    val ageRange: Int?,
    val publishYear: Long?,
    val order: Long,
    val duration: Int?,
    val downloadState: DownloadState?,
    var downloadedBytes: Long? = 0,
    val size: Long? = 0,
    var downloadLink: String? = null,
    val phoneNumber: String? = null,
    val downloadId: Int = 0
) : Product(), java.io.Serializable {


    fun isDownloaded() = downloadState == DownloadState.DOWNLOAD_COMPLETED
}

enum class DownloadState(val value: Int) {
    DOWNLOAD_COMPLETED(0),
    IS_DOWNLOADING(1),
    IS_PAUSED(2),
    HAS_ERROR(3)
}


data class VideoGroup(val title: String, val items: List<Video>)
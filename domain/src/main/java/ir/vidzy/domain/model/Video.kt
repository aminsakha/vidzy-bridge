package ir.vidzy.domain.model


data class Video(
    override val postId: Long,
    override val entityId: Long,
    override val type: ProductType,
    override val name: String,
    override val description: String?,
    override val price: Int,
    override val hasSubscription: Boolean,
    override val thumbnail: String?,
    val isFaved: Boolean,
    val videoHash: String?,
    val downloadId: String?,
    val isDownloaded: Boolean?,
    val downloadedBytes: Long? = 0,
    val allBytes: Long? = 0,
    val downloadLink: String? = null
) : Product()

data class VideoGroup(val title: String, val items: List<Video>)
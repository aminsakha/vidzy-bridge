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
    val videoHash: String?
) : Product()

data class VideoGroup(val title: String, val tagName: String, val items: List<Video>)
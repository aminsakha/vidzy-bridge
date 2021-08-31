package ir.vidzy.domain.model

data class Season(
    override val postId: Long,
    override val entityId: Long,
    override val name: String,
    override val description: String,
    override val price: Int,
    override val thumbnail: String?,
    var episodes: List<Video>?
) : Product()
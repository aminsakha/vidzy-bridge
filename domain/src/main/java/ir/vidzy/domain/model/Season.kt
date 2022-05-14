package ir.vidzy.domain.model

data class Season(
    override val postId: Long,
    override val entityId: Long,
    override val type: ProductType = ProductType.Season,
    override val name: String,
    override val description: String?,
    override val price: Int,
    override val hasSubscription: Boolean,
    override val thumbnail: String?,
    var episodes: List<Video>?
) : Product()
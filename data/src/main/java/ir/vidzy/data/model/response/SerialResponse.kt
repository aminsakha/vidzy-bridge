package ir.vidzy.data.model.response

data class SerialItem(
    override val postId: Long,
    override val entityId: Long,
    override val name: String,
    override val description: String,
    override val price: Int,
    override val thumbnailImageHash: String
) : ProductItem()

data class SeasonItem(
    override val postId: Long,
    override val entityId: Long,
    override val name: String,
    override val description: String,
    override val price: Int,
    override val thumbnailImageHash: String,
    var episodes: List<VideoItem>?
) : ProductItem()

data class VideoItem(
    override val postId: Long,
    override val entityId: Long,
    override val name: String,
    override val description: String,
    override val price: Int,
    override val thumbnailImageHash: String,
    val videoHash: String
) : ProductItem()
package ir.vidzy.data.model.response

data class SerialItem(
    override val entityId: Long,
    override val name: String,
    override val description: String,
    override val price: Int,
    override val thumbnailImageHash: String
) : ProductItem()

data class SeasonItem(
    override val entityId: Long,
    override val name: String,
    override val description: String,
    override val price: Int,
    override val thumbnailImageHash: String
) : ProductItem()

data class EpisodeItem(
    override val entityId: Long,
    override val name: String,
    override val description: String,
    override val price: Int,
    override val thumbnailImageHash: String
) : ProductItem()
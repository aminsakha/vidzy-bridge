package ir.vidzy.domain.model


data class Episode(
    override val entityId: Long,
    override val name: String,
    override val description: String,
    override val price: Int,
    override val thumbnail: String,
    val videoHash: String
) : Product()
package ir.vidzy.domain.model

data class Serial(
    override val postId: Long,
    override val entityId: Long,
    override val type: ProductType = ProductType.Serial,
    override val name: String,
    override val description: String?,
    override val price: Int,
    override val hasSubscription: Boolean,
    override val thumbnail: String?,
    val ageRange:Int
) : Product()
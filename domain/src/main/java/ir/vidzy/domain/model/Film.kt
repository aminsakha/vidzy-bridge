package ir.vidzy.domain.model

data class Film(
    override val postId: Long,
    override val entityId: Long,
    override val type: ProductType = ProductType.Film,
    override val name: String,
    override val description: String?,
    override val price: Int,
    override val hasSubscription: Boolean,
    override val thumbnail: String?,
    val isFaved: Boolean,
    val ageRange: Int,
    val publishYear: Long,
    val order: Int
) : Product()
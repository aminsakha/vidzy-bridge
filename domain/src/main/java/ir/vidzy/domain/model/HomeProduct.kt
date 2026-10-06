package ir.vidzy.domain.model

data class HomeProduct(
    val entityId: Long,
    val postId: Long,
    val type: ProductType?,
    val name: String,
    val description: String?,
    val thumbnail: String?,
    val isFaved: Boolean,
    val videoHash: String?,
    val jsonAnimationHash: String?,
    val link: String?,
    val gifHash: String?,
    val ageRange: Int?,
    val desktopCover: String?
)

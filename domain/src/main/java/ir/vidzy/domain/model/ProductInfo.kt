package ir.vidzy.domain.model

data class ProductInfo(
    var disliked: Boolean,
    val entityId: Long,
    var liked: Boolean,
    var numOfDisLikes: Int,
    var numOfLikes: Int,
    val postId: Long,
)


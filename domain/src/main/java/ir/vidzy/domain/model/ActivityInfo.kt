package ir.vidzy.domain.model

data class ActivityInfo(
    var disliked: Boolean,
    val entityId: Long,
    var liked: Boolean,
    var numOfDisLikes: Int,
    var numOfLikes: Int,
    val postId: Long,
)
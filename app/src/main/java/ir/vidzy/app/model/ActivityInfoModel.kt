package ir.vidzy.app.model

data class ActivityInfoModel(
    val disliked: Boolean,
    val entityId: Long,
    val liked: Boolean,
    val numOfDisLikes: Int,
    val numOfLikes: Int,
    val postId: Long,
)
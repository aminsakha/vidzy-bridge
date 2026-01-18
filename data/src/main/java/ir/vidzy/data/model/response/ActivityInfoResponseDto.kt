package ir.vidzy.data.model.response

data class ActivityInfoResponseDto(
    val disliked: Boolean,
    val entityId: Long,
    val favorite: Boolean,
    val liked: Boolean,
    val numOfComments: Int,
    val numOfDisLikes: Int,
    val numOfFavorites: Int,
    val numOfLikes: Int,
    val numOfSaved: Int,
    val numOfShare: Int,
    val postId: Long,
    val saved: Boolean
)
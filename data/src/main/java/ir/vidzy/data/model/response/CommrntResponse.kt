package ir.vidzy.data.model.response


data class CommentResponse(
    val id: Long,
    val text: String,
    val timestamp: Long,
    val confirmed: Boolean,
    val numOfLikes: Int,
    val numOfComments: Int,
    val numOfDislikes: Int,
    val liked: Boolean,
    val disliked: Boolean,
    val user: UserCommentResponse
)

data class UserCommentResponse(
    val id: Long,
    val ssoId: Long,
    val name: String?,
    val profileImage: String?
)
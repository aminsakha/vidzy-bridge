package ir.vidzy.domain.model

data class Comment(
    val id: Long,
    val text: String,
    val timestamp: Long,
    val confirmed: Boolean,
    val numOfLikes: Int,
    val numOfComments: Int,
    val numOfDislikes: Int,
    val liked: Boolean,
    val disliked: Boolean,
    val user:UserComment
)

data class UserComment(
    val id: Long,
    val ssoId: Long,
    val name: String?,
    val profileImage: String?
)
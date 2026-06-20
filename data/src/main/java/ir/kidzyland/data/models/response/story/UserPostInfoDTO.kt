package ir.kidzyland.data.models.response.story

data class UserPostInfoDTO(
    val disliked: Boolean,
    val favorite: Boolean,
    val liked: Boolean,
    val postId: Long,
)

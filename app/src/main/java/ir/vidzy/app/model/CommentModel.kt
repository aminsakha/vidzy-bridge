package ir.vidzy.app.model

import ir.vidzy.domain.model.UserComment

data class CommentModel(
    val id: Long,
    val text: String,
    val timestamp: Long,
    val confirmed: Boolean,
    var numOfLikes: Int,
    val numOfComments: Int,
    var numOfDislikes: Int,
    var liked: Boolean,
    var disliked: Boolean,
    val user: UserComment
) {

    fun isMe(): Boolean = false

    fun isConfirm(): Boolean = confirmed
}
package ir.vidzy.data.model.body

data class CommentBody(
    val comment: String,
    val entityId: Long,
    val postId: Long
)
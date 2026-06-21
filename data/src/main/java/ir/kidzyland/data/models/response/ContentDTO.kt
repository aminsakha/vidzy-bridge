package ir.kidzyland.data.models.response

data class ContentDTO(
    val entityId: Long,
    val postId: Long,
    val name: String,
    val description: String,
    val content: String,
)

package ir.kidzyland.data.models.response




data class ContentItem(
    val entityId: Long,
    val postId: Long,
    val name: String,
    val description: String,
    val content: String
)
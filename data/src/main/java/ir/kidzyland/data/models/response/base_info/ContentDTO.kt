package ir.kidzyland.data.models.response.base_info

data class ContentDTO(
    val entityId: Long,
    val postId: Long,
    val name: String,
    val description: String,
    val content: String
)

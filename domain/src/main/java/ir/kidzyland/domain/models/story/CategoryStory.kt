package ir.kidzyland.domain.models.story

data class CategoryStory(
    val entityId: Long,
    val name: String,
    val previewImageUrl: String?,
    val rate: Float,
)

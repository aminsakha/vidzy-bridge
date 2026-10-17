package ir.kidzyland.domain.models.story

data class InteractiveStory(
    val entityId: Long,
    val name: String,
    val imageUrl: String?,
    val link: String?,
)

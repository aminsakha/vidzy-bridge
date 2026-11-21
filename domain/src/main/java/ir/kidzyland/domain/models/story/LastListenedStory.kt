package ir.kidzyland.domain.models.story

data class LastListenedStory(
    val storyId: Long,
    val title: String,
    val imageUrl: String?,
    val playbackPositionMs: Long?,
    val progress: Float,
)

package ir.kidzyland.data.models.response.story

import ir.kidzyland.domain.models.story.LastListenedStory
import ir.kidzyland.domain.util.toImageUrl

data class LastListenedDto(
    val entityId: Long?,
    val name: String?,
    val imageHash: String?,
    val playbackPosition: Long?,
    val totalDuration: Long?,
    val progressPercent: Float?,
) {
    internal fun toDomain(imageBaseUrl: String): LastListenedStory? {
        val storyId = entityId?.takeIf { it > 0L } ?: return null
        val duration = totalDuration?.takeIf { it > 0 }
        val position = playbackPosition?.takeIf { it in 0..(Long.MAX_VALUE / 1_000L) }
        return LastListenedStory(
            storyId = storyId,
            title = name.orEmpty(),
            imageUrl = imageHash.toImageUrl(imageBaseUrl),
            playbackPositionMs = position?.let { seconds ->
                (duration?.let { seconds.coerceAtMost(it - 1L) } ?: seconds) * 1_000L
            },
            progress = (progressPercent ?: 0f).takeIf { it.isFinite() }
                ?.coerceIn(0f, 100f)?.div(100f) ?: 0f,
        )
    }
}

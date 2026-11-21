package ir.kidzyland.data.models.response.story

import ir.kidzyland.domain.models.story.LastListenedStory
import ir.kidzyland.domain.util.toImageUrl

data class LastListenedDto(
    val story: StorySummary?,
    val playbackPositionSeconds: Long?,
    val totalDurationSeconds: Long?,
    val progressPercent: Float?,
) {
    data class StorySummary(val entityId: Long, val name: String?, val previewImage: String?)

    internal fun toDomain(imageBaseUrl: String): LastListenedStory? {
        val item = story?.takeIf { it.entityId > 0L } ?: return null
        val duration = totalDurationSeconds?.takeIf { it > 0 }
        val position = playbackPositionSeconds?.takeIf { it in 0..(Long.MAX_VALUE / 1_000L) }
        return LastListenedStory(
            storyId = item.entityId,
            title = item.name.orEmpty(),
            imageUrl = item.previewImage.toImageUrl(imageBaseUrl),
            playbackPositionMs = position?.let { seconds ->
                (duration?.let { seconds.coerceAtMost(it - 1L) } ?: seconds) * 1_000L
            },
            progress = (progressPercent ?: 0f).takeIf { it.isFinite() }
                ?.coerceIn(0f, 100f)?.div(100f) ?: 0f,
        )
    }
}

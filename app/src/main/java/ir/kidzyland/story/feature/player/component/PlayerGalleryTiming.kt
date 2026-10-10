package ir.kidzyland.story.feature.player.component

import ir.kidzyland.story.feature.player.model.PlayerSlideUiModel
import java.util.concurrent.TimeUnit

/** Playback boundaries between images; the final image stays visible until audio ends. */
internal fun List<PlayerSlideUiModel>.playbackBoundaries(durationMs: Long): List<Long> {
    if (size < 2 || durationMs <= 0L) return emptyList()

    var totalMs = 0L
    val boundaries = mutableListOf<Long>()
    for (slide in this) {
        val seconds = slide.durationSeconds?.takeIf { it > 0 }
        val imageDurationMs = seconds?.let { TimeUnit.SECONDS.toMillis(it.toLong()) }
        if (imageDurationMs == null || imageDurationMs > durationMs - totalMs) {
            return List(size - 1) { index ->
                val step = index + 1L
                durationMs / size * step + durationMs % size * step / size
            }
        }
        totalMs += imageDurationMs
        boundaries.add(totalMs)
    }
    return boundaries.dropLast(1)
}

internal fun List<Long>.galleryPageAt(positionMs: Long): Int =
    indexOfFirst { positionMs.coerceAtLeast(0L) < it }.takeIf { it >= 0 } ?: size

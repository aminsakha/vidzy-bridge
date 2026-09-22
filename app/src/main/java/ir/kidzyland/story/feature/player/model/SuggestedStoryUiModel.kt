package ir.kidzyland.story.feature.player.model

import ir.kidzyland.domain.models.story.Story

data class SuggestedStoryUiModel(
    val entityId: Long,
    val title: String,
    val episode: String?,
    val imageUrl: String?,
)

internal fun Story.toPresentation() =
    SuggestedStoryUiModel(
        entityId = entityId,
        title = persianName.orEmpty(),
        episode = episode,
        imageUrl = previewImage,
    )

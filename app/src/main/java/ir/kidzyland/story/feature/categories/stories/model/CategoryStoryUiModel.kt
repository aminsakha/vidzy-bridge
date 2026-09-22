package ir.kidzyland.story.feature.categories.stories.model

import ir.kidzyland.domain.models.story.CategoryStory

data class CategoryStoryUiModel(
    val entityId: Long,
    val name: String,
    val previewImageUrl: String?,
    val rate: Float,
)

internal fun CategoryStory.toPresentation() =
    CategoryStoryUiModel(
        entityId = entityId,
        name = name,
        previewImageUrl = previewImageUrl,
        rate = rate,
    )

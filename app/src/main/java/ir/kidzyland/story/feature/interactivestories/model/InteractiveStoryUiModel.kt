package ir.kidzyland.story.feature.interactivestories.model

import ir.kidzyland.domain.models.story.InteractiveStory

data class InteractiveStoryUiModel(
    val id: Long,
    val name: String,
    val imageUrl: String?,
    val link: String?,
)

internal fun InteractiveStory.toPresentation() =
    InteractiveStoryUiModel(id = entityId, name = name, imageUrl = imageUrl, link = link)

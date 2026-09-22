package ir.kidzyland.story.feature.categories.stories.model

import ir.kidzyland.domain.models.story.CategoryDetails

data class CategoryFilterUiModel(
    val id: Long,
    val name: String,
)

internal fun CategoryDetails.Child.toPresentation() =
    CategoryFilterUiModel(
        id = id,
        name = name,
    )

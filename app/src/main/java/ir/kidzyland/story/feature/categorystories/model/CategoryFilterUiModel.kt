package ir.kidzyland.story.feature.categorystories.model

import ir.kidzyland.domain.models.story.CategoryDetails

data class CategoryFilterUiModel(
    val id: Long,
    val name: String,
)

internal fun CategoryDetails.CategoryFilter.toPresentation() =
    CategoryFilterUiModel(
        id = id,
        name = name,
    )

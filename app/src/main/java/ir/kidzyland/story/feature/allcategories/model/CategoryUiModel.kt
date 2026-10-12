package ir.kidzyland.story.feature.allcategories.model

import ir.kidzyland.domain.models.story.Category

data class CategoryUiModel(
    val id: Long,
    val name: String,
    val imageUrl: String?,
)

fun Category.toPresentation() =
    CategoryUiModel(
        id = id,
        name = name.orEmpty(),
        imageUrl = iconSquare,
    )

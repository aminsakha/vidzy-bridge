package ir.kidzyland.data.models.response

import ir.kidzyland.domain.models.story.Category

data class CategoryDto(
    val id: Long,
    val children: List<CategoryDto>?,
    val preview: String?,
    val icon: String?,
    val level: Int?,
    val name: String?,
    val content: String?,
    val description: String?,
    val order: String?,
)

internal fun CategoryDto.toDomain(): Category {

    return Category(
        id = id,
        name = name,
        displayName = name,
        image = preview,
        iconSquare = icon,
        children = children?.map { it.toDomain() },
        level = level,
        order = order,
    )
}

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

internal fun CategoryDto.toDomain(imageBaseUrl: String): Category {

    return Category(
        id = id,
        name = name,
        displayName = name,
        image = preview.toImageUrl(imageBaseUrl),
        iconSquare = icon.toImageUrl(imageBaseUrl),
        children = children?.map { it.toDomain(imageBaseUrl) },
        level = level,
        order = order,
    )
}

private fun String?.toImageUrl(imageBaseUrl: String): String? =
    takeUnless { it.isNullOrBlank() }?.let { imageBaseUrl + it }

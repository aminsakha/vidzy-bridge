package ir.kidzyland.data.models.response

import ir.kidzyland.domain.models.story.CategoryDetails

data class CategoryByIdResponseDto(
    val hasError: Boolean,
    val message: String?,
    val singleResult: CategoryDto?,
) {
    data class CategoryDto(
        val name: String?,
        val children: List<ChildDto>?,
    )

    data class ChildDto(
        val id: Long,
        val name: String?,
    )
}

internal fun CategoryByIdResponseDto.toDomain(): CategoryDetails? {
    val category = singleResult ?: return null
    return CategoryDetails(
        name = category.name.orEmpty(),
        categoryFilters =
            category.children.orEmpty().map { child ->
                CategoryDetails.CategoryFilter(id = child.id, name = child.name.orEmpty())
            },
    )
}

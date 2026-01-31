package ir.kidzyland.data.models.response

import ir.kidzyland.domain.models.story.HomeTagTree

data class HomeTagTreeDTO(
    val id: Long,
    val children: List<HomeTagTreeDTO>?,
    val preview: String?,
    val icon: String?,
    val level: Int?,
    val name: String?,
    val content: String?,
    val description: String?,
    val order: String?,
)

internal fun HomeTagTreeDTO.toDomain(): HomeTagTree {

    return HomeTagTree(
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

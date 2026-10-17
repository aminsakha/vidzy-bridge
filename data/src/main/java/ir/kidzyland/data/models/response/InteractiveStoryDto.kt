package ir.kidzyland.data.models.response

import ir.kidzyland.domain.models.story.InteractiveStory

data class InteractiveStoryDto(
    val entityId: Long,
    val name: String?,
    val imageHash: String?,
    val link: String?,
)

internal fun InteractiveStoryDto.toDomain(imageBaseUrl: String): InteractiveStory =
    InteractiveStory(
        entityId = entityId,
        name = name.orEmpty(),
        imageUrl = imageHash?.takeUnless(String::isBlank)?.let { path ->
            if (path.startsWith("http://") || path.startsWith("https://")) path else imageBaseUrl + path
        },
        link = link?.takeUnless(String::isBlank),
    )

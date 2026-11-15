package ir.kidzyland.data.models.response

import ir.kidzyland.domain.models.story.InteractiveStory
import ir.kidzyland.domain.util.toImageUrl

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
        imageUrl = imageHash.toImageUrl(imageBaseUrl),
        link = link?.takeUnless(String::isBlank),
    )

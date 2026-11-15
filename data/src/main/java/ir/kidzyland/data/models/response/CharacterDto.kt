package ir.kidzyland.data.models.response

import ir.kidzyland.domain.models.story.StoryCharacter
import ir.kidzyland.domain.util.toImageUrl

data class CharacterDto(
    val entityId: Long?,
    val name: String?,
    val imageHash: String?,
)

internal fun CharacterDto.toDomain(imageBaseUrl: String): StoryCharacter? {
    val id = entityId ?: return null
    val imageUrl = imageHash.toImageUrl(imageBaseUrl)
    return StoryCharacter(entityId = id, name = name.orEmpty(), imageUrl = imageUrl)
}

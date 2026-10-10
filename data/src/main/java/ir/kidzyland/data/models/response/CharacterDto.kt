package ir.kidzyland.data.models.response

import ir.kidzyland.domain.models.story.StoryCharacter

data class CharacterDto(
    val entityId: Long?,
    val name: String?,
    val imageHash: String?,
)

internal fun CharacterDto.toDomain(imageBaseUrl: String): StoryCharacter? {
    val id = entityId ?: return null
    val imageUrl = imageHash?.takeUnless(String::isBlank)?.let { path ->
        if (path.startsWith("http://") || path.startsWith("https://")) path else imageBaseUrl + path
    }
    return StoryCharacter(entityId = id, name = name.orEmpty(), imageUrl = imageUrl)
}

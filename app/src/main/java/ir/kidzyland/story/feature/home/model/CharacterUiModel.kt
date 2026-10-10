package ir.kidzyland.story.feature.home.model

import ir.kidzyland.domain.models.story.StoryCharacter

data class CharacterUiModel(val id: Long, val name: String, val imageUrl: String?)

internal fun StoryCharacter.toPresentation() = CharacterUiModel(entityId, name, imageUrl)

package ir.vidzy.app.model

import ir.vidzy.domain.model.Character

data class CharacterUiModel(
    val title: String,
    val image: String?
)

internal fun Character.toPresentation(): CharacterUiModel {
    return CharacterUiModel(title = title, image = image)
}

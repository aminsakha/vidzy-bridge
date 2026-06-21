package ir.vidzy.app.model

import ir.vidzy.domain.model.Banner

data class FilmBannerUiModel(
    val imageHash: String,
    val gifHash: String?,
    val jsonAnimationHash: String?,
    val link: String,
)

internal fun Banner.toPresentation(): FilmBannerUiModel {
    return return FilmBannerUiModel(
        link = link ?: "",
        imageHash = imageHash,
        gifHash = gifHash,
        jsonAnimationHash = jsonAnimationHash,
    )
}

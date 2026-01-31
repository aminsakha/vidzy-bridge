package ir.kidzyland.story.model.challenge

import ir.kidzyland.domain.models.challenge.Config

data class ConfigUiModel(
    val imageUrl: String? = null,
    val maxFileSize: Long? = null,
    val limitFileSize: Boolean? = null,
    val helper: String? = null
)

internal fun Config.toPresentation(): ConfigUiModel = ConfigUiModel(
    imageUrl = imageUrl,
    maxFileSize = maxFileSize,
    limitFileSize = limitFileSize,
    helper = helper
)

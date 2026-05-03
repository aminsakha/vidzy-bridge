package ir.kidzyland.story.model

import ir.kidzyland.domain.models.RemoteConfig

data class RemoteConfigUiModel(
    val isUpdateReady: Boolean,
    val isForceUpdate: Boolean,
    val title: String,
    val description: String,
    val link: String,
    val newFeatures: MutableList<String>,
    val podBoxLink: String,
    val userChangedSliderTimerCount: Int?
)

internal fun RemoteConfig.toPresentation(): RemoteConfigUiModel {
    return RemoteConfigUiModel(
        isUpdateReady,
        isForceUpdate,
        title,
        description,
        link,
        newFeatures,
        podBoxLink,
        userChangedSliderTimerCount
    )
}

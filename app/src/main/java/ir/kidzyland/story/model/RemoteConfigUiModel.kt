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
    val userChangedSliderTimerCount: Int?,
    val challengeEnable: Boolean = true,
    val loginEnable: Boolean = true,
    val appAccessEnable: Boolean = true,
) {
    companion object {
        fun default() =
            RemoteConfigUiModel(
                isUpdateReady = false,
                isForceUpdate = false,
                title = "",
                description = "",
                link = "",
                newFeatures = mutableListOf(),
                podBoxLink = "",
                userChangedSliderTimerCount = null,
            )
    }
}

internal fun RemoteConfig.toPresentation(): RemoteConfigUiModel {
    return RemoteConfigUiModel(
        isUpdateReady,
        isForceUpdate,
        title,
        description,
        link,
        newFeatures,
        podBoxLink,
        userChangedSliderTimerCount,
        challengeEnable,
        loginEnable,
        appAccessEnable,
    )
}

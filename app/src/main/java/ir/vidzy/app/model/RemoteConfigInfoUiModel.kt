package ir.vidzy.app.model

import ir.vidzy.domain.model.RemoteConfigInfo

data class RemoteConfigInfoUiModel(
    val isUpdateReady: Boolean,
    val isForceUpdate: Boolean,
    val title: String,
    val description: String,
    val link: String,
    val newFeatures: MutableList<String>,
    val podBoxLink: String,
    val challengeEnabled: Boolean,
)

internal fun RemoteConfigInfo.toPresentation(): RemoteConfigInfoUiModel {
    return RemoteConfigInfoUiModel(
        isUpdateReady,
        isForceUpdate,
        title,
        description,
        link,
        newFeatures,
        podBoxLink.toString(),
        challengeEnabled,
    )
}

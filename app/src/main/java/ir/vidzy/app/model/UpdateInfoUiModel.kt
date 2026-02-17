package ir.vidzy.app.model

import ir.vidzy.domain.model.UpdateInfo

data class UpdateInfoUiModel (
    val isUpdateReady: Boolean,
    val isForceUpdate: Boolean,
    val title: String,
    val description: String,
    val link: String,
    val newFeatures: MutableList<String>,
    val podBoxLink : String
)

internal fun UpdateInfo.toPresentation(): UpdateInfoUiModel {
    return UpdateInfoUiModel(
        isUpdateReady,
        isForceUpdate,
        title,
        description,
        link,
        newFeatures,
        podBoxLink.toString()
    )
}

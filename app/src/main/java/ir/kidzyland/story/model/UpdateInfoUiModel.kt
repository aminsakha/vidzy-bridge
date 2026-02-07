package ir.kidzyland.story.model

import ir.kidzyland.domain.models.Update

data class UpdateInfoUiModel(
    val isUpdateReady: Boolean,
    val isForceUpdate: Boolean,
    val title: String,
    val description: String,
    val link: String,
    val newFeatures: MutableList<String>,
    val podBoxLink: String,
    val adminMobileNumber: String?,
    val userChangedSliderTimerCount: Int?
)

internal fun Update.toPresentation(): UpdateInfoUiModel {
    return UpdateInfoUiModel(
        isUpdateReady,
        isForceUpdate,
        title,
        description,
        link,
        newFeatures,
        podBoxLink,
        adminMobileNumber,
        userChangedSliderTimerCount
    )
}

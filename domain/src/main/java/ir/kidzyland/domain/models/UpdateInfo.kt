package ir.kidzyland.domain.models

data class UpdateInfo(
    val isUpdateReady: Boolean,
    val isForceUpdate: Boolean,
    val title: String,
    val description: String,
    val link: String,
    val newFeatures: MutableList<String>,
    val podBoxLink : String,
    val startDay: String?,
    val endDay: String?,
    val adminMobileNumber : String?,
    val freeDownloadLimitCount : Int?,
    val storyLimitCountForGuestUser: Int?,
    val userChangedSliderTimerCount: Int?
)
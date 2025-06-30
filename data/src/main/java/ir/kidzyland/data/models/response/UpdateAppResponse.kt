package ir.kidzyland.data.models.response

import com.google.gson.annotations.SerializedName


data class UpdateItem(
    @SerializedName("last-version") val lastVersion: String,
    @SerializedName("least-version") val leastVersion: String,
    val title: String,
    val description: String,
    val link: String,
    val newFeaturs: String?,
    val podBoxLink: String?,
    val startDay: String?,
    val endDay: String?,
    val adminMobileNumber: String,
    val freeDownloadLimitCount: String,
    val storyLimitCountForGuestUser: String,
    val userChangedSliderTimerCount: String
)
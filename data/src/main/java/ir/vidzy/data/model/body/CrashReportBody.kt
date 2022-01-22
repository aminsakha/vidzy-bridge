package ir.vidzy.data.model.body

import com.google.gson.annotations.SerializedName

data class CrashReportBody (
    @SerializedName("crashTitle")
    val title: String,
    @SerializedName("crashStackTrace")
    val stacktrace: String,
    @SerializedName("podUserID")
    val userID: Long?,
    val appVersion: String?,
    @SerializedName("osVersion")
    val androidVersion: String?,
    val deviceModel: String?,
    val deviceBrand: String?,
    @SerializedName("osOrientation")
    val orientation: String? = null,
    @SerializedName("deviceOrientation")
    val deviceOrientation: String? = null,
    val ramFree: String? = null,
    val diskFree: String? = null,
    @SerializedName("osRooted")
    val rooted: Boolean = false
) {
}
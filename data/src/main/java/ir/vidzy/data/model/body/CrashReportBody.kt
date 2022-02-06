package ir.vidzy.data.model.body

import com.google.gson.annotations.SerializedName

data class CrashReportBody (
    @SerializedName("crashTitle")
    val title: String,
    @SerializedName("crashStackTrace")
    val stacktrace: String,
    @SerializedName("podUserID")
    val userID: String? = "unknown",
    val appVersion: String? = "unknown",
    @SerializedName("osVersion")
    val androidVersion: String? = "unknown",
    val deviceModel: String? = "unknown",
    val deviceBrand: String?= "unknown",
    @SerializedName("osOrientation")
    val orientation: String? = "unknown",
    @SerializedName("deviceOrientation")
    val deviceOrientation: String? = "unknown",
    val ramFree: String? = "unknown",
    val diskFree: String? = "unknown",
    @SerializedName("osRooted")
    val rooted: Boolean = false
) {
}
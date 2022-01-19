package ir.vidzy.data.model.body

import com.google.gson.annotations.SerializedName

data class CrashReportBody (
    @SerializedName("CrashTitle")
    val title: String,
    @SerializedName("CrashStackTrace")
    val stacktrace: String,
    @SerializedName("PODUserID")
    val userID: Long?,
    @SerializedName("AppVersion")
    val appVersion: String?,
    @SerializedName("OSVersion")
    val androidVersion: String?,
    @SerializedName("DeviceModel")
    val deviceModel: String?,
    @SerializedName("DeviceBrand")
    val deviceBrand: String?,
    @SerializedName("OSOrientation")
    val orientation: String? = null,
    @SerializedName("DeviceOrientation")
    val deviceOrientation: String? = null,
    @SerializedName("RamFree")
    val ramFree: String? = null,
    @SerializedName("DiskFree")
    val diskFree: String? = null,
    @SerializedName("OSRooted")
    val rooted: Boolean = false
) {
}
package ir.kidzyland.data.models.body

import com.squareup.moshi.Json

data class CrashReportBody(
    @Json(name = "CrashTitle")
    val title: String,
    @Json(name = "CrashStackTrace")
    val stacktrace: String,
    @Json(name = "PODUserID")
    val userID: Long?,
    @Json(name = "AppVersion")
    val appVersion: String?,
    @Json(name = "OSVersion")
    val androidVersion: String?,
    @Json(name = "DeviceModel")
    val deviceModel: String?,
    @Json(name = "DeviceBrand")
    val deviceBrand: String?,
    @Json(name = "OSOrientation")
    val orientation: String? = null,
    @Json(name = "DeviceOrientation")
    val deviceOrientation: String? = null,
    @Json(name = "RamFree")
    val ramFree: String? = null,
    @Json(name = "DiskFree")
    val diskFree: String? = null,
    @Json(name = "OSRooted")
    val rooted: Boolean = false
) {
}
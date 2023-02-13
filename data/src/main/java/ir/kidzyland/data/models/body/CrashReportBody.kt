package ir.kidzyland.data.models.body

data class CrashReportBody(
    val crashTitle: String,
    val crashStackTrace: String,
    val pODUserID: Long?,
    val appVersion: String?,
    val oSVersion: String?,
    val deviceModel: String?,
    val deviceBrand: String?,
    val oSOrientation: String? = null,
    val deviceOrientation: String? = null,
    val ramFree: String? = null,
    val diskFree: String? = null,
    val oSRooted: Boolean = false
) {
}
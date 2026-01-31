package ir.kidzyland.data.models.response.crash.body

data class CrashReportBodyDTO(
    val title: String,
    val body: String,
    val appVersion: String,
    val androidVersion: Int? = -1,
    val deviceModel: String? = "unknown",
    val deviceBrand: String? = "unknown",
    val messageType: String = "crash"
)

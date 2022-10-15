package ir.vidzy.data.model.body

data class CrashReportBody (
    val title: String,
    val body: String,
    val appVersion: String,
    val _androidVersion: String? = "unknown",
    val _deviceModel: String? = "unknown",
    val _deviceBrand: String? = "unknown",
) {
    private val metadata: Map<String, String> = mapOf(
        Pair("messageType", "crash"),
        Pair("androidVersion",_androidVersion ?: kotlin.run { "Empty" }),
        Pair("deviceModel", _deviceModel ?: kotlin.run { "Empty" }),
        Pair("deviceBrand", _deviceBrand ?: kotlin.run { "Empty" })
    )

}
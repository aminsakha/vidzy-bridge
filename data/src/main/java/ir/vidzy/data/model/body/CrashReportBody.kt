package ir.vidzy.data.model.body

data class CrashReportBody(
    val title: String,
    val body: String,
    val appVersion: String,
    val androidVersion: Int? = -1,
    val deviceModel: String? = "unknown",
    val deviceBrand: String? = "unknown",
    val messageType: String = "crash"
) {
    /*    private val metadata: Map<String, String> = mapOf(
            Pair("messageType", "crash"),
            Pair("androidVersion",_androidVersion ?: kotlin.run { "Empty" }),
            Pair("deviceModel", _deviceModel ?: kotlin.run { "Empty" }),
            Pair("deviceBrand", _deviceBrand ?: kotlin.run { "Empty" })
        )*/

}
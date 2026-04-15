package ir.kidzyland.domain.models

data class ApiRequest(
    val id: String,
    val url: String,
    val method: String,
    val requestHeaders: Map<String, String>,
    val requestBody: String?,
    var responseCode: Int? = null,
    var responseHeaders: Map<String, String>? = null,
    var responseBody: String? = null,
    var duration: Long? = null,
    val timestamp: Long = System.currentTimeMillis(),
)

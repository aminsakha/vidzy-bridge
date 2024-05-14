package ir.kidzyland.data.models.response

data class HLSItemResponse(
    val consumLink: String?,
    val produceLink: String?,
    val refreshLink: String?,
    val manifest: String?,
    val m3U8Link: String?
)
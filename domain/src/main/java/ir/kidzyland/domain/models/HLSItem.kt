package ir.kidzyland.domain.models

data class HLSItem(
    val userToken : String,
    val consumLink: String?,
    val produceLink: String?,
    val refreshLink: String?,
    val manifest: String?,
    val m3U8Link: String?
)

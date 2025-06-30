package ir.kidzyland.domain.models

data class HLSItem(
    val userToken : String,
    val audioHash: String?,
    val m3U8Link: String?
)

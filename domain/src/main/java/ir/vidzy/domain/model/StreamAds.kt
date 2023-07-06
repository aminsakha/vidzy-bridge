package ir.vidzy.domain.model

data class StreamAds(
    val videoHash: String,
    val link: String?,
    val isSkippable: Boolean,
    val actionLink: String?
)
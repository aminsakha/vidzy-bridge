package ir.vidzy.domain.model

data class StreamAds(
    val videoHash: String,
    val link: String?,
    val isSkippable: Boolean,
    val actionLink: String?,
    val skipAfterInSeconds: Int,
    val duration: Int,
    val imageHash: String?,
    val tittle: String?,
)

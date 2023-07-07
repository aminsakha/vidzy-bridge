package ir.vidzy.domain.model

data class DownloadStream(
    val progressiveLink: String,
    val videoHash: String,
    val size: Int,
    val token:String
)

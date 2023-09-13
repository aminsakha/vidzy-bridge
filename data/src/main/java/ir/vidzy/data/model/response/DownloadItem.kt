package ir.vidzy.data.model.response

data class DownloadItem(
    val progressiveLink: String,
    val videoHash: String,
    val size: Long
)

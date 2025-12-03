package ir.vidzy.data.model.response

data class DownloadItemDto(
    val progressiveLink: String,
    val videoHash: String,
    val size: Long
)

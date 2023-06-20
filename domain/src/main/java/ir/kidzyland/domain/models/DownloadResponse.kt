package ir.kidzyland.domain.models

data class DownloadResponse(
    val downloadingStory: SingleStory,
    val resultArray: ByteArray
)

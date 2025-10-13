package ir.kidzyland.domain.models

data class DownloadedItem(
    val downloadingStory: SingleStory,
    val downloadedByteArray: ByteArray
)

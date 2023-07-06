package ir.vidzy.domain.model

data class DownloadVideo(
    val video: Video,
    val isNextVideo:Boolean,
    val downloadedArray:ByteArray
)

package ir.vidzy.app.util.downloader

data class EventBusDownloadModel(
    val name: String,
    val percent: Int,
    val entityId: Long,
)
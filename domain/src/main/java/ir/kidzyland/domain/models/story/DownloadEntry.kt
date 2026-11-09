package ir.kidzyland.domain.models.story

data class DownloadEntry(
    val id: String,
    val entityId: Long?,
    val title: String? = null,
    val thumbnailUrl: String? = null,
    val episode: String? = null,
    val status: Status,
    val progress: Int? = null,
) {
    enum class Status { Queued, Downloading, Paused, Failed, Completed }
}

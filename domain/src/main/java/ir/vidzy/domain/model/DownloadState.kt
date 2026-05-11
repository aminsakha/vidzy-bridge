package ir.vidzy.domain.model

enum class DownloadState(val value: Int) {
    DOWNLOAD_COMPLETED(0),
    IS_DOWNLOADING(1),
    IS_PAUSED(2),
    HAS_ERROR(3),
}

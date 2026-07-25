package ir.vidzy.app.feature.download.model

enum class DownloadStateUiModel(val value: Int) {
    DOWNLOAD_COMPLETED(0),
    IS_DOWNLOADING(1),
    IS_PAUSED(2),
    HAS_ERROR(3),
}
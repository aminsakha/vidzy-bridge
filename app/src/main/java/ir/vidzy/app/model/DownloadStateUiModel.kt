package ir.vidzy.app.model

import ir.vidzy.domain.model.DownloadState

enum class DownloadStateUiModel(val value: Int) {
    DOWNLOAD_COMPLETED(0),
    IS_DOWNLOADING(1),
    IS_PAUSED(2),
    HAS_ERROR(3),
}

internal fun DownloadState.toPresentation(): DownloadStateUiModel =
    when (this) {
        DownloadState.DOWNLOAD_COMPLETED -> DownloadStateUiModel.DOWNLOAD_COMPLETED
        DownloadState.IS_DOWNLOADING -> DownloadStateUiModel.IS_DOWNLOADING
        DownloadState.IS_PAUSED -> DownloadStateUiModel.IS_PAUSED
        DownloadState.HAS_ERROR -> DownloadStateUiModel.HAS_ERROR
    }

internal fun DownloadStateUiModel.toDomain(): DownloadState =
    when (this) {
        DownloadStateUiModel.DOWNLOAD_COMPLETED -> DownloadState.DOWNLOAD_COMPLETED
        DownloadStateUiModel.IS_DOWNLOADING -> DownloadState.IS_DOWNLOADING
        DownloadStateUiModel.IS_PAUSED -> DownloadState.IS_PAUSED
        DownloadStateUiModel.HAS_ERROR -> DownloadState.HAS_ERROR
    }

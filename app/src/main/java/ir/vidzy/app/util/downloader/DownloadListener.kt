package ir.vidzy.app.util.downloader

import ir.vidzy.domain.model.Video

interface DownloadListener {

    fun onError(errorCode: Int, errorMessage: String)

    fun onDownloadCompleted(video: Video)

    fun onProgress(videoModel: Video, downloadedPercent :Int)
}
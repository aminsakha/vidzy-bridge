package ir.vidzy.app.exoDownloader

import ir.vidzy.app.model.VideoModel

interface DownloadListener {

    fun onError(errorCode: Int, errorMessage: String)

    fun onDownloadCompleted(videoModel: VideoModel)

    fun onProgress(videoModel: VideoModel, downloadedPercent :Int)
}
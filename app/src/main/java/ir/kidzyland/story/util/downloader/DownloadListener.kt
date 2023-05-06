package ir.kidzyland.story.util.downloader

import ir.kidzyland.domain.models.SingleStory

interface DownloadListener {

    fun onError(errorCode: Int, errorMessage: String)

    fun onDownloadCompleted(singleStory: SingleStory)

    fun onProgress(singleStory: SingleStory, downloadedPercent :Int)
}
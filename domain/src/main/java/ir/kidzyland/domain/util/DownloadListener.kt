package ir.kidzyland.domain.util

import ir.kidzyland.domain.models.story.Story

interface DownloadListener {

    fun onError(errorCode: Int, errorMessage: String)

    fun onDownloadCompleted(story: Story)

    fun onProgress(story: Story, downloadedPercent: Int)
}

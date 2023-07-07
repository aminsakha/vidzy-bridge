package ir.vidzy.domain.util

import ir.vidzy.domain.model.Video

interface DownloadListener {

    fun onProgress(videoModel: Video, downloadedPercent :Int)
}
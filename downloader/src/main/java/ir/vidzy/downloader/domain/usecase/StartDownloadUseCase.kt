package ir.vidzy.downloader.domain.usecase

import ir.vidzy.domain.model.Video
import ir.vidzy.downloader.DownloadController
import javax.inject.Inject

class StartDownloadUseCase @Inject constructor(private val downloadController: DownloadController) {
    suspend operator fun invoke(videoModel: Video, downloadUrl: String, flavor: String): Boolean {
        return downloadController.startDownload(videoModel, downloadUrl, flavor)
    }
}

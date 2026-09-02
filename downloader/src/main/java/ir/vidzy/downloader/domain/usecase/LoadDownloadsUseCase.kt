package ir.vidzy.downloader.domain.usecase

import androidx.media3.exoplayer.offline.Download
import ir.vidzy.downloader.DownloadController
import javax.inject.Inject

class LoadDownloadsUseCase @Inject constructor(private val downloadController: DownloadController) {
    suspend operator fun invoke(): List<Download> {
        return downloadController.loadDownloads()
    }
}

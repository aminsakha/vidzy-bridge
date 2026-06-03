package ir.vidzy.downloader.domain.usecase

import androidx.media3.exoplayer.offline.Download
import ir.vidzy.downloader.DownloadController
import javax.inject.Inject

class GetDownloadUseCase @Inject constructor(private val downloadController: DownloadController) {
    suspend operator fun invoke(entityId: Long): Download? {
        return downloadController.getDownload(entityId)
    }
}

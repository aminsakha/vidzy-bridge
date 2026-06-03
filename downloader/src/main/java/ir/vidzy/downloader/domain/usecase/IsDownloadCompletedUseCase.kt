package ir.vidzy.downloader.domain.usecase

import ir.vidzy.downloader.DownloadController
import javax.inject.Inject

class IsDownloadCompletedUseCase
@Inject
constructor(private val downloadController: DownloadController) {
    suspend operator fun invoke(entityId: Long): Boolean {
        return downloadController.isDownloadCompleted(entityId)
    }
}

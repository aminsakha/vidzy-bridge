package ir.vidzy.downloader.domain.usecase

import ir.vidzy.downloader.DownloadController
import javax.inject.Inject

class ResumeDownloadUseCase
@Inject
constructor(private val downloadController: DownloadController) {
    operator fun invoke(entityId: Long, flavor: String) {
        downloadController.resumeDownload(entityId, flavor)
    }
}

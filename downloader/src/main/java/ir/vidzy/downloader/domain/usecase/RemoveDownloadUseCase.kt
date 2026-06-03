package ir.vidzy.downloader.domain.usecase

import ir.vidzy.downloader.DownloadController
import javax.inject.Inject

class RemoveDownloadUseCase
@Inject
constructor(private val downloadController: DownloadController) {
    operator fun invoke(entityId: Long) {
        downloadController.removeDownload(entityId)
    }
}

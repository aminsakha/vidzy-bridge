package ir.vidzy.downloader.domain.usecase

import ir.vidzy.downloader.DownloadController
import javax.inject.Inject

class RefreshDownloadsUseCase
@Inject
constructor(private val downloadController: DownloadController) {
    suspend operator fun invoke() {
        downloadController.refreshDownloads()
    }
}

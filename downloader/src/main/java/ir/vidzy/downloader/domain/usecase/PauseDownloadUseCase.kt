package ir.vidzy.downloader.domain.usecase

import ir.vidzy.domain.usecase.download.IPauseDownloadUseCase
import ir.vidzy.downloader.domain.IDownloaderRepository
import javax.inject.Inject

class PauseDownloadUseCase @Inject constructor(private val repository: IDownloaderRepository) :
    IPauseDownloadUseCase {
    override fun invoke(entityId: Long) {
        repository.pauseDownload(entityId)
    }
}

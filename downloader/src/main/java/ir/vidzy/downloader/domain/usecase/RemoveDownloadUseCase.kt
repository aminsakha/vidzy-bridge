package ir.vidzy.downloader.domain.usecase

import ir.vidzy.domain.usecase.download.IRemoveDownloadUseCase
import ir.vidzy.downloader.domain.IDownloaderRepository
import javax.inject.Inject

class RemoveDownloadUseCase @Inject constructor(private val repository: IDownloaderRepository) :
    IRemoveDownloadUseCase {
    override fun invoke(entityId: Long) {
        repository.removeDownload(entityId)
    }
}

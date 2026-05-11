package ir.vidzy.downloader.domain.usecase

import ir.vidzy.domain.usecase.download.IIsDownloadCompletedUseCase
import ir.vidzy.downloader.domain.IDownloaderRepository
import javax.inject.Inject

class IsDownloadCompletedUseCase
@Inject
constructor(private val repository: IDownloaderRepository) : IIsDownloadCompletedUseCase {
    override suspend fun invoke(entityId: Long): Boolean {
        return repository.isDownloadCompleted(entityId)
    }
}

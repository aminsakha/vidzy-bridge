package ir.vidzy.downloader.domain.usecase

import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.download.IGetDownloadUseCase
import ir.vidzy.downloader.domain.IDownloaderRepository
import javax.inject.Inject

class GetDownloadUseCase @Inject constructor(private val repository: IDownloaderRepository) :
    IGetDownloadUseCase {
    override suspend fun invoke(entityId: Long): Video? {
        return repository.getDownload(entityId)
    }
}

package ir.vidzy.downloader.domain.usecase

import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.download.IStartDownloadUseCase
import ir.vidzy.downloader.domain.IDownloaderRepository
import javax.inject.Inject

class StartDownloadUseCase @Inject constructor(private val repository: IDownloaderRepository) :
    IStartDownloadUseCase {
    override suspend fun invoke(videoModel: Video): Boolean {
        return repository.startDownload(videoModel)
    }
}

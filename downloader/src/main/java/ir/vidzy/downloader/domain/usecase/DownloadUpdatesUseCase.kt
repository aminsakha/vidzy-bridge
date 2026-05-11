package ir.vidzy.downloader.domain.usecase

import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.download.IDownloadUpdatesUseCase
import ir.vidzy.downloader.domain.IDownloaderRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class DownloadUpdatesUseCase @Inject constructor(private val repository: IDownloaderRepository) :
    IDownloadUpdatesUseCase {
    override fun invoke(): Flow<Video> {
        return repository.downloadUpdates
    }
}

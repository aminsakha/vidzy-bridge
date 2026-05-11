package ir.vidzy.downloader.domain.usecase

import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.download.IDownloadsListUseCase
import ir.vidzy.downloader.domain.IDownloaderRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class DownloadsListUseCase @Inject constructor(private val repository: IDownloaderRepository) :
    IDownloadsListUseCase {
    override fun invoke(): Flow<List<Video>> {
        return repository.downloads
    }
}

package ir.vidzy.downloader.domain.usecase

import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.download.ILoadDownloadsUseCase
import ir.vidzy.downloader.domain.IDownloaderRepository
import javax.inject.Inject

class LoadDownloadsUseCase @Inject constructor(private val repository: IDownloaderRepository) :
    ILoadDownloadsUseCase {
    override suspend fun invoke(): List<Video> {
        return repository.loadDownloads()
    }
}

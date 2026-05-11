package ir.vidzy.downloader.domain.usecase

import ir.vidzy.domain.usecase.download.IRefreshDownloadsUseCase
import ir.vidzy.downloader.domain.IDownloaderRepository
import javax.inject.Inject

class RefreshDownloadsUseCase @Inject constructor(private val repository: IDownloaderRepository) :
    IRefreshDownloadsUseCase {
    override suspend fun invoke() {
        repository.refreshDownloads()
    }
}

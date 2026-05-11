package ir.vidzy.downloader.domain.usecase

import ir.vidzy.domain.usecase.download.IResumeDownloadUseCase
import ir.vidzy.downloader.domain.IDownloaderRepository
import javax.inject.Inject

class ResumeDownloadUseCase @Inject constructor(private val repository: IDownloaderRepository) :
    IResumeDownloadUseCase {
    override fun invoke(entityId: Long) {
        repository.resumeDownload(entityId)
    }
}

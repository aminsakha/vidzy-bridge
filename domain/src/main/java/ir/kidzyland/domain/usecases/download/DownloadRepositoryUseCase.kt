package ir.kidzyland.domain.usecases.download

import ir.kidzyland.domain.repositories.IDownloadRepository
import javax.inject.Inject

class DownloadRepositoryUseCase @Inject constructor(private val iDownloadRepository: IDownloadRepository) {

    suspend operator fun invoke(entityId: Long): Any {
        return iDownloadRepository.downloadRequest(entityId)
    }
}

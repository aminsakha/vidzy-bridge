package ir.kidzyland.domain.usecases.download

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.repositories.IDownloadRepository
import javax.inject.Inject

class DownloadUseCase @Inject constructor(private val iDownloadRepository: IDownloadRepository) {

    suspend operator fun invoke(entityId: Long): Result<Boolean> {
        return iDownloadRepository.downloadRequest(entityId)
    }
}

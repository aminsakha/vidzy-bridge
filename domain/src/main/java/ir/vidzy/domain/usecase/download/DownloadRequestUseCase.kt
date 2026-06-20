package ir.vidzy.domain.usecase.download

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class DownloadRequestUseCase @Inject constructor(private val repository: IVideoRepository) {
    suspend operator fun invoke(entityId: Long, marketType: String): Result<Boolean> {
        return repository.downloadRequest(entityId, marketType)
    }
}

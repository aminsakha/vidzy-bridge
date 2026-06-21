package ir.vidzy.domain.usecase.download

import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class PublishDownloadEventUseCase @Inject constructor(private val repository: IVideoRepository) {
    suspend operator fun invoke(entityId: Long) {
        repository.publishDownloadEvent(entityId)
    }
}

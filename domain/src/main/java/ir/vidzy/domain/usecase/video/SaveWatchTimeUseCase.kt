package ir.vidzy.domain.usecase.video

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class SaveWatchTimeUseCase @Inject constructor(private val repository: IVideoRepository) {
    suspend operator fun invoke(
        entityId: Long,
        watchTime: Long,
        marketType: String,
    ): Result<Boolean> {
        return repository.saveWatchTime(entityId, watchTime, marketType)
    }
}

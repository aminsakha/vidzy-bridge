package ir.vidzy.domain.usecase.video

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class SaveWatchTimeUseCase @Inject constructor(private val repository: IVideoRepository) {
    suspend operator fun invoke(
        entityId: Long,
        watchDurationSeconds: Long,
        playbackPositionSeconds: Long,
        totalDurationSeconds: Long,
        marketType: String,
        accumulateOnError: Boolean = false,
        includePendingWatchTime: Boolean = false,
    ): Result<Boolean> {
        return repository.saveWatchTime(
            entityId,
            watchDurationSeconds,
            playbackPositionSeconds,
            totalDurationSeconds,
            marketType,
            accumulateOnError,
            includePendingWatchTime,
        )
    }
}

package ir.kidzyland.domain.usecases.story

import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class SendStoryListenProgressUseCase
@Inject
constructor(private val iStoryRepository: IStoryRepository) {

    suspend operator fun invoke(
        entityId: Long,
        listenDurationSeconds: Int,
        playbackPositionSeconds: Int,
        totalDurationSeconds: Int,
    ) =
        iStoryRepository.sendListenProgress(
            entityId = entityId,
            listenDurationSeconds = listenDurationSeconds,
            playbackPositionSeconds = playbackPositionSeconds,
            totalDurationSeconds = totalDurationSeconds,
        )
}

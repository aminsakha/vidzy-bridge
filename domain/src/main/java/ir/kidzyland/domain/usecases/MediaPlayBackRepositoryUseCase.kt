package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class MediaPlayBackRepositoryUseCase @Inject constructor(private val iStoryRepository: IStoryRepository) {


    /**
     * register hls story
     */
    suspend fun registerStoryHLS(entityId: Long) = iStoryRepository.registerStoryHLS(entityId)

    suspend fun sendListenTime(entityId: Long, listenTimeSeconds: Int) =
        iStoryRepository.sendListenTime(entityId, listenTimeSeconds)


}

package ir.kidzyland.domain.usecases.story

import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class SendStoryListenTimeUseCase @Inject constructor(private val iStoryRepository: IStoryRepository) {

    suspend operator fun invoke(entityId: Long, listenTimeSeconds: Int) =
        iStoryRepository.sendListenTime(entityId, listenTimeSeconds)

}

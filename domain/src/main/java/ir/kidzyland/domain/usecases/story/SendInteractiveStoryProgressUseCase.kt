package ir.kidzyland.domain.usecases.story

import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class SendInteractiveStoryProgressUseCase
@Inject
constructor(private val storyRepository: IStoryRepository) {

    suspend operator fun invoke(
        entityId: Long,
        interactDurationSeconds: Int,
    ) = storyRepository.sendInteractiveStoryProgress(
        entityId = entityId,
        interactDurationSeconds = interactDurationSeconds,
    )
}

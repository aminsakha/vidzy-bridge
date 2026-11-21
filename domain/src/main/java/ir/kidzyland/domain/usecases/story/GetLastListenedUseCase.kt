package ir.kidzyland.domain.usecases.story

import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class GetLastListenedUseCase @Inject constructor(private val storyRepository: IStoryRepository) {
    suspend operator fun invoke() = storyRepository.getLastListened()
}

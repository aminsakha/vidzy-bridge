package ir.kidzyland.domain.usecases.story

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class RateStoryUsecase @Inject constructor(private val iStoryRepository: IStoryRepository) {
    suspend operator fun invoke(postId: Int, rate: Int): Result<Boolean> {
        return iStoryRepository.rateStory(postId, rate)
    }
}

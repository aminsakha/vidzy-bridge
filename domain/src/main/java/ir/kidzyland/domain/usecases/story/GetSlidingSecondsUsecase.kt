package ir.kidzyland.domain.usecases.story

import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class GetSlidingSecondsUsecase @Inject constructor(private val iStoryRepository: IStoryRepository) {

    operator fun invoke(): Int {
        return iStoryRepository.getUserChangedSliderTimerCount()
    }
}

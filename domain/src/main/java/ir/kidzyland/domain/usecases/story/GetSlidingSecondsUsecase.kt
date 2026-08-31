package ir.kidzyland.domain.usecases.story

import ir.kidzyland.domain.repositories.IBaseInfoRepository
import javax.inject.Inject

class GetSlidingSecondsUsecase
@Inject
constructor(private val baseInfoRepository: IBaseInfoRepository) {
    operator fun invoke(): Int {
        return baseInfoRepository.getUserChangedSliderTimerCount()
    }
}

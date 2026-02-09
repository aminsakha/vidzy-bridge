package ir.kidzyland.domain.usecases.story

import ir.kidzyland.domain.repositories.IBaseInfoRepository
import javax.inject.Inject

class GetBannersUseCase @Inject constructor(private val iBaseInfoRepository: IBaseInfoRepository) {
    suspend operator fun invoke() = iBaseInfoRepository.getBanners()

}

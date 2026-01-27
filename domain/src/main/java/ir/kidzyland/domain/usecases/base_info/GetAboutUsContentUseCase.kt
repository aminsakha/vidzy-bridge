package ir.kidzyland.domain.usecases.base_info

import ir.kidzyland.domain.repositories.IBaseInfoRepository
import javax.inject.Inject

class GetAboutUsContentUseCase @Inject constructor(private val iBaseInfoRepository: IBaseInfoRepository) {

    suspend operator fun invoke() = iBaseInfoRepository.getAboutUsContent()

}

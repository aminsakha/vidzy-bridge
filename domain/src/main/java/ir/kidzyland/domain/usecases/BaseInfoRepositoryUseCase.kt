package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.repositories.IBaseInfoRepository
import javax.inject.Inject

class BaseInfoRepositoryUseCase @Inject constructor(private val iBaseInfoRepository: IBaseInfoRepository) {


    suspend fun getAboutUsContent() = iBaseInfoRepository.getAboutUsContent()

    suspend fun getPrivacyPolicyContent() = iBaseInfoRepository.getPrivacyPolicyContent()

    suspend fun getLoginReasonContent() = iBaseInfoRepository.getLoginReasonContent()

}
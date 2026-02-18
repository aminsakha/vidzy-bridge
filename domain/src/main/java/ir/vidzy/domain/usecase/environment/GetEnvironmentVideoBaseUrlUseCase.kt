package ir.vidzy.domain.usecase.environment

import ir.vidzy.domain.repository.IEnvironmentRepository
import javax.inject.Inject

class GetEnvironmentVideoBaseUrlUseCase @Inject constructor(private val environmentRepository: IEnvironmentRepository) {

    operator fun invoke(): String {
        val videoBaseUrl = environmentRepository.getVideoBaseUrl()
        return videoBaseUrl
    }

}





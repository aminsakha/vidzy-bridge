package ir.vidzy.domain.usecase.environment

import ir.vidzy.domain.repository.IEnvironmentRepository
import javax.inject.Inject

class GetEnvironmentImageBaseUrlUseCase @Inject constructor(private val environmentRepository: IEnvironmentRepository) {

    operator fun invoke(): String {
        val imageBaseUrl = environmentRepository.getImageBaseUrl()
        return imageBaseUrl
    }

}
package ir.vidzy.domain.usecase.environment

import ir.vidzy.domain.repository.IEnvironmentRepository
import javax.inject.Inject

class GetEnvironmentApiBaseUrlUseCase @Inject constructor(private val environmentRepository: IEnvironmentRepository) {

    operator fun invoke() = environmentRepository.getApiBaseUrl()

}

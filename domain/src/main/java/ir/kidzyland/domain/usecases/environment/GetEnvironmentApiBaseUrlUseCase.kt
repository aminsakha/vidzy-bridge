package ir.kidzyland.domain.usecases.environment

import ir.kidzyland.domain.repositories.IEnvironmentRepository
import javax.inject.Inject

class GetEnvironmentApiBaseUrlUseCase @Inject constructor(private val environmentRepository: IEnvironmentRepository) {

    operator fun invoke() = environmentRepository.getApiBaseUrl()

}

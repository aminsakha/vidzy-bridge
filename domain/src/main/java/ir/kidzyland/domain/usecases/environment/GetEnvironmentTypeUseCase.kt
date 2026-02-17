package ir.kidzyland.domain.usecases.environment

import ir.kidzyland.domain.repositories.IEnvironmentRepository
import javax.inject.Inject

class GetEnvironmentTypeUseCase @Inject constructor(private val environmentRepository: IEnvironmentRepository) {

    operator fun invoke() = environmentRepository.getEnvironmentType()

}

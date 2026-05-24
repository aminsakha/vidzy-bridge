package ir.vidzy.domain.usecase.environment

import ir.vidzy.domain.repository.IEnvironmentRepository
import javax.inject.Inject

class GetEnvironmentTypeUseCase @Inject constructor(private val environmentRepository: IEnvironmentRepository) {

    operator fun invoke() = environmentRepository.getEnvironmentType()

}

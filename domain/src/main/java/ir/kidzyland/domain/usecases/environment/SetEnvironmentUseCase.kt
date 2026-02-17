package ir.kidzyland.domain.usecases.environment

import ir.kidzyland.domain.models.environment.EnvironmentType
import ir.kidzyland.domain.repositories.IEnvironmentRepository
import javax.inject.Inject

class SetEnvironmentUseCase @Inject constructor(private val environmentRepository: IEnvironmentRepository) {

    operator fun invoke(isProduction: Boolean) =
        environmentRepository.setEnvironmentConfigType(if (isProduction) EnvironmentType.PRODUCTION else EnvironmentType.SANDBOX)

}

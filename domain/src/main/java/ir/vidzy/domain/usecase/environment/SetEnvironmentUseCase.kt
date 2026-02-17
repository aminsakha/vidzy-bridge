package ir.vidzy.domain.usecase.environment

import ir.vidzy.domain.model.environment.EnvironmentType
import ir.vidzy.domain.repository.IEnvironmentRepository
import javax.inject.Inject

class SetEnvironmentUseCase @Inject constructor(private val environmentRepository: IEnvironmentRepository) {

    operator fun invoke(isProduction: Boolean) =
        environmentRepository.setEnvironmentConfigType(if (isProduction) EnvironmentType.PRODUCTION else EnvironmentType.SANDBOX)

}

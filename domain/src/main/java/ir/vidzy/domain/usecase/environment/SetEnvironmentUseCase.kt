package ir.vidzy.domain.usecase.environment

import ir.vidzy.domain.model.environment.EnvironmentType
import ir.vidzy.domain.repository.IAuthRepository
import ir.vidzy.domain.repository.IEnvironmentRepository
import javax.inject.Inject

class SetEnvironmentUseCase
@Inject
constructor(
    private val environmentRepository: IEnvironmentRepository,
    private val authRepository: IAuthRepository,
) {

    suspend operator fun invoke(isProduction: Boolean) {
        val type = if (isProduction) EnvironmentType.PRODUCTION else EnvironmentType.SANDBOX
        val currentType = environmentRepository.getEnvironmentType()
        if (currentType != type) {
            environmentRepository.setEnvironmentConfigType(type)
            authRepository.revokeToken()
        }
    }
}

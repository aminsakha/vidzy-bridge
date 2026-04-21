package ir.kidzyland.domain.usecases.environment

import ir.kidzyland.domain.models.environment.EnvironmentType
import ir.kidzyland.domain.repositories.IEnvironmentRepository
import ir.kidzyland.domain.repositories.IProfileRepository
import javax.inject.Inject

class SetEnvironmentUseCase
@Inject
constructor(
    private val environmentRepository: IEnvironmentRepository,
    private val profileRepository: IProfileRepository,
) {

    suspend operator fun invoke(isProduction: Boolean) {
        val type = if (isProduction) EnvironmentType.PRODUCTION else EnvironmentType.SANDBOX
        val currentType = environmentRepository.getEnvironmentType()
        if (currentType != type) {
            environmentRepository.setEnvironmentConfigType(type)
            profileRepository.logout()
        }
    }
}
